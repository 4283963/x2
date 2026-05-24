<template>
  <div class="weighing-view">
    <div class="top-section">
      <div class="formula-selector">
        <h3><el-icon><Collection /></el-icon> 选择配方</h3>
        <el-select
          v-model="selectedFormulaId"
          placeholder="请选择要配制的配方"
          filterable
          style="width: 100%"
          @change="onFormulaChange"
          size="large"
        >
          <el-option
            v-for="formula in formulas"
            :key="formula.id"
            :label="`${formula.code} - ${formula.name}`"
            :value="formula.id"
          >
            <span>{{ formula.code }} - {{ formula.name }}</span>
            <span v-if="formula.category" class="category-tag">{{ formula.category }}</span>
          </el-option>
        </el-select>
        <div v-if="selectedFormula" class="formula-info">
          <p><strong>{{ selectedFormula.name }}</strong></p>
          <p v-if="selectedFormula.description" class="description">
            {{ selectedFormula.description }}
          </p>
        </div>
      </div>

      <div class="scale-display">
        <h3><el-icon><Scale /></el-icon> 实时重量</h3>
        <div class="weight-display" :class="{ 'unstable': !scaleData.stable }">
          <span class="weight-value">{{ displayWeight }}</span>
          <span class="weight-unit">{{ scaleData.unit || 'g' }}</span>
        </div>
        <div class="scale-status">
          <el-tag :type="scaleData.stable ? 'success' : 'warning'">
            {{ scaleData.stable ? '稳定' : '变化中' }}
          </el-tag>
        </div>
      </div>
    </div>

    <div v-if="selectedFormula" class="items-section">
      <h3 class="section-title">
        <el-icon><List /></el-icon>
        配方明细 - 逐项称量
      </h3>
      <div class="items-container">
        <div
          v-for="(item, index) in selectedFormula.items"
          :key="item.id"
          class="item-card"
          :class="{
            active: currentItemIndex === index,
            completed: isItemCompleted(index),
            'auto-saved': isItemAutoSaved(index) && !isItemCompleted(index),
            warning: isItemWarning(index),
            'over-weight': isItemOverWeight(index)
          }"
          @click="selectItem(index)"
        >
          <div class="item-header">
            <span class="item-order">{{ index + 1 }}</span>
            <span class="item-name">{{ item.reagentName }}</span>
            <div class="status-icons">
              <el-icon v-if="isItemAutoSaved(index)" class="auto-saved-icon" color="#67c23a" title="已自动记录">
                <CircleCheck />
              </el-icon>
              <el-icon v-if="isItemCompleted(index)" class="completed-icon" color="#67c23a">
                <Check />
              </el-icon>
            </div>
          </div>
          <div class="item-target">
            目标: <strong>{{ formatWeight(item.targetWeight) }} {{ item.unit }}</strong>
            <span v-if="item.tolerance && item.tolerance > 0" class="tolerance">
              (±{{ formatWeight(item.tolerance) }} {{ item.unit }})
            </span>
          </div>
          <div v-if="currentItemIndex === index" class="item-current">
            <div class="current-weight">
              当前: <strong :class="getWeightClass(index)">{{ currentItemWeight }}</strong> {{ item.unit }}
            </div>
            <div class="diff-display" v-if="currentItemWeight > 0">
              <span :class="getDiffClass(index)">
                差值: {{ getDiffText(index) }} {{ item.unit }}
              </span>
            </div>
            <div v-if="isItemOverWeight(index)" class="over-warning">
              <el-icon><WarningFilled /></el-icon>
              <span>已超出目标重量！</span>
            </div>
            <div v-if="isAutoSaving" class="auto-saving-indicator">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>检测到稳定重量，正在自动记录...</span>
            </div>
            <div class="item-actions">
              <el-button
                type="success"
                :disabled="!canCompleteItem(index)"
                @click.stop="completeItem(index)"
              >
                <el-icon><Check /></el-icon>
                确认完成
              </el-button>
              <el-button
                @click.stop="resetItem(index)"
              >
                <el-icon><Refresh /></el-icon>
                重新称量
              </el-button>
            </div>
          </div>
          <div v-else-if="isItemCompleted(index)" class="item-completed">
            <div class="completed-weight">
              称量值: <strong>{{ formatWeight(completedWeights[index]) }}</strong> {{ item.unit }}
            </div>
          </div>
          <div v-else-if="isItemAutoSaved(index)" class="item-auto-saved">
            <div class="auto-saved-weight">
              已记录: <strong>{{ formatWeight(autoSavedWeights[index]) }}</strong> {{ item.unit }}
              <el-tag type="success" size="small" effect="light" style="margin-left: 8px;">
                <el-icon><CircleCheck /></el-icon>
                自动记录
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="selectedFormula" class="progress-section">
      <el-progress
        :percentage="progressPercentage"
        :stroke-width="12"
        :status="progressStatus"
      />
      <div class="progress-info">
        进度: {{ totalSavedCount }} / {{ selectedFormula.items.length }} 项
        <span class="progress-detail">
          (手动确认: {{ completedCount }}, 自动记录: {{ autoSavedCount }})
        </span>
        <el-button
          v-if="totalSavedCount === selectedFormula.items.length"
          type="success"
          size="small"
          style="margin-left: 20px"
          @click="resetAll"
        >
          开始新配方
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formulaService, scaleService, weighingRecordService } from '../api'

