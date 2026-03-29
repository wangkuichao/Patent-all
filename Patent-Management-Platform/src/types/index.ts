// 全局通用类型
import type { ApiResponse } from './auth'
export type { ApiResponse } from './auth'
import type { AxiosRequestConfig } from 'axios'

// 首页模块类型
export interface FeatureItem {
  icon: any
  title: string
  description: string
  detail?: string
  moreLabel?: string
  to: string
}

export interface AdvantageItem {
  icon: any
  title: string
  description: string
}

export interface CaseItem {
  title: string
  status: string
  description: string
  company: string
  time: string
  amount?: string
  image?: string
}

// 扩展Axios请求配置，支持取消请求
export interface RequestConfig extends AxiosRequestConfig {
  AbortController ?: AbortController
  noCache?: boolean // 是否禁用缓存
  retryCount?: number // 重试次数
  noRetry?: boolean // 是否禁用重试
}

// 取消请求token类型
export type AxiosCancelToken = {
  Controller: AbortController
  url: string
}

// 通用响应类型复用
export type BaseApiResponse<T = any> = ApiResponse<T>

// AI聊天相关类型
export interface AiChatRequest {
  question: string                    // 问题内容
  model?: string                     // 模型（默认 qwen-plus）
  temperature?: number               // 随机性
  maxTokens?: number                 // 最大输出
}

export interface PersistedAiChatRequest extends AiChatRequest {
  sessionId?: number
  historyLimit?: number
}

export interface AiChatResponse {
  code: number                       // 响应码
  message: string                    // 响应消息
  data: {
    answer: string                   // AI回答
    model: string                    // 使用的模型
    requestId: string                // 请求ID
  }
}

// API拦截器处理后的AI聊天响应类型（返回的是data部分）
export interface AiChatResponseData {
  answer: string                   // AI回答
  model: string                    // 使用的模型
  requestId: string                // 请求ID
}

// 聊天会话类型（对应后端ChatSession实体）
export interface ChatSession {
  id: number                         // 会话ID
  title: string                      // 会话标题
  createdAt: string                  // 创建时间（ISO格式）
  updatedAt: string                  // 更新时间（ISO格式）
}

// 聊天消息类型（对应后端ChatMessage实体）
export interface ChatMessage {
  id: number                         // 消息ID
  sessionId: number                  // 会话ID
  userId: number                     // 用户ID
  role: 'user' | 'assistant' | 'system' // 消息角色
  content: string                     // 消息内容
  createdAt: string                  // 创建时间（ISO格式）
}

// 后端返回的聊天消息响应类型（对应后端ChatMessageResponse）
export interface ChatMessageResponse {
  id: number                         // 消息ID
  role: 'user' | 'assistant' | 'system' // 角色
  content: string                     // 消息内容
  createdAt: string                  // 创建时间（ISO格式）
}

// 前端使用的简化消息类型（用于界面显示）
export interface UIMessage {
  id: string                         // 前端生成的临时ID
  role: 'user' | 'assistant' | 'system' // 消息角色
  content: string                    // 消息内容
  timestamp: number                  // 时间戳
  backendId?: number                 // 后端消息ID（保存后更新）
}

// 前端使用的简化会话类型（用于界面显示）
export interface UISession {
  id: string                         // 前端生成的临时ID
  title: string                      // 会话标题
  messages: UIMessage[]              // 消息列表
  createdAt: number                 // 创建时间戳
  updatedAt: number                  // 更新时间戳
  backendId?: number                 // 后端会话ID（保存后更新）
}

// 创建会话请求类型（对应后端ChatCreateSessionRequest）
export interface ChatCreateSessionRequest {
  title?: string                     // 会话标题（可选）
}

// 创建会话响应类型（对应后端ChatSessionResponse）
export interface ChatSessionResponse {
  id: number                         // 会话ID
  title: string                      // 会话标题
  createdAt: string                  // 创建时间（ISO格式）
  updatedAt: string                  // 更新时间（ISO格式）
}

