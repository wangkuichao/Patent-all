<template>
  <div class="dataset-page">
    <el-card>
      <template #header>
        <div class="header-row">
          <strong>专利数据集</strong>
          <el-tag type="info">展示当前系统启用的数据集和索引状态</el-tag>
        </div>
      </template>

      <div class="es-toolbar">
        <div class="es-status">
          <span class="status-label">ES 索引：</span>
          <el-tag :type="esStatus?.exists ? 'success' : 'warning'">
            {{ esStatus?.exists ? '已创建' : '未创建' }}
          </el-tag>
          <span>文档数：{{ esStatus?.docCount ?? '--' }}</span>
          <span>启用数据集：{{ esStatus?.enabledDatasetCount ?? '--' }}</span>
        </div>
        <div class="es-actions">
          <el-button :loading="reindexing" @click="loadEsStatus">刷新状态</el-button>
          <el-button type="primary" :loading="reindexing" @click="reindexSelected">重建所选索引</el-button>
          <el-button type="warning" plain :loading="reindexing" @click="reindexAllEnabled">重建全部启用索引</el-button>
        </div>
      </div>

      <el-alert
        title="这里展示系统内置专利数据集的分类、表名与 Elasticsearch 索引状态。数据集结构由后端统一维护。"
        type="info"
        :closable="false"
        class="mb-4"
      />

      <el-table :data="datasets" v-loading="loading" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="name" label="名称" min-width="180" />
        <el-table-column prop="code" label="编码" width="160" />
        <el-table-column prop="tableName" label="表名" min-width="180" />
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column label="启用" width="100">
          <template #default="{ row }">{{ row.enabled ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="内置" width="100">
          <template #default="{ row }">{{ row.builtIn ? '是' : '否' }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { PatentDataset, PatentEsStatusResponse } from '@/types/cms'

const loading = ref(false)
const reindexing = ref(false)
const datasets = ref<PatentDataset[]>([])
const selectedRows = ref<PatentDataset[]>([])
const esStatus = ref<PatentEsStatusResponse | null>(null)

const loadBase = async () => {
  loading.value = true
  try {
    datasets.value = await adminApi.listDatasets()
  } catch (error: any) {
    ElMessage.error(error.message || '加载数据集失败')
  } finally {
    loading.value = false
  }
}

const loadEsStatus = async () => {
  try {
    esStatus.value = await adminApi.getPatentEsStatus()
  } catch (error: any) {
    ElMessage.error(error.message || '加载 ES 状态失败')
  }
}

const handleSelectionChange = (rows: PatentDataset[]) => {
  selectedRows.value = rows
}

const reindexSelected = async () => {
  if (!selectedRows.value.length) {
    ElMessage.warning('请先勾选要重建索引的数据集')
    return
  }
  reindexing.value = true
  try {
    await adminApi.reindexPatentEs({ datasetIds: selectedRows.value.map(item => item.id) })
    ElMessage.success('所选数据集索引已开始重建')
    await loadEsStatus()
  } catch (error: any) {
    ElMessage.error(error.message || '重建所选索引失败')
  } finally {
    reindexing.value = false
  }
}

const reindexAllEnabled = async () => {
  reindexing.value = true
  try {
    await adminApi.reindexPatentEs({})
    ElMessage.success('全部启用数据集索引已开始重建')
    await loadEsStatus()
  } catch (error: any) {
    ElMessage.error(error.message || '重建全部索引失败')
  } finally {
    reindexing.value = false
  }
}

onMounted(() => {
  void Promise.all([loadBase(), loadEsStatus()])
})
</script>

<style scoped>
.dataset-page { display: grid; gap: 16px; }
.header-row, .es-toolbar, .es-status, .es-actions { display: flex; align-items: center; }
.header-row, .es-toolbar { justify-content: space-between; }
.es-status, .es-actions { gap: 12px; flex-wrap: wrap; }
.status-label { color: var(--text-secondary); }
.mb-4 { margin-bottom: 16px; }
</style>
