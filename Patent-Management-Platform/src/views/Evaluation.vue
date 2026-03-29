<template>
  <div class="evaluation-page">
    <el-card class="panel" shadow="never">
      <el-steps :active="activeStep" align-center finish-status="success">
        <el-step title="选择数据集专利" />
        <el-step title="确认评估参数" />
        <el-step title="生成评估报告" />
      </el-steps>

      <section v-if="activeStep === 0" class="step-section">
        <div class="section-head">
          <h3>先选择后台启用的数据集和目标专利</h3>
          <p>当前流程不再依赖固定类别，先从数据集搜索并选中专利，再进入评估。</p>
        </div>

        <el-form :model="searchForm" inline class="search-form">
          <el-form-item label="数据集">
            <el-select v-model="searchForm.datasetId" filterable placeholder="请选择数据集" style="width: 320px">
              <el-option v-for="item in datasets" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词 / 公开号">
            <el-input
              v-model="searchForm.query"
              placeholder="支持标题、摘要、公开号等关键词"
              style="width: 320px"
              @keyup.enter="searchDatasetPatents"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="searching" @click="searchDatasetPatents">搜索</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="searchResults" v-loading="searching" max-height="360" style="width: 100%">
          <el-table-column prop="publicNum" label="公开号" width="180" show-overflow-tooltip />
          <el-table-column prop="title" label="标题" min-width="260" show-overflow-tooltip />
          <el-table-column prop="applicant" label="申请人" min-width="180" show-overflow-tooltip />
          <el-table-column prop="category" label="分类" width="180" show-overflow-tooltip />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="selectPatent(row)">选中</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-alert
          v-if="selectedPatent"
          type="success"
          :closable="false"
          show-icon
          class="selected-alert"
          :title="selectedPatent.title || selectedPatent.publicNum"
          :description="`数据集：${selectedPatent.datasetName || '-'} | 分类：${selectedPatent.category || '-'} | 公开号：${selectedPatent.publicNum || '-'}`"
        />

        <div class="actions">
          <el-button type="primary" :disabled="!selectedPatent" @click="activeStep = 1">下一步</el-button>
        </div>
      </section>

      <section v-else-if="activeStep === 1" class="step-section">
        <div class="section-head">
          <h3>确认评估参数</h3>
          <p>当前模型固定为 `v2.0`，只调整四个维度权重。</p>
        </div>

        <div class="weight-grid">
          <div v-for="key in dimensionKeys" :key="key" class="weight-card">
            <strong>{{ VALUATION_DIMENSION_LABELS[key] }}</strong>
            <el-slider v-model="weights[key]" :min="0" :max="100" />
            <span>{{ weights[key] }}%</span>
          </div>
        </div>

        <el-alert
          :title="`当前总权重：${totalWeight}%`"
          :type="totalWeight === 100 ? 'success' : 'warning'"
          :closable="false"
          show-icon
        />

        <div class="actions">
          <el-button @click="activeStep = 0">上一步</el-button>
          <el-button type="primary" :disabled="totalWeight !== 100" @click="activeStep = 2">下一步</el-button>
        </div>
      </section>

      <section v-else class="step-section">
        <div class="section-head">
          <h3>生成评估报告</h3>
          <p>报告会携带 `datasetId + recordId` 保存，旧字段仅保留兼容展示。</p>
        </div>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="数据集">{{ selectedPatent?.datasetName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ selectedPatent?.category || '-' }}</el-descriptions-item>
          <el-descriptions-item label="公开号">{{ selectedPatent?.publicNum || '-' }}</el-descriptions-item>
          <el-descriptions-item label="模型版本">v2.0</el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">{{ selectedPatent?.title || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="actions">
          <el-button @click="activeStep = 1">上一步</el-button>
          <el-button type="primary" :loading="generating" @click="generateEvaluation">生成报告</el-button>
        </div>
      </section>
    </el-card>

    <el-card v-if="report" class="panel" shadow="never">
      <div class="section-head">
        <div>
          <h3>{{ report.reportTitle }}</h3>
          <p>{{ report.reportTime || report.valuationDate || report.createdAt }}</p>
        </div>
        <div class="amount-block">
          <span>预测价值</span>
          <strong>{{ formatWan(report.predictedValue || report.valuationAmount || 0) }}</strong>
        </div>
      </div>

      <el-row :gutter="16">
        <el-col v-for="key in dimensionKeys" :key="key" :span="6">
          <el-card shadow="never" class="mini-card">
            <strong>{{ report.dimensionScores?.[key]?.score ?? 0 }}</strong>
            <div>{{ VALUATION_DIMENSION_LABELS[key] }}</div>
          </el-card>
        </el-col>
      </el-row>

      <el-card shadow="never" class="summary-card">
        <h4>总结</h4>
        <p>{{ report.conclusion?.summary || '-' }}</p>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { patentApi, valuationApi } from '@/api'