// 专利基础信息类型
export interface ChatAskResponse {
  sessionId: number
  answer: string
  model?: string
  requestId?: string
}

export interface PatentBase {
  datasetId?: number
  datasetCode?: string
  datasetName?: string
  tableName?: string
  recordId?: string
  category?: string
  publicNum: string           // 公开号（主键）
  legalStatus?: string        // 法律状态
  latestLegalStatus?: string  // 最新法律状态
  status?: string             // 状态
  title: string               // 标题
  type?: string               // 类型
  abstractText: string        // 摘要
  appliNum?: string           // 申请号
  appliDate?: string          // 申请日期
  publicDate?: string         // 公开日期
  applicant: string           // 申请人
  applicantAddress?: string   // 申请人地址
  patentee?: string           // 专利权人
  patenteeAddress?: string    // 专利权人地址
  inventor: string            // 发明人
  agent?: string              // 代理人
  ipc: string                 // 国际专利分类
  cpc?: string                // 共同专利分类
  nec?: string                // 国家/地区代码
  patentDetails?: string      // 专利详情
}

// 专利类别枚举
export interface PatentEsHit extends PatentBase {
  score?: number
  highlightTitle?: string
  highlightAbstractText?: string
  highlightPatentDetails?: string
}

export interface PatentEsDetailResponse extends PatentBase {
  rawRecord?: Record<string, unknown>
}

export interface PatentEsSummaryCategoryBucket {
  category: string
  label: string
  count: number
}

export interface PatentEsSummaryDatasetBucket {
  datasetId: number
  datasetCode: string
  datasetName: string
  tableName: string
  category?: string
  count: number
}

export interface PatentEsSummaryResponse {
  total: number
  categories: PatentEsSummaryCategoryBucket[]
  datasets: PatentEsSummaryDatasetBucket[]
}

export interface DashboardMetricSummary {
  patentTotal: number
  transformationBenefitTotal: number
  expertTotal: number
  enterpriseTotal: number
}

export interface DashboardPatentCategoryItem {
  category: string
  label: string
  count: number
}

export interface DashboardTrendItem {
  month: string
  patentCount: number
  transformationCount: number
}

export interface DashboardDatasetRankingItem {
  datasetId: number
  datasetCode: string
  datasetName: string
  count: number
}

export interface DashboardExpertFieldItem {
  name: string
  count: number
}

export interface DashboardTransformationItem {
  id: number
  title: string
  benefitAmount?: number | null
  transformationDate?: string | null
}

export interface DashboardScreenResponse {
  generatedAt: string
  metrics: DashboardMetricSummary
  patentCategories: DashboardPatentCategoryItem[]
  patentTrend: DashboardTrendItem[]
  datasetRanking: DashboardDatasetRankingItem[]
  expertFields: DashboardExpertFieldItem[]
  latestTransformations: DashboardTransformationItem[]
}

export type PatentCategory = string
export type RequirementStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
export type ValuationDimensionKey = 'technologicalInnovation' | 'marketPotential' | 'legalStatus' | 'economicValue'

// 专利查询参数
export interface PatentQueryParams {
  category?: string  // 后端接口中category是可选参数
  query?: string
  page?: number
  size?: number
}

// 专利创建/更新参数
export interface PatentCreateUpdateParams extends PatentBase {
  category: PatentCategory
}

export interface PatentDataset {
  id: number
  code: string
  name: string
  category?: string
  tableName?: string
  enabled?: boolean
}

export interface PatentCategoryOption {
  value: string
  label: string
  datasetIds: number[]
}

export interface PatentDatasetSearchResponse {
  content: Array<Record<string, unknown>>
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
  empty: boolean
}

// 专家信息类型
export interface Expert {
  id: number          // 专家ID
  name: string        // 姓名
  field: string       // 领域
  expertise: string   // 专长
  achievements?: string // 成果
  contactInfo?: string  // 联系方式
}

// 专家查询参数
export interface ExpertQueryParams {
  query?: string
}

