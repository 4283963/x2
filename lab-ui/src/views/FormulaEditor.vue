<template>
  <div class="formula-editor">
    <div class="editor-header">
      <h2>
        <el-icon><Edit /></el-icon>
        {{ isEdit ? '编辑配方' : '新建配方' }}
      </h2>
      <el-button @click="goBack">
        <el-icon><Back /></el-icon>
        返回
      </el-button>
    </div>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-card shadow="never" class="form-section">
        <template #header>
          <span><el-icon><Document /></el-icon> 基本信息</span>
        </template>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="配方编号" prop="code">
              <el-input v-model="form.code" placeholder="请输入配方编号" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="配方名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入配方名称" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分类">
              <el-select
                v-model="form.category"
                placeholder="请选择分类"
                clearable
                filterable
                allow-create
                style="width: 100%"
              >
                <el-option
                  v-for="cat in categories"
                  :key="cat"
                  :label="cat"
                  :value="cat"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入配方描述"
          />
        </el-form-item>
      </el-card>

      <el-card shadow="never" class="form-section">
        <template #header>
          <span><el-icon><List /></el-icon> 配方明细</span>
        </template>
        <div class="items-toolbar">
          <el-button type="primary" size="small" @click="addItem">
            <el-icon><Plus /></el-icon>
            添加试剂
          </el-button>
        </div>
        <div class="items-list">
          <div
            v-for="(item, index) in form.items"
            :key="index"
            class="item-row"
          >
            <div class="item-order">{{ index + 1 }}</div>
            <el-form-item
              :prop="`items.${index}.reagentName`"
              :rules="[{ required: true, message: '请输入试剂名称', trigger: 'blur' }]"
            >
              <el-input v-model="item.reagentName" placeholder="试剂名称" />
            </el-form-item>
            <el-form-item
              :prop="`items.${index}.targetWeight`"
              :rules="[{ required: true, message: '请输入重量', trigger: 'blur' }, { validator: validateTargetWeight, trigger: 'blur' }]"
            >
              <el-input-number
                v-model="item.targetWeight"
                :min="0.001"
                :precision="3"
                :step="0.1"
                placeholder="重量"
              />
            </el-form-item>
            <el-form-item>
              <el-select v-model="item.unit" placeholder="单位">
                <el-option label="g" value="g" />
                <el-option label="mg" value="mg" />
                <el-option label="kg" value="kg" />
                <el-option label="mL" value="mL" />
                <el-option label="L" value="L" />
                <el-option label="mM" value="mM" />
                <el-option label="M" value="M" />
                <el-option label="%" value="%" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-input-number
                v-model="item.tolerance"
                :min="0"
                :precision="3"
                :step="0.01"
                placeholder="允许误差"
              />
            </el-form-item>
            <el-form-item>
              <el-input v-model="item.notes" placeholder="备注" />
            </el-form-item>
            <el-button
              type="danger"
              size="small"
              :icon="Delete"
              circle
              @click="removeItem(index)"
            />
            <el-button
              v-if="index > 0"
              size="small"
              :icon="Top"
              circle
              @click="moveItemUp(index)"
            />
            <el-button
              v-if="index < form.items.length - 1"
              size="small"
              :icon="Bottom"
              circle
              @click="moveItemDown(index)"
            />
          </div>
        </div>
        <el-empty
          v-if="form.items.length === 0"
          description="暂无试剂，请点击上方按钮添加"
          :image-size="80"
        />
      </el-card>

      <div class="form-actions">
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" @click="saveFormula" :loading="saving">
          <el-icon><Check /></el-icon>
          保存配方
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, Top, Bottom } from '@element-plus/icons-vue'
import { formulaService } from '../api'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const saving = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  code: '',
  name: '',
  description: '',
  category: '',
  items: []
})

const rules = {
  code: [{ required: true, message: '请输入配方编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入配方名称', trigger: 'blur' }]
}

const validateTargetWeight = (rule, value, callback) => {
  if (value == null || isNaN(value) || value <= 0) {
    callback(new Error('目标重量必须大于0'))
  } else {
    callback()
  }
}

function loadCategories() {
  formulaService.getCategories().then((res) => {
    categories.value = res.data
  }).catch(() => {})
}

function loadFormula(id) {
  formulaService.getById(id).then((res) => {
    const data = res.data
    form.code = data.code || ''
    form.name = data.name || ''
    form.description = data.description || ''
    form.category = data.category || ''
    form.items = (data.items || []).map((item) => ({
      reagentName: item.reagentName || '',
      targetWeight: item.targetWeight != null && !isNaN(item.targetWeight) ? item.targetWeight : 0,
      unit: item.unit || 'g',
      tolerance: item.tolerance != null && !isNaN(item.tolerance) ? item.tolerance : null,
      notes: item.notes || ''
    }))
  }).catch(() => {
    ElMessage.error('加载配方失败')
    router.push('/formulas')
  })
}

function addItem() {
  form.items.push({
    reagentName: '',
    targetWeight: 0,
    unit: 'g',
    tolerance: null,
    notes: ''
  })
}

function removeItem(index) {
  form.items.splice(index, 1)
}

function moveItemUp(index) {
  if (index > 0) {
    const temp = form.items[index]
    form.items[index] = form.items[index - 1]
    form.items[index - 1] = temp
  }
}

function moveItemDown(index) {
  if (index < form.items.length - 1) {
    const temp = form.items[index]
    form.items[index] = form.items[index + 1]
    form.items[index + 1] = temp
  }
}

function saveFormula() {
  formRef.value.validate((valid) => {
    if (!valid) {
      ElMessage.warning('请填写必填项')
      return
    }

    if (form.items.length === 0) {
      ElMessage.warning('请至少添加一项试剂')
      return
    }

    for (let i = 0; i < form.items.length; i++) {
      const item = form.items[i]
      if (!item.reagentName || !item.reagentName.trim()) {
        ElMessage.warning(`第 ${i + 1} 项试剂名称不能为空`)
        return
      }
      if (item.targetWeight == null || isNaN(item.targetWeight) || item.targetWeight <= 0) {
        ElMessage.warning(`第 ${i + 1} 项试剂 "${item.reagentName}" 的目标重量必须大于0`)
        return
      }
    }

    saving.value = true

    const data = {
      code: form.code.trim(),
      name: form.name.trim(),
      description: form.description,
      category: form.category,
      items: form.items.map((item, index) => ({
        reagentName: item.reagentName.trim(),
        targetWeight: item.targetWeight,
        unit: item.unit || 'g',
        tolerance: item.tolerance && item.tolerance > 0 ? item.tolerance : null,
        notes: item.notes,
        order: index + 1
      }))
    }

    const request = isEdit.value
      ? formulaService.update(route.params.id, data)
      : formulaService.create(data)

    request.then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      router.push('/formulas')
    }).catch((err) => {
      ElMessage.error(err.response?.data?.error || '保存失败')
    }).finally(() => {
      saving.value = false
    })
  })
}

function goBack() {
  router.push('/formulas')
}

onMounted(() => {
  loadCategories()
  if (isEdit.value) {
    loadFormula(route.params.id)
  }
})
</script>

<style scoped>
.formula-editor {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.editor-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
}

.form-section {
  margin-bottom: 20px;
}

.items-toolbar {
  margin-bottom: 15px;
}

.items-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.item-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 6px;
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
  flex-shrink: 0;
}

.item-row .el-form-item {
  margin-bottom: 0;
  flex: 1;
  min-width: 100px;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding: 20px;
}
</style>
