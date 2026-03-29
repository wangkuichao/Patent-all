<template>
  <div class="page-container patent-manage-page">
    <div class="page-header">
      <div>
        <h2>我的专利</h2>
        <p>用户自有专利仍按原逻辑管理，分类选项来自后台启用数据集。</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openCreateDialog">新增专利</el-button>
        <el-button @click="loadUserPatents">刷新</el-button>
      </div>
    </div>

    <el-card class="panel" shadow="never">
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.query" placeholder="标题 / 公开号 / 申请人" @keyup.enter="searchUserPatents" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" clearable placeholder="全部分类" style="width: 220px">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchUserPatents">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="userPatents" v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="180" show-overflow-tooltip />
        <el-table-column prop="publicNum" label="公开号" width="180" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" min-width="180" show-overflow-tooltip />
        <el-table-column prop="visibility" label="可见性" width="120">
          <template #default="{ row }">
            <el-tag :type="row.visibility === 'PUBLIC' ? 'success' : 'warning'">
              {{ row.visibility === 'PUBLIC' ? '公开' : '私有' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewPatent(row)">查看</el-button>
            <el-button link type="primary" @click="editPatent(row)">编辑</el-button>
            <el-button link type="danger" @click="deletePatent(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" @closed="resetForm">
      <el-form ref="formRef" :model="patentForm" :rules="patentRules" label-width="100px">
        <el-form-item label="分类" prop="category">
          <el-select v-model="patentForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="patentForm.title" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="公开号">
              <el-input v-model="patentForm.publicNum" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IPC">
              <el-input v-model="patentForm.ipc" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="申请人">
              <el-input v-model="patentForm.applicant" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发明人">
              <el-input v-model="patentForm.inventor" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="可见性">
          <el-select v-model="patentForm.visibility" style="width: 100%">
            <el-option label="公开" value="PUBLIC" />
            <el-option label="私有" value="PRIVATE" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="patentForm.abstractText" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPatent">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { patentApi } from '@/api'
import type { CreateUserPatentParams, PatentCategoryOption, UpdateUserPatentParams, UserPatent } from '@/types'

interface PatentFormState extends CreateUserPatentParams {
  id?: number
}

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增专利')
const formRef = ref<FormInstance>()

const categoryOptions = ref<PatentCategoryOption[]>([])
const userPatents = ref<UserPatent[]>([])

const searchForm = reactive({
  query: '',
  category: ''
})

const patentForm = reactive<PatentFormState>({
  category: '',
  title: '',
  publicNum: '',
  abstractText: '',
  ipc: '',
  cpc: '',
  applicant: '',
  inventor: '',
  visibility: 'PUBLIC'
})

const patentRules: FormRules = {
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const loadCategoryOptions = async () => {
  try {
    categoryOptions.value = await patentApi.getPatentCategories()
  } catch (error: any) {
    categoryOptions.value = []
    ElMessage.error(error.message || '加载分类失败')
  }
}

const loadUserPatents = async () => {
  loading.value = true
  try {
    userPatents.value = await patentApi.getUserPatentsList({
      owner: 'me',
      query: searchForm.query.trim() || undefined,
      category: searchForm.category || undefined
    })
  } catch (error: any) {
    userPatents.value = []
    ElMessage.error(error.message || '加载专利列表失败')
  } finally {
    loading.value = false
  }
}

const searchUserPatents = () => {
  void loadUserPatents()
}

const resetSearch = () => {
  searchForm.query = ''
  searchForm.category = ''
  void loadUserPatents()
}

const resetForm = () => {
  Object.assign(patentForm, {
    id: undefined,
    category: '',
    title: '',
    publicNum: '',
    abstractText: '',
    ipc: '',
    cpc: '',
    applicant: '',
    inventor: '',
    visibility: 'PUBLIC'
  })
  formRef.value?.clearValidate()
}

const openCreateDialog = () => {
  dialogTitle.value = '新增专利'
  resetForm()
  dialogVisible.value = true
}

const editPatent = (patent: UserPatent) => {
  dialogTitle.value = '编辑专利'
  Object.assign(patentForm, patent)
  dialogVisible.value = true
}

const submitPatent = async () => {
  await formRef.value?.validate()
  submitting.value = true
  try {
    const payload: CreateUserPatentParams | UpdateUserPatentParams = {
      category: patentForm.category,
      title: patentForm.title,
      publicNum: patentForm.publicNum,
      abstractText: patentForm.abstractText,
      ipc: patentForm.ipc,
      cpc: patentForm.cpc,
      applicant: patentForm.applicant,
      inventor: patentForm.inventor,
      visibility: patentForm.visibility
    }

    if (patentForm.id) {
      await patentApi.updateUserPatent(patentForm.id, payload)
    } else {
      await patentApi.createUserPatent(payload as CreateUserPatentParams)
    }

    dialogVisible.value = false
    await loadUserPatents()
    ElMessage.success('保存成功')
  } catch (error: any) {
    ElMessage.error(error.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

const viewPatent = (patent: UserPatent) => {
  ElMessageBox.alert(
    [
      `标题：${patent.title}`,
      `分类：${patent.category}`,
      `公开号：${patent.publicNum || '-'}`,
      `申请人：${patent.applicant || '-'}`,
      `发明人：${patent.inventor || '-'}`,
      `IPC：${patent.ipc || '-'}`,
      `摘要：${patent.abstractText || '-'}`
    ].join('<br/>'),
    '专利详情',
    { dangerouslyUseHTMLString: true }
  )
}

const deletePatent = async (patent: UserPatent) => {
  try {
    await ElMessageBox.confirm(`确认删除专利“${patent.title}”吗？`, '删除确认', { type: 'warning' })
    await patentApi.deleteUserPatent(patent.id)
    await loadUserPatents()
    ElMessage.success('删除成功')
  } catch {
    // user canceled
  }
}

onMounted(() => {
  void Promise.all([loadCategoryOptions(), loadUserPatents()])
})
</script>

<style scoped>
.patent-manage-page {
  padding: 24px;
  display: grid;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.page-header h2 {
  margin: 0 0 8px;
}

.page-header p {
  margin: 0;
  color: var(--el-text-color-secondary);
}

.header-actions,
.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.panel {
  border-radius: 20px;
}
</style>
