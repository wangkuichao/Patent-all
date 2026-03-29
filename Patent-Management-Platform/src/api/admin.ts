import axios from 'axios'
import type {
  AdminLoginResponse,
  AdminProfile,
  AdminSqlExecution,
  CmsArticle,
  HomeContentPayload,
  PatentDataSource,
  PatentDataset,
  PatentEsReindexRequest,
  PatentEsStatusResponse,
  SqlExecuteResponse,
  TableColumnInfo,
  TableInfo
} from '@/types/cms'

const BASE_URL = String(import.meta.env.VITE_API_BASE_URL || '/api').replace(/['"]/g, '').trim().replace(/\/+$/, '')

type Wrapped<T> = {
  code: number
  message: string
  data: T
}

const client = axios.create({
  baseURL: BASE_URL,
  timeout: 180000,
  headers: {
    'Content-Type': 'application/json'
  }
})

const isApiEnvelope = <T>(value: unknown): value is Wrapped<T> => {
  if (!value || typeof value !== 'object' || Array.isArray(value)) {
    return false
  }
  return Object.prototype.hasOwnProperty.call(value, 'code')
}

const normalizeError = (error: any) => {
  const message =
    error?.response?.data?.message
    || error?.response?.data?.error
    || error?.message
    || '请求失败'
  return new Error(message)
}

client.interceptors.request.use((config) => {
  const isLogin = config.url?.includes('/auth/login')
  if (!isLogin) {
    const token = localStorage.getItem('adminToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const data = response.data
    if (!isApiEnvelope(data)) {
      return data
    }
    if (data.code !== 0) {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return data.data
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminProfile')
      if (!window.location.pathname.startsWith('/admin/login')) {
        window.location.href = '/admin/login'
      }
    }
    return Promise.reject(normalizeError(error))
  }
)

export const adminApi = {
  async login(payload: { username: string; password: string }) {
    const token = await client.post<any, string>('/auth/login', payload)
    return {
      token,
      admin: {
        id: 0,
        username: payload.username,
        displayName: payload.username,
        status: 'ACTIVE'
      }
    } satisfies AdminLoginResponse
  },

  getMe() {
    return client
      .get<any, { user?: { id?: number; username?: string; status?: string }; profile?: { nickname?: string } }>('/users/me')
      .then((data) => {
        const user = data.user || {}
        const profile = data.profile || {}
        return {
          id: Number(user.id || 0),
          username: user.username || '',
          displayName: profile.nickname || user.username || '',
          status: user.status || 'ACTIVE'
        } satisfies AdminProfile
      })
  },

  getHomeContent() {
    return client.get<any, HomeContentPayload>('/admin/home-content')
  },

  updateHomeContent(payload: HomeContentPayload) {
    return client.post<any, HomeContentPayload>('/admin/home-content', payload)
  },

  listArticles() {
    return client.get<any, CmsArticle[]>('/admin/articles')
  },

  getArticle(id: number) {
    return client.get<any, CmsArticle>(`/admin/articles/${id}`)
  },

  createArticle(payload: Partial<CmsArticle>) {
    return client.post<any, CmsArticle>('/admin/articles', payload)
  },

  updateArticle(id: number, payload: Partial<CmsArticle>) {
    return client.put<any, CmsArticle>(`/admin/articles/${id}`, payload)
  },

  deleteArticle(id: number) {
    return client.delete<any, void>(`/admin/articles/${id}`)
  },

  listSources() {
    return client.get<any, PatentDataSource[]>('/admin/patent-sources')
  },

  async saveSource(_payload: Partial<PatentDataSource>, _id?: number) {
    throw new Error('当前版本暂不支持在线编辑数据源')
  },

  async deleteSource(_id: number) {
    throw new Error('当前版本暂不支持删除数据源')
  },

  async testSource(id: number) {
    const tables = await client.get<any, TableInfo[]>(`/admin/patent-sources/${id}/tables`)
    return Array.isArray(tables)
  },

  listTables(id: number) {
    return client.get<any, TableInfo[]>(`/admin/patent-sources/${id}/tables`)
  },

  listColumns(sourceId: number, tableName: string) {
    return client.get<any, TableColumnInfo[]>(
      `/admin/patent-sources/${sourceId}/tables/${encodeURIComponent(tableName)}/columns`
    )
  },

  listDatasets() {
    return client.get<any, PatentDataset[]>('/admin/patent-datasets')
  },

  async saveDataset(_payload: Partial<PatentDataset>, _id?: number) {
    throw new Error('当前版本暂不支持在线编辑数据集')
  },

  async deleteDataset(_id: number) {
    throw new Error('当前版本暂不支持删除数据集')
  },

  getPatentEsStatus() {
    return client.get<any, PatentEsStatusResponse>('/patents/es/status')
  },

  async reindexPatentEs(payload: PatentEsReindexRequest = {}) {
    const datasetMap: Record<number, string> = {
      101: 'wind',
      102: 'solar',
      103: 'biomass',
      104: 'hydrogen',
      105: 'lilon'
    }

    const categories = Array.from(new Set((payload.datasetIds || []).map((id) => datasetMap[id]).filter(Boolean)))
    if (!categories.length) {
      await client.post('/patents/es/reindex')
      return
    }

    for (const category of categories) {
      await client.post('/patents/es/reindex', null, { params: { category } })
    }
  },

  executeSql(payload: { dataSourceId: number; sql: string }) {
    return client.post<any, SqlExecuteResponse>('/admin/sql/execute', payload)
  },

  getSqlHistory() {
    return client.get<any, AdminSqlExecution[]>('/admin/sql/history')
  }
}
