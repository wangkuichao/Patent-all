<template>
  <div class="source-page">
    <el-card>
      <template #header>
        <div class="header-row">
          <strong>专利数据源</strong>
          <el-tag type="info">当前展示运行中的真实连接信息</el-tag>
        </div>
      </template>

      <el-alert
        title="这里展示当前系统接入的数据源、表结构和字段信息。为避免误操作影响运行环境，本页暂不开放在线新增、删除和编辑。"
        type="info"
        :closable="false"
        class="mb-4"
      />

      <el-table :data="sources" v-loading="loading" @row-click="selectSource">
        <el-table-column prop="name" label="名称" min-width="180" />
        <el-table-column prop="code" label="编码" width="160" />
        <el-table-column prop="sourceType" label="类型" width="160" />
        <el-table-column prop="jdbcUrl" label="JDBC 地址" min-width="280" show-overflow-tooltip />
        <el-table-column label="启用" width="100">
          <template #default="{ row }">{{ row.enabled ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="内置" width="100">
          <template #default="{ row }">{{ row.builtIn ? '是' : '否' }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="selectedSource" class="preview-card">
      <template #header>
        <strong>数据源预览：{{ selectedSource.name }}</strong>
      </template>

      <div class="preview-layout">
        <div>
          <div class="toolbar-row">
            <span>数据表 / 视图</span>
            <el-button text @click="loadTables">刷新</el-button>
          </div>
          <el-table :data="tables" height="360" @row-click="selectTable">
            <el-table-column prop="name" label="表名" min-width="180" />
          </el-table>
        </div>

        <div>
          <div class="toolbar-row">
            <span>字段预览</span>
            <span v-if="selectedTableName" class="muted">{{ selectedTableName }}</span>
          </div>
          <el-table :data="columns" height="360">
            <el-table-column prop="name" label="字段名" min-width="180" />
            <el-table-column prop="type" label="类型" min-width="140" />
            <el-table-column prop="size" label="长度" width="100" />
          </el-table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { PatentDataSource, TableColumnInfo, TableInfo } from '@/types/cms'

type ApiEnvelope<T> = {
  code: number
  message: string
  data: T
}

const loading = ref(false)
const sources = ref<PatentDataSource[]>([])
const selectedSource = ref<PatentDataSource | null>(null)
const tables = ref<TableInfo[]>([])
const columns = ref<TableColumnInfo[]>([])
const selectedTableName = ref('')

const getAdminToken = () => localStorage.getItem('adminToken') || ''

const fetchAdminJson = async <T>(path: string): Promise<T> => {
  const token = getAdminToken()
  const response = await fetch(`/api${path}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  })

  const body = await response.json()
  if (!response.ok) {
    throw new Error(body?.message || body?.error || '请求失败')
  }

  if (body && typeof body === 'object' && 'code' in body) {
    const envelope = body as ApiEnvelope<T>
    if (envelope.code !== 0) {
      throw new Error(envelope.message || '请求失败')
    }
    return envelope.data
  }

  return body as T
}

const resetPreview = () => {
  tables.value = []
  columns.value = []
  selectedTableName.value = ''
}

const load = async () => {
  loading.value = true
  try {
    let nextSources = await adminApi.listSources()
    if (!Array.isArray(nextSources) || !nextSources.length) {
      nextSources = await fetchAdminJson<PatentDataSource[]>('/admin/patent-sources')
    }

    sources.value = nextSources
    if (!selectedSource.value && sources.value.length) {
      await selectSource(sources.value[0])
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载数据源失败')
  } finally {
    loading.value = false
  }
}

const selectSource = async (row: PatentDataSource) => {
  selectedSource.value = row
  resetPreview()
  await loadTables()
}

const loadTables = async () => {
  if (!selectedSource.value) return
  try {
    let nextTables = await adminApi.listTables(selectedSource.value.id)
    if (!Array.isArray(nextTables) || !nextTables.length) {
      nextTables = await fetchAdminJson<TableInfo[]>(`/admin/patent-sources/${selectedSource.value.id}/tables`)
    }
    tables.value = nextTables
  } catch (error: any) {
    ElMessage.error(error.message || '加载数据表失败')
  }
}

const selectTable = async (row: TableInfo) => {
  if (!selectedSource.value) return
  selectedTableName.value = row.name
  try {
    let nextColumns = await adminApi.listColumns(selectedSource.value.id, row.name)
    if (!Array.isArray(nextColumns) || !nextColumns.length) {
      nextColumns = await fetchAdminJson<TableColumnInfo[]>(
        `/admin/patent-sources/${selectedSource.value.id}/tables/${encodeURIComponent(row.name)}/columns`
      )
    }
    columns.value = nextColumns
  } catch (error: any) {
    ElMessage.error(error.message || '加载字段失败')
  }
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.source-page { display: grid; gap: 16px; }
.header-row, .toolbar-row { display: flex; justify-content: space-between; align-items: center; }
.preview-card :deep(.el-card__body) { padding-top: 12px; }
.preview-layout { display: grid; grid-template-columns: minmax(240px, 0.9fr) minmax(0, 1.1fr); gap: 16px; }
.muted { color: var(--text-secondary); font-size: 12px; }
.mb-4 { margin-bottom: 16px; }
@media (max-width: 900px) { .preview-layout { grid-template-columns: 1fr; } }
</style>
