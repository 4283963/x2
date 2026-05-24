<template>
  <div class="formula-view">
    <div class="view-header">
      <h2><el-icon><Collection /></el-icon> 配方管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索配方名称或编码"
          clearable
          style="width: 250px"
          @input="searchFormulas"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="selectedCategory"
          placeholder="选择分类"
          clearable
          style="width: 150px"
          @change="filterByCategory"
        >
          <el-option
            v-for="cat in categories"
            :key="cat"
            :label="cat"
            :value="cat"
          />
        </el-select>
        <el-button type="primary" @click="goToCreate">
          <el-icon><Plus /></el-icon>
          新建配方
        </el-button>
      </div>
    </div>

    <el-table :data="formulas" style="width: 100%" stripe>
      <el-table-column prop="code" label="配方编号" width="120" />
      <el-table-column prop="name" label="配方名称" min-width="150" />
      <el-table-column prop="category" label="分类" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.category" size="small">{{ row.category }}</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="试剂数量" width="100">
        <template #default="{ row }">
          {{ row.items?.length || 0 }} 项
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewFormula(row)">查看</el-button>
          <el-button size="small" type="primary" @click="editFormula(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteFormula(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="viewDialogVisible" title="配方详情" width="600px">
      <div v-if="viewingFormula" class="formula-detail">
        <div class="detail-row">
          <span class="label">编号:</span>
          <span>{{ viewingFormula.code }}</span>
        </div>
        <div class="detail-row">
          <span class="label">名称:</span>
          <span>{{ viewingFormula.name }}</span>
        </div>
        <div class="detail-row">
          <span class="label">分类:</span>
          <el-tag v-if="viewingFormula.category">{{ viewingFormula.category }}</el-tag>
          <span v-else>-</span>
        </div>
        <div class="detail-row" v-if="viewingFormula.description">
          <span class="label">描述:</span>
          <span>{{ viewingFormula.description }}</span>
        </div>
        <h4 style="margin-top: 20px; margin-bottom: 10px;">配方明细</h4>
        <el-table :data="viewingFormula.items" size="small">
          <el-table-column label="序号" width="60">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column prop="reagentName" label="试剂名称" />
          <el-table-column label="目标重量" width="120" align="right">
            <template #default="{ row }">{{ formatWeight(row.targetWeight) }}</template>
          </el-table-column>
          <el-table-column prop="unit" label="单位" width="80" />
          <el-table-column label="允许误差" width="120" align="right">
            <template #default="{ row }">
              <span v-if="row.tolerance && row.tolerance > 0">±{{ formatWeight(row.tolerance) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formulaService } from '../api'

const router = useRouter()
const formulas = ref([])
const categories = ref([])
const searchKeyword = ref('')
const selectedCategory = ref('')
const viewDialogVisible = ref(false)
const viewingFormula = ref(null)

function loadFormulas() {
  formulaService.getAll().then((res) => {
    formulas.value = res.data
  }).catch(() => {
    ElMessage.error('加载配方列表失败')
  })
}

function loadCategories() {
  formulaService.getCategories().then((res) => {
    categories.value = res.data
  }).catch(() => {})
}

function searchFormulas(keyword) {
  if (!keyword) {
    loadFormulas()
    return
  }
  formulaService.search(keyword).then((res) => {
    formulas.value = res.data
  }).catch(() => {
    ElMessage.error('搜索失败')
  })
}

function filterByCategory(category) {
  if (!category) {
    loadFormulas()
    return
  }
  formulaService.getByCategory(category).then((res) => {
    formulas.value = res.data
  }).catch(() => {
    ElMessage.error('筛选失败')
  })
}

function goToCreate() {
  router.push('/formulas/new')
}

function viewFormula(row) {
  formulaService.getById(row.id).then((res) => {
    viewingFormula.value = res.data
    viewDialogVisible.value = true
  }).catch(() => {
    ElMessage.error('加载配方详情失败')
  })
}

function editFormula(row) {
  router.push(`/formulas/${row.id}/edit`)
}

function deleteFormula(row) {
  ElMessageBox.confirm(
    `确定要删除配方 "${row.name}" 吗？此操作不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    formulaService.delete(row.id).then(() => {
      ElMessage.success('删除成功')
      loadFormulas()
    }).catch(() => {
      ElMessage.error('删除失败')
    })
  }).catch(() => {})
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

function formatWeight(value) {
  if (value == null || isNaN(value)) return '0.000'
  return value.toFixed(3)
}

onMounted(() => {
  loadFormulas()
  loadCategories()
})
</script>

<style scoped>
.formula-view {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.view-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.view-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.formula-detail .detail-row {
  display: flex;
  margin-bottom: 10px;
}

.formula-detail .label {
  width: 80px;
  color: #909399;
}
</style>