const STABLE_THRESHOLD = 0.001
const STABLE_DURATION = 3000

const formulas = ref([])
const selectedFormulaId = ref(null)
const selectedFormula = ref(null)
const currentItemIndex = ref(-1)
const completedWeights = ref({})
const completedItems = ref(new Set())
const autoSavedWeights = ref({})
const autoSavedItems = ref(new Set())

const scaleData = ref({
  weight: 0,
  unit: 'g',
  stable: false,
  raw: '',
  timestamp: Date.now()
})

const stableStartTime = ref(null)
const lastStableWeight = ref(null)
const isAutoSaving = ref(false)

let ws = null
let stableTimer = null

const displayWeight = computed(() => {
  const weight = scaleData.value.weight
  if (weight == null || isNaN(weight)) return '0.000'
  return weight.toFixed(3)
})

const currentItemWeight = computed(() => {
  const weight = scaleData.value.weight
  if (weight == null || isNaN(weight)) return '0.000'
  return weight.toFixed(3)
})

const completedCount = computed(() => completedItems.value.size)

const autoSavedCount = computed(() => autoSavedItems.value.size)

const totalSavedCount = computed(() => {
  const saved = new Set([...completedItems.value, ...autoSavedItems.value])
  return saved.size
})

const progressPercentage = computed(() => {
  if (!selectedFormula.value?.items?.length) return 0
  return Math.round((totalSavedCount.value / selectedFormula.value.items.length) * 100)
})

const progressStatus = computed(() => {
  if (progressPercentage.value === 100) return 'success'
  return ''
})

function loadFormulas() {
  formulaService.getAll().then((res) => {
    formulas.value = res.data
  }).catch(() => {
    ElMessage.error('加载配方列表失败')
  })
}

function onFormulaChange(id) {
  resetStableDetection()
  if (id) {
    formulaService.getById(id).then((res) => {
      selectedFormula.value = res.data
      currentItemIndex.value = 0
      completedWeights.value = {}
      completedItems.value.clear()
      autoSavedWeights.value = {}
      autoSavedItems.value.clear()
    }).catch(() => {
      ElMessage.error('加载配方详情失败')
    })
  } else {
    selectedFormula.value = null
    currentItemIndex.value = -1
    completedWeights.value = {}
    completedItems.value.clear()
    autoSavedWeights.value = {}
    autoSavedItems.value.clear()
  }
}

function connectWebSocket() {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.hostname
  const wsUrl = `${protocol}//${host}:3001/ws`

  try {
    ws = new WebSocket(wsUrl)

    ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data)
        if (msg.type === 'weight') {
          scaleData.value = msg.data
          checkStability(msg.data)
        }
      } catch (e) {
        console.error('消息解析错误:', e)
      }
    }

    ws.onclose = () => {
      setTimeout(connectWebSocket, 3000)
    }
  } catch (e) {
    console.error('WebSocket连接失败:', e)
  }
}

function checkStability(data) {
  const weight = data.weight
  const stable = data.stable

  if (!stable || weight == null || isNaN(weight) || weight <= 0) {
    resetStableDetection()
    return
  }

  if (currentItemIndex.value < 0) return
  if (completedItems.value.has(currentItemIndex.value)) return
  if (autoSavedItems.value.has(currentItemIndex.value)) return
  if (!selectedFormula.value) return

  if (lastStableWeight.value !== null && Math.abs(weight - lastStableWeight.value) <= STABLE_THRESHOLD) {
    if (stableStartTime.value === null) {
      stableStartTime.value = Date.now()
      console.log('开始稳定计时...')
    } else if (Date.now() - stableStartTime.value >= STABLE_DURATION) {
      if (!isAutoSaving.value) {
        autoSaveWeight(weight)
      }
    }
  } else {
    lastStableWeight.value = weight
    stableStartTime.value = null
    if (stableTimer) {
      clearTimeout(stableTimer)
      stableTimer = null
    }
  }
}

