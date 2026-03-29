<template>
  <div class="page-container">
    <div class="glass-header">
      <div class="header-title-block">
        <h2 class="glass-page-title text-gradient-cyan">需求广场</h2>
        <p class="header-subtitle">发现合作机会，快速筛选并匹配高价值技术需求。</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="goToDemandPublish" class="btn-primary">
          <el-icon><Plus /></el-icon>
          发布需求
        </el-button>
      </div>
    </div>

    <div class="page-content">
      <div class="search-section panel-glow mb-lg">
        <div class="search-header">
          <span class="search-title">
            <el-icon><Search /></el-icon>
            需求筛选
          </span>
        </div>
        <el-form :model="searchForm" class="glass-form compact-search-form">
          <el-form-item label="关键词" class="main-search-item">
            <el-input
              v-model="searchForm.query"
              placeholder="请输入标题/关键词"
              @keyup.enter="searchRequirements"
              class="glass-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="技术方向">
            <el-select v-model="searchForm.techDirection" placeholder="全部方向" class="glass-input" clearable>
              <el-option
                v-for="item in TECH_DIRECTION_OPTIONS"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="合作模式">
            <el-select v-model="searchForm.cooperationMode" placeholder="全部模式" class="glass-input" clearable>
              <el-option
                v-for="item in COOPERATION_MODE_OPTIONS"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部状态" class="glass-input" clearable>
              <el-option label="待处理" value="PENDING" />
              <el-option label="处理中" value="PROCESSING" />
              <el-option label="已完成" value="COMPLETED" />
              <el-option label="失败" value="FAILED" />
            </el-select>
          </el-form-item>

          <div class="search-action-group">
            <el-button type="primary" @click="searchRequirements" class="btn-primary">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button text @click="resetSearch" class="btn-text">清空筛选</el-button>
          </div>
        </el-form>
      </div>

      <div class="requirement-list panel-glow">
        <el-table
          :data="displayRequirementList"
          v-loading="loading"
          style="width: 100%"
          class="glass-table"
          :header-cell-style="{ background: 'var(--bg-card-header)', color: 'var(--brand-cyan)', borderBottom: '1px solid var(--border-color)' }"
          :row-style="{ background: 'transparent', color: 'var(--text-primary)' }"
        >
          <el-table-column prop="id" label="ID" width="90">
            <template #default="{ row }">
              <el-button link type="primary" class="id-link" @click="viewRequirement(row)">#{{ row.id }}</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" show-overflow-tooltip>
            <template #default="{ row }">
              <el-button link type="primary" class="title-link" @click="viewRequirement(row)">{{ row.title }}</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="techDirection" label="技术方向" width="220" show-overflow-tooltip />
          <el-table-column prop="cooperationMode" label="合作模式" width="120" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getRequirementStatusTagType(row.status)" effect="light" round>
                {{ getRequirementStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdDate" label="发布时间" width="150" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button size="small" type="primary" link @click="viewRequirement(row)">查看详情</el-button>
                <el-button size="small" type="success" link @click="startMatching(row)">智能匹配</el-button>
              </div>
            </template>
          </el-table-column>
          <template #empty>
            <div class="empty-state">
              <div class="empty-icon">
                <el-icon><FolderOpened /></el-icon>
              </div>
              <h4>暂无匹配需求</h4>
              <p>可调整筛选条件，或发布第一条需求。</p>
              <el-button type="primary" class="btn-primary" @click="goToDemandPublish">去发布需求</el-button>
            </div>
          </template>
        </el-table>

        <div class="pagination-wrapper">
          <span class="table-total-text" v-if="!loading">{{ totalText }}</span>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="displayTotal"
            layout="sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            background
          />
        </div>
      </div>
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      :title="dialogTitle"
      width="60%"
      :before-close="closeDetailDialog"
      class="glass-dialog match-result-dialog"
    >
      <el-descriptions :column="2" border class="glass-descriptions">
        <el-descriptions-item label="ID">{{ currentRequirement.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentRequirement.title }}</el-descriptions-item>
        <el-descriptions-item label="技术方向" v-if="currentRequirement.techDirection">{{ currentRequirement.techDirection }}</el-descriptions-item>
        <el-descriptions-item label="合作模式" v-if="currentRequirement.cooperationMode">{{ currentRequirement.cooperationMode }}</el-descriptions-item>
        <el-descriptions-item label="关键词" v-if="currentRequirement.keywords" :span="2">
          {{ currentRequirement.keywords }}
        </el-descriptions-item>
        <el-descriptions-item label="详情" v-if="currentRequirement.description" :span="2">
          {{ currentRequirement.description }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getRequirementStatusTagType(currentRequirement.status)" effect="dark">
            {{ getRequirementStatusText(currentRequirement.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentRequirement.createdDate }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog
      v-model="matchingDialogVisible"
      :title="`需求匹配结果 - ${currentRequirement.title}`"
      width="80%"
      :before-close="closeMatchingDialog"
      class="glass-dialog"
    >
      <el-tabs v-model="activeTab" class="glass-tabs">
        <el-tab-pane label="匹配专利" name="patents">
          <div class="match-content">
            <el-table
              :data="matchedPatents"
              v-loading="patentLoading"
              style="width: 100%"
              class="glass-table"
              :header-cell-style="{ background: 'var(--bg-card-header)', color: 'var(--brand-cyan)', borderBottom: '1px solid var(--border-color)' }"
              :row-style="{ background: 'transparent', color: 'var(--text-primary)' }"
            >
              <el-table-column label="专利类别" width="120">
                <template #default="{ row }">
                  <el-tag :type="getPatentCategoryTagType(row.category)" effect="light" round>
                    {{ getPatentCategoryText(row.category) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="publicNum" label="公开号" width="160" />
              <el-table-column prop="title" label="标题" show-overflow-tooltip />
              <el-table-column prop="applicant" label="申请人" width="180" show-overflow-tooltip />
              <el-table-column prop="inventor" label="发明人" width="150" show-overflow-tooltip />
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button size="small" type="primary" link @click="viewPatentDetail(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="match-action-row">
              <el-button type="primary" @click="persistPatentMatches" class="btn-primary">保存专利匹配结果</el-button>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="匹配专家" name="experts">
          <div class="match-content">
            <el-table
              :data="matchedExperts"
              v-loading="expertLoading"
              style="width: 100%"
              class="glass-table"
              :header-cell-style="{ background: 'var(--bg-card-header)', color: 'var(--brand-cyan)', borderBottom: '1px solid var(--border-color)' }"
              :row-style="{ background: 'transparent', color: 'var(--text-primary)' }"
            >
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="姓名" width="120" />
              <el-table-column prop="field" label="领域" width="180" show-overflow-tooltip />
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button size="small" type="primary" link @click="viewExpertDetail(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="match-action-row">
              <el-button type="primary" @click="persistExpertMatches" class="btn-primary">保存专家匹配结果</el-button>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <el-dialog
      v-model="patentDetailDialogVisible"
      title="专利详情"
      width="70%"
      :before-close="closePatentDetailDialog"
      class="glass-dialog"
    >
      <el-descriptions v-loading="patentDetailLoading" :column="2" border class="glass-descriptions">
        <el-descriptions-item label="公开号">{{ currentPatent.publicNum }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentPatent.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentPatent.applicant || '未提供' }}</el-descriptions-item>
        <el-descriptions-item label="发明人">{{ currentPatent.inventor || '未提供' }}</el-descriptions-item>
        <el-descriptions-item label="IPC分类">{{ currentPatent.ipc || '未提供' }}</el-descriptions-item>
        <el-descriptions-item label="法律状态" v-if="currentPatent.legalStatus">{{ currentPatent.legalStatus }}</el-descriptions-item>
        <el-descriptions-item label="摘要" :span="2" v-if="currentPatent.abstractText">
          <div class="details-text">{{ currentPatent.abstractText }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="详情" :span="2" v-if="currentPatent.patentDetails">
          <div class="details-text">{{ currentPatent.patentDetails }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Search, FolderOpened } from '@element-plus/icons-vue'
import { patentApi, requirementApi } from '@/api'
import {
  COOPERATION_MODE_OPTIONS,
  TECH_DIRECTION_OPTIONS,
  getPatentCategoryTagType,
  getPatentCategoryText,
  getRequirementStatusTagType,
  getRequirementStatusText,
  normalizeAiPatent
} from '@/constants/domain'
import type { MatchedExpert, MatchedPatent, PatentBase, Requirement, RequirementStatus } from '@/types'

type PatentMatchRow = MatchedPatent & Partial<PatentBase>

const router = useRouter()

const searchForm = reactive({
  query: '',
  techDirection: '',
  cooperationMode: '',
  status: '' as RequirementStatus | ''
})

const requirementList = ref<Requirement[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const dialogTitle = ref('')
const currentRequirement = ref<Requirement>({} as Requirement)
const matchingDialogVisible = ref(false)
const activeTab = ref('patents')
const matchedPatents = ref<PatentMatchRow[]>([])
const matchedExperts = ref<MatchedExpert[]>([])
const patentLoading = ref(false)
const expertLoading = ref(false)
const patentDetailDialogVisible = ref(false)
const patentDetailLoading = ref(false)
const currentPatent = ref<PatentBase>({} as PatentBase)

const displayRequirementList = computed(() => {
  const query = searchForm.query.trim().toLowerCase()
  return requirementList.value.filter(item => {
    const queryMatch =
      !query ||
      (item.title || '').toLowerCase().includes(query) ||
      (item.description || '').toLowerCase().includes(query) ||
      (item.keywords || '').toLowerCase().includes(query)
    const techMatch = !searchForm.techDirection || item.techDirection === searchForm.techDirection
    const coopMatch = !searchForm.cooperationMode || item.cooperationMode === searchForm.cooperationMode
    const statusMatch = !searchForm.status || item.status === searchForm.status
    return queryMatch && techMatch && coopMatch && statusMatch
  })
})

const displayTotal = computed(() => displayRequirementList.value.length)
const totalText = computed(() => (displayTotal.value === 0 ? '暂无匹配需求' : `共 ${displayTotal.value} 条需求`))

const goToDemandPublish = () => {
  router.push('/demand')
}

const searchRequirements = async () => {
  loading.value = true
  try {
    const response = await requirementApi.getRequirements({
      query: searchForm.query,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    requirementList.value = (response?.content || []).sort((a, b) => a.id - b.id)
    total.value = response?.totalElements || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取需求列表失败')
    requirementList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.query = ''
  searchForm.techDirection = ''
  searchForm.cooperationMode = ''
  searchForm.status = ''
  currentPage.value = 1
  void searchRequirements()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  void searchRequirements()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  void searchRequirements()
}

const viewRequirement = (row: Requirement) => {
  currentRequirement.value = row
  dialogTitle.value = '需求详情'
  detailDialogVisible.value = true
}

const startMatching = async (row: Requirement) => {
  currentRequirement.value = row
  activeTab.value = 'patents'
  matchingDialogVisible.value = true
  await loadMatchResults(row)
}

const loadMatchResults = async (requirement: Requirement) => {
  patentLoading.value = true
  matchedPatents.value = []
  try {
    const response = await requirementApi.aiMatchPatents({
      requirement: [requirement.title, requirement.description].filter(Boolean).join(' '),
      sessionId: `requirement_${requirement.id}`
    })
    matchedPatents.value = response.patents.map(item => {
      const patent = normalizeAiPatent(item)
      return {
        datasetId: patent.datasetId,
        datasetCode: patent.datasetCode,
        datasetName: patent.datasetName,
        tableName: patent.tableName,
        recordId: patent.recordId,
        category: patent.category,
        publicNum: patent.publicNum,
        title: patent.title,
        applicant: patent.applicant || '',
        inventor: patent.inventor || '',
        abstractText: patent.abstractText,
        ipc: patent.ipc,
        legalStatus: patent.legalStatus
      }
    })
  } catch (error: any) {
    ElMessage.error(error.message || '获取专利匹配结果失败')
  } finally {
    patentLoading.value = false
  }

  expertLoading.value = true
  try {
    matchedExperts.value = await requirementApi.matchExpertsForRequirement(requirement.id)
  } catch (error: any) {
    ElMessage.error(error.message || '获取专家匹配结果失败')
  } finally {
    expertLoading.value = false
  }
}

const viewPatentDetail = async (row: PatentMatchRow) => {
  patentDetailLoading.value = true
  patentDetailDialogVisible.value = true
  currentPatent.value = {
    publicNum: row.publicNum,
    title: row.title,
    abstractText: row.abstractText || '',
    applicant: row.applicant || '',
    inventor: row.inventor || '',
    ipc: row.ipc || '',
    legalStatus: row.legalStatus || ''
  } as PatentBase

  try {
    if (row.datasetId && row.recordId) {
      currentPatent.value = await patentApi.getPatentDetail(row.datasetId, row.recordId)
    } else {
      currentPatent.value = await patentApi.getPatent(row.category, row.publicNum)
    }
  } catch {
    currentPatent.value = {
      ...currentPatent.value,
      patentDetails: row.abstractText || ''
    } as PatentBase
  } finally {
    patentDetailLoading.value = false
  }
}

const viewExpertDetail = (row: MatchedExpert) => {
  ElMessage.info(`专家 ${row.name} 的详情接口暂未提供，当前展示基础信息。`)
}

const persistPatentMatches = async () => {
  try {
    const items = matchedPatents.value.map(patent => ({
      patentCategory: patent.category,
      patentPublicNum: patent.publicNum,
      datasetId: patent.datasetId,
      recordId: patent.recordId
    }))
    await requirementApi.persistPatentMatches(currentRequirement.value.id, { items })
    ElMessage.success('专利匹配结果已保存')
  } catch (error: any) {
    ElMessage.error(error.message || '保存专利匹配结果失败')
  }
}

const persistExpertMatches = async () => {
  try {
    const items = matchedExperts.value.map(expert => ({ expertId: expert.id }))
    await requirementApi.persistExpertMatches(currentRequirement.value.id, { items })
    ElMessage.success('专家匹配结果已保存')
  } catch (error: any) {
    ElMessage.error(error.message || '保存专家匹配结果失败')
  }
}

const closeDetailDialog = () => {
  detailDialogVisible.value = false
  currentRequirement.value = {} as Requirement
}

const closeMatchingDialog = () => {
  matchingDialogVisible.value = false
  matchedPatents.value = []
  matchedExperts.value = []
}

const closePatentDetailDialog = () => {
  patentDetailDialogVisible.value = false
  currentPatent.value = {} as PatentBase
}

onMounted(() => {
  void searchRequirements()
})
</script>

<style scoped>
.header-title-block {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-subtitle {
  margin: 0;
  color: rgba(217, 234, 255, 0.76);
  font-size: 13px;
}

.header-actions .btn-primary {
  min-width: 132px;
  box-shadow: 0 10px 22px rgba(61, 125, 255, 0.24);
}

.search-section {
  padding: 24px;
  border-radius: 16px;
  background: linear-gradient(145deg, rgba(8, 26, 50, 0.88), rgba(11, 38, 72, 0.8)) !important;
  border: 1px solid rgba(134, 196, 255, 0.16) !important;
}

.search-header {
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(134, 196, 255, 0.14);
}

.search-title {
  font-size: 18px;
  font-weight: 700;
  color: #d8efff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.compact-search-form {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr auto;
  gap: 14px;
  align-items: end;
}

.main-search-item {
  min-width: 260px;
}

.search-action-group {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 2px;
}

.btn-text {
  color: rgba(214, 232, 255, 0.8);
}

.btn-text:hover {
  color: #7ec7ff;
}

.glass-form :deep(.el-form-item__label) {
  color: #d9edff;
  font-weight: 600;
  margin-bottom: 6px;
}

.glass-input :deep(.el-input__wrapper),
.glass-input :deep(.el-select__wrapper) {
  background-color: rgba(255, 255, 255, 0.08) !important;
  box-shadow: 0 0 0 1px rgba(134, 196, 255, 0.18) inset !important;
  border-radius: 10px;
}

.glass-input :deep(.el-input__wrapper:hover),
.glass-input :deep(.el-input__wrapper.is-focus),
.glass-input :deep(.el-select__wrapper:hover),
.glass-input :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 2px rgba(116, 196, 255, 0.4) inset !important;
}

.glass-input :deep(.el-input__inner),
.glass-input :deep(.el-select__selected-item),
.glass-input :deep(.el-select__placeholder) {
  color: #f2f9ff !important;
}

.requirement-list {
  padding: 24px;
  border-radius: 16px;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  background: linear-gradient(145deg, rgba(8, 26, 50, 0.88), rgba(11, 38, 72, 0.8)) !important;
  border: 1px solid rgba(134, 196, 255, 0.14) !important;
}

.glass-table {
  --el-table-border-color: rgba(61, 125, 255, 0.2);
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--bg-card-header);
  --el-table-row-hover-bg-color: rgba(61, 125, 255, 0.1);
  --el-text-color-regular: var(--text-secondary);
}

.pagination-wrapper {
  margin-top: auto;
  padding-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid rgba(61, 125, 255, 0.12);
}

.table-total-text {
  color: rgba(214, 232, 255, 0.76);
  font-size: 13px;
}

.id-link,
.title-link {
  font-weight: 600;
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.empty-state {
  min-height: 290px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.empty-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  color: #8fd4ff;
  background: rgba(61, 125, 255, 0.18);
}

.empty-state h4 {
  margin: 0;
  color: #f1f8ff;
  font-size: 18px;
}

.empty-state p {
  margin: 0 0 8px 0;
  color: rgba(214, 232, 255, 0.76);
  font-size: 13px;
}

:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background-color: var(--color-primary);
}

:deep(.el-pagination.is-background .el-pager li) {
  background-color: rgba(255, 255, 255, 0.08);
  color: #d9edff;
}

:deep(.glass-dialog) {
  background: var(--bg-surface);
  border: 1px solid rgba(61, 125, 255, 0.22);
  box-shadow: var(--shadow-lg);
}

:deep(.glass-dialog .el-dialog__title) {
  color: var(--text-primary);
}

:deep(.match-result-dialog .el-dialog) {
  background: linear-gradient(180deg, #fbfdff 0%, #f3f8ff 100%);
  border: 1px solid rgba(58, 113, 196, 0.22);
}

:deep(.match-result-dialog .el-dialog__header) {
  border-bottom: 1px solid rgba(58, 113, 196, 0.14);
  padding-bottom: 18px;
}

:deep(.match-result-dialog .el-dialog__title) {
  color: #183a62;
  font-weight: 700;
}

:deep(.match-result-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: #6a7f99;
}

:deep(.match-result-dialog .el-dialog__body) {
  color: #284764;
}

:deep(.glass-descriptions) {
  --el-descriptions-table-border: 1px solid rgba(61, 125, 255, 0.2);
  --el-descriptions-item-bordered-label-background: var(--bg-card-header);
}

:deep(.glass-descriptions .el-descriptions__label) {
  color: #3a5c93 !important;
}

:deep(.glass-descriptions .el-descriptions__content) {
  color: var(--text-primary) !important;
  background: transparent !important;
}

:deep(.glass-tabs .el-tabs__item) {
  color: var(--text-secondary);
}

:deep(.glass-tabs .el-tabs__item.is-active) {
  color: var(--color-primary);
}

:deep(.glass-tabs .el-tabs__nav-wrap::after) {
  background-color: rgba(61, 125, 255, 0.16);
}

:deep(.match-result-dialog .glass-tabs .el-tabs__item) {
  color: #6b7f97;
  font-weight: 600;
}

:deep(.match-result-dialog .glass-tabs .el-tabs__item.is-active) {
  color: #1f67d8;
}

:deep(.match-result-dialog .glass-tabs .el-tabs__active-bar) {
  background: linear-gradient(90deg, #2396d8, #2e68eb);
}

:deep(.match-result-dialog .glass-table) {
  --el-table-border-color: rgba(58, 113, 196, 0.14);
  --el-table-bg-color: rgba(255, 255, 255, 0.72);
  --el-table-tr-bg-color: transparent;
  --el-table-row-hover-bg-color: rgba(46, 104, 235, 0.06);
}

:deep(.match-result-dialog .glass-table th.el-table__cell) {
  background: linear-gradient(180deg, #eef4ff 0%, #e6eefc 100%) !important;
  color: #3f5d80 !important;
  border-bottom: 1px solid rgba(58, 113, 196, 0.14) !important;
}

:deep(.match-result-dialog .glass-table td.el-table__cell) {
  background: transparent !important;
  border-bottom: 1px solid rgba(58, 113, 196, 0.08);
}

:deep(.match-result-dialog .glass-table .el-table__cell .cell) {
  color: #1f3852 !important;
}

:deep(.match-result-dialog .glass-table .el-button.is-link) {
  color: #1f67d8 !important;
  font-weight: 600;
}

:deep(.match-result-dialog .glass-table .el-button.is-link:hover) {
  color: #0f4fb7 !important;
}

:deep(.match-result-dialog .el-tag) {
  border-color: rgba(72, 186, 110, 0.16);
}

:deep(.match-result-dialog .el-tag.el-tag--success) {
  color: #1f7a43;
  background: rgba(46, 204, 113, 0.1);
}

:deep(.match-result-dialog .el-tag.el-tag--warning) {
  color: #92621a;
  background: rgba(245, 158, 11, 0.1);
}

.match-content {
  min-height: 300px;
  padding: 10px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.48);
}

.match-action-row {
  text-align: center;
  margin-top: 20px;
}

.match-action-row .btn-primary {
  min-width: 220px;
  box-shadow: 0 12px 26px rgba(46, 104, 235, 0.18);
}

.details-text {
  white-space: pre-wrap;
  line-height: 1.6;
}

:deep(.compact-search-form .el-input__inner::placeholder),
:deep(.compact-search-form .el-select__placeholder) {
  color: rgba(214, 232, 255, 0.68) !important;
}

:deep(.glass-table .el-table__cell .cell) {
  color: #edf6ff;
}

@media (max-width: 768px) {
  .compact-search-form {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .search-action-group {
    justify-content: stretch;
    flex-direction: column;
    padding-bottom: 0;
  }

  .search-action-group :deep(.el-button) {
    width: 100%;
    margin: 0;
  }

  .search-header,
  .requirement-list {
    padding-left: 16px;
    padding-right: 16px;
  }

  .pagination-wrapper {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
@media (max-width: 480px) {
  .search-header,
  .requirement-list {
    padding-left: 14px;
    padding-right: 14px;
  }
}
</style>