// 需求信息类型
export interface Requirement {
  id: number
  title: string
  description?: string
  keywords?: string
  techDirection?: string   // 技术方向
  cooperationMode?: string   // 合作模式
  contactInfo?: string     // 联系方式
  status: RequirementStatus
  createdDate: string
  createdBy?: string        // 创建者
  updatedDate?: string      // 更新时间
}

// 创建需求参数
export interface CreateRequirementParams {
  title: string
  description?: string
  keywords?: string
  techDirection?: string   // 技术方向
  cooperationMode?: string   // 合作模式
  contactInfo?: string     // 联系方式
}

// 个人专利信息类型
export interface UserPatent {
  id: number
  category: string
  title: string
  publicNum?: string
  abstractText?: string
  ipc?: string
  cpc?: string
  applicant?: string
  inventor?: string
  visibility: 'PUBLIC' | 'PRIVATE'
  ownerUserId: number
  createdAt: string
}

// 创建个人专利参数
export interface CreateUserPatentParams {
  category: string
  title: string
  publicNum?: string
  abstractText?: string
  ipc?: string
  cpc?: string
  applicant?: string
  inventor?: string
  visibility?: 'PUBLIC' | 'PRIVATE'
}

// 更新个人专利参数
export interface UpdateUserPatentParams {
  category?: string
  title?: string
  publicNum?: string
  abstractText?: string
  ipc?: string
  cpc?: string
  applicant?: string
  inventor?: string
  visibility?: 'PUBLIC' | 'PRIVATE'
}

// 个人专利查询参数
export interface UserPatentQueryParams {
  owner?: string  // 'me' 查看我的专利，不传查看所有公开专利
  category?: string
  query?: string
  visibility?: 'PUBLIC' | 'PRIVATE'
  page?: number
  size?: number
}

// 匹配专利结果类型
export interface MatchedPatent {
  datasetId?: number
  recordId?: string
  category: PatentCategory
  publicNum: string
  title: string
  applicant: string
  inventor: string
  userPatentId?: number
}

// AI智能匹配专利响应类型
export interface AIMatchedPatentResponse {
  requestId: string
  aiAnalysis: string
  extractedPublicNums: string[]
  notFoundPublicNums: string[]
  patents: Array<{
    datasetId?: number
    recordId?: string
    category: PatentCategory
    publicNum: string
    title: string
    abstractText?: string
  }>
}

export interface AiPatentSearchPatent extends PatentBase {
  category: PatentCategory
}

export interface AiPatentSearchResponse {
  requestId: string
  aiAnalysis: string
  extractedPublicNums: string[]
  notFoundPublicNums: string[]
  patents: AiPatentSearchPatent[]
}

// 匹配专家结果类型
export interface MatchedExpert {
  id: number
  name: string
  field: string
}

// 专利匹配持久化参数
export interface PersistPatentMatchParams {
  items: Array<{
    patentCategory: PatentCategory
    patentPublicNum: string
    datasetId?: number
    recordId?: string
    matchScore?: number
    matchReason?: string
  }>
}

// 分页对象类型
export interface Pageable<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
  empty: boolean
  pageable?: {
    pageNumber: number
    pageSize: number
    offset: number
    paged: boolean
    unpaged: boolean
  }
}

// 专家匹配持久化参数
export interface PersistExpertMatchParams {
  items: Array<{
    expertId: number
    matchScore?: number
    matchReason?: string
  }>
}

// 转化成果信息类型
export interface TransformationResult {
  id: number
  patentSource?: 'USER' | 'EXTERNAL'
  datasetId?: number
  recordId?: string
  patentCategory: PatentCategory
  patentPublicNum: string
  userPatentId?: number
  expertUserId?: number
  requirementId?: number
  partnerOrgId?: number
  description?: string
  transformationDate?: string
  status: string
  benefitAmount?: number
}

// 创建转化成果参数
export interface CreateTransformationParams {
  patentSource?: 'USER' | 'EXTERNAL'
  datasetId?: number
  recordId?: string
  patentCategory?: PatentCategory
  patentPublicNum?: string
  userPatentId?: number
  expertUserId?: number
  requirementId?: number
  partnerOrgId?: number
  description?: string
  transformationDate?: string
  status?: string
  benefitAmount?: number
}