function resetStableDetection() {
  stableStartTime.value = null
  lastStableWeight.value = null
  isAutoSaving.value = false
  if (stableTimer) {
    clearTimeout(stableTimer)
    stableTimer = null
  }
}

function autoSaveWeight(weight) {
  if (!selectedFormula.value || currentItemIndex.value < 0) return

  isAutoSaving.value = true

  const formulaId = selectedFormula.value.id
  const itemIndex = currentItemIndex.value

  weighingRecordService.create({
    formulaId,
    itemIndex,
    actualWeight: weight
  }).then((res) => {
    autoSavedWeights.value[itemIndex] = weight
    autoSavedItems.value.add(itemIndex)

    const item = selectedFormula.value.items[itemIndex]
    ElMessage({
      message: `已自动记录: ${item.reagentName} - ${weight.toFixed(3)} ${item.unit}`,
      type: 'success',
      duration: 2000
    })

    stableStartTime.value = null
    lastStableWeight.value = null
    isAutoSaving.value = false

    advanceToNextItem()
  }).catch((err) => {
    console.error('自动保存失败:', err)
    isAutoSaving.value = false
  })
}

function advanceToNextItem() {
  if (!selectedFormula.value) return

  const items = selectedFormula.value.items
  let nextIndex = -1
  for (let i = currentItemIndex.value + 1; i < items.length; i++) {
    if (!completedItems.value.has(i) && !autoSavedItems.value.has(i)) {
      nextIndex = i
      break
    }
  }

  if (nextIndex >= 0) {
    currentItemIndex.value = nextIndex
    resetScaleWeight()
  } else {
    currentItemIndex.value = -1
    ElMessage.success('所有试剂称量完成！')
  }
}

function selectItem(index) {
  resetStableDetection()
  if (completedItems.value.has(index) || autoSavedItems.value.has(index)) {
    ElMessageBox.confirm(
      '此项已完成，是否重新称量？',
      '提示',
      {
        confirmButtonText: '重新称量',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      completedItems.value.delete(index)
      delete completedWeights.value[index]
      autoSavedItems.value.delete(index)
      delete autoSavedWeights.value[index]
      currentItemIndex.value = index
      resetScaleWeight()
    }).catch(() => {})
  } else {
    currentItemIndex.value = index
  }
}

function getCurrentItem() {
  if (currentItemIndex.value >= 0 && selectedFormula.value?.items) {
    return selectedFormula.value.items[currentItemIndex.value]
  }
  return null
}

function getWeightDiff(index) {
  const item = selectedFormula.value?.items[index]
  if (!item || item.targetWeight == null || isNaN(item.targetWeight)) return 0
  const currentWeight = scaleData.value.weight || 0
  return currentWeight - item.targetWeight
}

function getWeightClass(index) {
  const diff = getWeightDiff(index)
  const item = selectedFormula.value?.items[index]
  if (!item) return ''
  if (diff > 0 && (!item.tolerance || diff > item.tolerance)) {
    return 'over-weight'
  }
  if (diff < 0) {
    return 'under-weight'
  }
  return 'on-target'
}

function getDiffClass(index) {
  return getWeightClass(index)
}

function getDiffText(index) {
  const diff = getWeightDiff(index)
  if (isNaN(diff)) return '0.000'
  if (diff > 0) return `+${diff.toFixed(3)}`
  return diff.toFixed(3)
}

function isItemOverWeight(index) {
  const diff = getWeightDiff(index)
  const item = selectedFormula.value?.items[index]
  if (!item || isNaN(diff)) return false
  return diff > 0 && (!item.tolerance || diff > item.tolerance)
}

function isItemWarning(index) {
  const diff = getWeightDiff(index)
  const item = selectedFormula.value?.items[index]
  if (!item || isNaN(diff)) return false
  return diff > 0 && item.tolerance && diff <= item.tolerance
}

function isItemCompleted(index) {
  return completedItems.value.has(index)
}

function isItemAutoSaved(index) {
  return autoSavedItems.value.has(index)
}

function formatWeight(value) {
  if (value == null || isNaN(value)) return '0.000'
  return value.toFixed(3)
}

function canCompleteItem(index) {
  const weight = scaleData.value.weight
  return weight != null && !isNaN(weight) && weight > 0 && scaleData.value.stable
}