import { formatWan, normalizeDatasetPatent, VALUATION_DIMENSION_LABELS } from '@/constants/domain'
import type {
  GenerateValuationParams,
  PatentBase,
  PatentDataset,
  ValuationDimensionKey,
  ValuationReport
} from '@/types'

const router = useRouter()

const dimensionKeys: ValuationDimensionKey[] = ['technologicalInnovation', 'marketPotential', 'legalStatus', 'economicValue']

const activeStep = ref(0)
const searching = ref(false)
const generating = ref(false)

const datasets = ref<PatentDataset[]>([])
const searchResults = ref<PatentBase[]>([])
const selectedPatent = ref<PatentBase | null>(null)
const report = ref<ValuationReport | null>(null)

const searchForm = reactive({
  datasetId: undefined as number | undefined,
  query: ''
})

const weights = reactive<Record<ValuationDimensionKey, number>>({
  technologicalInnovation: 30,
  marketPotential: 25,
  legalStatus: 20,
  economicValue: 25
})

const totalWeight = computed(() => dimensionKeys.reduce((sum, key) => sum + weights[key], 0))

const loadDatasets = async () => {
  try {
    datasets.value = await patentApi.getPatentDatasets()
  } catch (error: any) {
    datasets.value = []
    ElMessage.error(error.message || '加载数据集失败')
  }
}

const searchDatasetPatents = async () => {
  if (!searchForm.datasetId) {
    ElMessage.warning('请先选择数据集')
    return
  }
  if (!searchForm.query.trim()) {
    ElMessage.warning('请输入关键词或公开号')
    return
  }

  searching.value = true
  try {
    const response = await patentApi.searchPatentDataset(searchForm.datasetId, {
      query: searchForm.query.trim(),
      page: 0,
      size: 20
    })
    const dataset = datasets.value.find(item => item.id === searchForm.datasetId)
    searchResults.value = (response.content || []).map(item => {
      const patent = normalizeDatasetPatent(item)
      return {
        ...patent,
        datasetId: patent.datasetId || searchForm.datasetId,
        datasetName: patent.datasetName || dataset?.name || '',
        category: patent.category || dataset?.category || ''
      }
    })
    if (!searchResults.value.length) {
      ElMessage.info('当前数据集下没有找到匹配专利')
    }
  } catch (error: any) {
    searchResults.value = []
    ElMessage.error(error.message || '搜索失败')
  } finally {
    searching.value = false
  }
}

const selectPatent = (patent: PatentBase) => {
  selectedPatent.value = { ...patent }
  ElMessage.success('已选中目标专利')
}

const generateEvaluation = async () => {
  if (!selectedPatent.value?.datasetId || !selectedPatent.value.recordId) {
    ElMessage.warning('请先选择数据集中的专利')
    return
  }

  generating.value = true
  try {
    const params: GenerateValuationParams = {
      patentSource: 'EXTERNAL',
      datasetId: selectedPatent.value.datasetId,
      recordId: selectedPatent.value.recordId,
      patentCategory: selectedPatent.value.category,
      patentPublicNum: selectedPatent.value.publicNum,
      modelVersion: 'v2.0',
      weights: { ...weights }
    }
    report.value = await valuationApi.generateValuationReport(params)
    ElMessage.success('评估完成')
    router.push({
      path: '/valuation',
      query: {
        datasetId: String(selectedPatent.value.datasetId),
        recordId: selectedPatent.value.recordId,
        patentPublicNum: selectedPatent.value.publicNum || '',
        patentCategory: selectedPatent.value.category || ''
      }
    })
  } catch (error: any) {
    ElMessage.error(error.message || '生成评估失败')
  } finally {
    generating.value = false
  }
}

onMounted(() => {
  void loadDatasets()
})
</script>

<style scoped>
.evaluation-page {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.panel {
  border-radius: 20px;
}

.step-section {
  margin-top: 24px;
  display: grid;
  gap: 20px;
}

.section-head h3 {
  margin: 0 0 8px;
}

.section-head p {
  margin: 0;
  color: var(--el-text-color-secondary);
}

.search-form,
.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.actions {
  justify-content: flex-end;
}

.selected-alert {
  margin-top: 8px;
}

.weight-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.weight-card,
.mini-card,
.summary-card {
  border-radius: 16px;
}

.weight-card {
  padding: 16px;
  border: 1px solid var(--el-border-color-light);
}

.amount-block {
  text-align: right;
}

.amount-block strong {
  display: block;
  font-size: 28px;
}

@media (max-width: 900px) {
  .weight-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