// 专利价值评估报告类型
export interface ValuationReport {
  id: number
  patentSource?: 'USER' | 'EXTERNAL'
  datasetId?: number
  recordId?: string
  userPatentId?: number
  patentCategory: PatentCategory
  patentPublicNum: string
  reportTitle: string
  // 旧字段兼容
  valuationAmount?: number
  // 新字段
  predictedValue: number
  currency: string
  valuationDate: string
  modelVersion: string
  // 综合评分
  comprehensiveScore: number
  // 维度得分详情（新结构）
  dimensionScores: {
    technologicalInnovation: {
      score: number
      fullScore: number
      analysis: string
      keyPoints: string[]
    }
    marketPotential: {
      score: number
      fullScore: number
      analysis: string
      keyPoints: string[]
    }
    legalStatus: {
      score: number
      fullScore: number
      analysis: string
      keyPoints: string[]
    }
    economicValue: {
      score: number
      fullScore: number
      analysis: string
      keyPoints: string[]
    }
  }
  // 兼容旧字段（可选）
  scoreDetails?: {
    technologicalInnovation: number
    marketPotential: number
    legalStatus: number
    economicValue: number
  }
  // 结论
  conclusion: {
    summary: string
    strengths: string[]
    risks: string[]
    recommendations: string[]
    suggestion: string
  }
  // 专利信息快照
  patentInfo: {
    publicNum: string
    title: string
    applicant: string
    inventor: string
    abstract: string
    ipcClass: string
  }
  // 权重配置快照
  weights: {
    technologicalInnovation: number
    marketPotential: number
    legalStatus: number
    economicValue: number
  }
  evaluationMethod?: string
  evaluator?: string
  status?: string
  reportContent?: string
  createdAt?: string
  updatedAt?: string
  reportTime?: string
}

// 生成评估报告参数
export interface GenerateValuationParams {
  patentSource?: 'USER' | 'EXTERNAL'
  datasetId?: number
  recordId?: string
  userPatentId?: number
  patentCategory?: PatentCategory
  patentPublicNum?: string
  modelVersion?: string
  weights?: {
    technologicalInnovation: number
    marketPotential: number
    legalStatus: number
    economicValue: number
  }
  additionalInfo?: {
    title?: string
    abstract?: string
    applicant?: string
    inventor?: string
    ipcClass?: string
  }
}

// 查询评估报告列表参数
export interface QueryValuationParams {
  patentSource?: 'USER' | 'EXTERNAL'
  patentCategory?: PatentCategory
  patentPublicNum?: string
  userPatentId?: number
  datasetId?: number
  recordId?: string
}

// 更新评估模型参数
export interface UpdateValuationParam {
  key: string
  value: string | number | boolean
  description?: string
}

export interface UserAccount {
  id: number
  username: string
  phone?: string
  email?: string
}

export interface UserProfile {
  userId: number
  nickname?: string
  avatarUrl?: string | null
  realName?: string | null
  idNumber?: string | null
}

export interface AvatarUploadResponse {
  url: string
}

// 专家资料类型
export interface ExpertProfile {
  id: number
  userId: number
  name: string
  field: string
  expertise: string
  achievements?: string
  contactInfo?: string
  status: string
  createdAt: string
  updatedAt: string
}

// 机构信息类型
export interface Organization {
  id: number
  name: string
  type: string
  description?: string
  address?: string
  contactInfo?: string
  status: string
  createdAt: string
  updatedAt: string
}

// 完整用户信息类型
export interface FullUserInfo {
  user: UserAccount
  profile: UserProfile | null
  expertProfile?: ExpertProfile | null
  primaryOrganization?: Organization | null
}

// 更新用户资料参数
export interface UpdateUserProfileParams {
  nickname?: string
  avatarUrl?: string | null
  realName?: string | null
  idNumber?: string | null
  phone?: string | null
  email?: string | null
}
