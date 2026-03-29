<template>
  <div class="valuation-page">
    <el-card class="panel" shadow="never">
      <div class="page-header">
        <div>
          <h2>专利评估报告中心</h2>
          <p>支持按数据集、分类、公开号查询，历史记录兼容旧字段。</p>
        </div>
        <el-button type="primary" @click="openGenerateDialog">新建评估</el-button>
      </div>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="数据集">
          <el-select v-model="searchForm.datasetId" clearable filterable placeholder="全部数据集" style="width: 260px">
            <el-option v-for="item in datasets" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.patentCategory" clearable placeholder="全部分类" style="width: 220px">
            <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="公开号">
          <el-input v-model="searchForm.patentPublicNum" placeholder="输入公开号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchValuations">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="panel" shadow="never">
      <el-table :data="valuationList" v-loading="loading" style="width: 100%">
        <el-table-column prop="patentPublicNum" label="公开号" width="180" show-overflow-tooltip />
        <el-table-column prop="reportTitle" label="报告标题" min-width="260" show-overflow-tooltip />
        <el-table-column prop="patentCategory" label="分类" width="180" show-overflow-tooltip />
        <el-table-column label="预测价值" width="180">
          <template #default="{ row }">
            {{ formatCurrency(row.predictedValue || row.valuationAmount || 0) }}
          </template>
        </el-table-column>
        <el-table-column prop="modelVersion" label="模型版本" width="120" />
        <el-table-column prop="valuationDate" label="评估日期" width="140" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewReport(row)">查看</el-button>
            <el-button link type="success" @click="regenerateFromRow(row)">重新评估</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="generateDialogVisible" title="新建评估" width="900px">
      <el-form :model="generateForm" inline class="search-form">
        <el-form-item label="数据集">
          <el-select v-model="generateForm.datasetId" filterable placeholder="请选择数据集" style="width: 280px">
            <el-option v-for="item in datasets" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词 / 公开号">
          <el-input v-model="generateForm.query" style="width: 260px" @keyup.enter="searchGeneratePatents" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="generateSearching" @click="searchGeneratePatents">搜索专利</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="generateResults" v-loading="generateSearching" max-height="320" style="width: 100%">
        <el-table-column prop="publicNum" label="公开号" width="180" />
        <el-table-column prop="title" label="标题" min-width="260" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="chooseGeneratePatent(row)">选中</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-alert
        v-if="selectedGeneratePatent"
        type="success"
        :closable="false"
        show-icon
        class="selected-alert"
        :title="selectedGeneratePatent.title || selectedGeneratePatent.publicNum"
        :description="`数据集：${selectedGeneratePatent.datasetName || '-'} | 分类：${selectedGeneratePatent.category || '-'} | 公开号：${selectedGeneratePatent.publicNum || '-'}`"
      />

      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="generating" @click="generateReport">生成报告</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="评估报告详情" width="860px">
      <div v-if="currentReport">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报告标题" :span="2">{{ currentReport.reportTitle }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentReport.patentCategory || '-' }}</el-descriptions-item>
          <el-descriptions-item label="公开号">{{ currentReport.patentPublicNum || '-' }}</el-descriptions-item>
          <el-descriptions-item label="数据集ID">{{ currentReport.datasetId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="记录ID">{{ currentReport.recordId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预测价值">{{ formatCurrency(currentReport.predictedValue || currentReport.valuationAmount || 0) }}</el-descriptions-item>
          <el-descriptions-item label="评估日期">{{ currentReport.valuationDate || currentReport.createdAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="专利标题" :span="2">{{ currentReport.patentInfo?.title || '-' }}</el-descriptions-item>
          <el-descriptions-item label="摘要" :span="2">{{ currentReport.patentInfo?.abstract || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { patentApi, valuationApi } from '@/api'
import { formatCurrency, normalizeDatasetPatent } from '@/constants/domain'
import type { PatentBase, PatentCategoryOption, PatentDataset, QueryValuationParams, ValuationReport } from '@/types'

const route = useRoute()

const loading = ref(false)
const generateSearching = ref(false)
const generating = ref(false)
const detailDialogVisible = ref(false)
const generateDialogVisible = ref(false)

const datasets = ref<PatentDataset[]>([])
const categories = ref<PatentCategoryOption[]>([])
const valuationList = ref<ValuationReport[]>([])
const generateResults = ref<PatentBase[]>([])
const selectedGeneratePatent = ref<PatentBase | null>(null)
const currentReport = ref<ValuationReport | null>(null)

const searchForm = reactive({
  datasetId: undefined as number | undefined,
  patentCategory: '',
  patentPublicNum: ''
})

const generateForm = reactive({
  datasetId: undefined as number | undefined,
  query: ''
})

const loadMeta = async () => {
  try {
    const [datasetList, categoryList] = await Promise.all([
      patentApi.getPatentDatasets(),
      patentApi.getPatentCategories()
    ])
    datasets.value = datasetList
    categories.value = categoryList
  } catch (error: any) {
    ElMessage.error(error.message || '加载元数据失败')
  }
}

const buildQuery = (): QueryValuationParams => ({
  patentSource: 'EXTERNAL',
  datasetId: searchForm.datasetId,
  patentCategory: searchForm.patentCategory || undefined,
  patentPublicNum: searchForm.patentPublicNum.trim() || undefined,
  recordId: typeof route.query.recordId === 'string' ? route.query.recordId : undefined
})

const searchValuations = async () => {
  loading.value = true
  try {
    valuationList.value = await valuationApi.getValuationReports(buildQuery())
  } catch (error: any) {
    valuationList.value = []
    ElMessage.error(error.message || '加载评估报告失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.datasetId = undefined
  searchForm.patentCategory = ''
  searchForm.patentPublicNum = ''
  void searchValuations()
}

const openGenerateDialog = () => {
  generateDialogVisible.value = true
  generateForm.datasetId = searchForm.datasetId
  generateForm.query = searchForm.patentPublicNum
  generateResults.value = []
  selectedGeneratePatent.value = null
}

const searchGeneratePatents = async () => {
  if (!generateForm.datasetId) {
    ElMessage.warning('请先选择数据集')
    return
  }
  if (!generateForm.query.trim()) {
    ElMessage.warning('请输入关键词或公开号')
    return
  }
  generateSearching.value = true
  try {
    const response = await patentApi.searchPatentDataset(generateForm.datasetId, {
      query: generateForm.query.trim(),
      page: 0,
      size: 20
    })
    const dataset = datasets.value.find(item => item.id === generateForm.datasetId)
    generateResults.value = (response.content || []).map(item => {
      const patent = normalizeDatasetPatent(item)
      return {
        ...patent,
        datasetId: patent.datasetId || generateForm.datasetId,
        datasetName: patent.datasetName || dataset?.name || '',
        category: patent.category || dataset?.category || ''
      }
    })
  } catch (error: any) {
    generateResults.value = []
    ElMessage.error(error.message || '搜索专利失败')
  } finally {
    generateSearching.value = false
  }
}

const chooseGeneratePatent = (patent: PatentBase) => {
  selectedGeneratePatent.value = { ...patent }
}

const generateReport = async () => {
  if (!selectedGeneratePatent.value?.datasetId || !selectedGeneratePatent.value.recordId) {
    ElMessage.warning('请先选中专利')
    return
  }
  generating.value = true
  try {
    const result = await valuationApi.generateValuationReport({
      patentSource: 'EXTERNAL',
      datasetId: selectedGeneratePatent.value.datasetId,
      recordId: selectedGeneratePatent.value.recordId,
      patentCategory: selectedGeneratePatent.value.category,
      patentPublicNum: selectedGeneratePatent.value.publicNum,
      modelVersion: 'v2.0'
    })
    generateDialogVisible.value = false
    currentReport.value = result
    detailDialogVisible.value = true
    await searchValuations()
    ElMessage.success('评估报告已生成')
  } catch (error: any) {
    ElMessage.error(error.message || '生成评估失败')
  } finally {
    generating.value = false
  }
}

const viewReport = (row: ValuationReport) => {
  currentReport.value = row
  detailDialogVisible.value = true
}

const regenerateFromRow = (row: ValuationReport) => {
  openGenerateDialog()
  generateForm.datasetId = row.datasetId
  generateForm.query = row.patentPublicNum || ''
}

onMounted(() => {
  if (typeof route.query.datasetId === 'string') {
    const datasetId = Number(route.query.datasetId)
    if (!Number.isNaN(datasetId)) {
      searchForm.datasetId = datasetId
    }
  }
  if (typeof route.query.patentCategory === 'string') {
    searchForm.patentCategory = route.query.patentCategory
  }
  if (typeof route.query.patentPublicNum === 'string') {
    searchForm.patentPublicNum = route.query.patentPublicNum
  }
  void Promise.all([loadMeta(), searchValuations()])
})
</script>

<style scoped>
.valuation-page {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.panel {
  border-radius: 20px;
}

.page-header,
.search-form {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 12px;
}

.page-header h2 {
  margin: 0 0 8px;
}

.page-header p {
  margin: 0;
  color: var(--el-text-color-secondary);
}

.selected-alert {
  margin-top: 16px;
}
</style>