function completeItem(index) {
  if (!canCompleteItem(index)) return

  resetStableDetection()

  completedWeights.value[index] = scaleData.value.weight
  completedItems.value.add(index)
  autoSavedItems.value.delete(index)
  delete autoSavedWeights.value[index]

  ElMessage.success(`第 ${index + 1} 项 "${selectedFormula.value.items[index].reagentName}" 称量完成`)

  advanceToNextItem()
}

function resetItem(index) {
  resetStableDetection()
  completedItems.value.delete(index)
  delete completedWeights.value[index]
  autoSavedItems.value.delete(index)
  delete autoSavedWeights.value[index]
  currentItemIndex.value = index
  resetScaleWeight()
}

function resetScaleWeight() {
  resetStableDetection()
  scaleService.setMockWeight(0, true).catch(() => {})
}

function resetAll() {
  resetStableDetection()
  currentItemIndex.value = 0
  completedWeights.value = {}
  completedItems.value.clear()
  autoSavedWeights.value = {}
  autoSavedItems.value.clear()
  resetScaleWeight()
}

onMounted(() => {
  loadFormulas()
  connectWebSocket()
})

onUnmounted(() => {
  resetStableDetection()
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped>
.weighing-view {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.top-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.formula-selector,
.scale-display {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
}

.formula-info {
  margin-top: 15px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.formula-info p {
  margin: 4px 0;
}

.description {
  color: #909399;
  font-size: 13px;
}

.category-tag {
  float: right;
  color: #909399;
  font-size: 12px;
}

.weight-display {
  text-align: center;
  padding: 30px 0;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  margin-bottom: 15px;
}

.weight-display.unstable {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
}

.weight-value {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
  font-family: 'Courier New', monospace;
}

.weight-unit {
  font-size: 24px;
  color: #606266;
  margin-left: 8px;
}

.scale-status {
  text-align: center;
}

.section-title {
  font-size: 18px;
  margin-bottom: 15px;
}

.items-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.items-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.item-card {
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.item-card:hover {
  border-color: #c0c4cc;
  transform: translateY(-2px);
}

.item-card.active {
  border-color: #409eff;
  background: #ecf5ff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.item-card.completed {
  border-color: #67c23a;
  background: #f0f9eb;
}

.item-card.over-weight {
  border-color: #f56c6c;
  background: #fef0f0;
  animation: shake 0.5s ease-in-out infinite;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-2px); }
  75% { transform: translateX(2px); }
}

.item-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.item-order {
  width: 28px;
  height: 28px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
}

.item-card.completed .item-order {
  background: #67c23a;
}

.item-name {
  flex: 1;
  font-weight: 600;
  font-size: 15px;
}

.completed-icon {
  font-size: 20px;
}

.item-target {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.tolerance {
  color: #909399;
  font-size: 12px;
  margin-left: 5px;
}

.item-current {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
}

.current-weight {
  font-size: 16px;
  margin-bottom: 8px;
}

.current-weight .over-weight {
  color: #f56c6c;
}

.current-weight .under-weight {
  color: #e6a23c;
}

.current-weight .on-target {
  color: #67c23a;
}

.diff-display {
  font-size: 14px;
  margin-bottom: 10px;
}

.diff-display .over-weight {
  color: #f56c6c;
  font-weight: bold;
}

.diff-display .under-weight {
  color: #e6a23c;
}

.diff-display .on-target {
  color: #67c23a;
}

.over-warning {
  color: #f56c6c;
  font-weight: bold;
  font-size: 14px;
  padding: 8px;
  background: #fef0f0;
  border-radius: 4px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.item-actions {
  display: flex;
  gap: 10px;
}

.item-completed {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
  color: #67c23a;
}

.completed-weight {
  font-size: 14px;
}

.progress-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.progress-info {
  margin-top: 10px;
  text-align: center;
  color: #606266;
}

.progress-detail {
  color: #909399;
  font-size: 12px;
  margin-left: 10px;
}

.status-icons {
  display: flex;
  align-items: center;
  gap: 5px;
}

.auto-saved-icon,
.completed-icon {
  font-size: 20px;
}

.auto-saving-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: #ecf5ff;
  border-radius: 6px;
  color: #409eff;
  font-size: 14px;
  margin-bottom: 10px;
}

.auto-saving-indicator .is-loading {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.item-auto-saved {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #dcdfe6;
}

.auto-saved-weight {
  font-size: 14px;
  color: #67c23a;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.auto-saved-weight .el-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.item-card.auto-saved {
  border-color: #67c23a;
  background: #f0f9eb;
}
</style>
