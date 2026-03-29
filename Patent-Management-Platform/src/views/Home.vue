<template>
  <div class="home-page">
    <HomeSkeleton v-if="loading" />
    <template v-else>
      <button class="ai-float-button" :class="{ active: showAIChat }" @click="toggleAIChat">
        <el-icon><ChatDotRound /></el-icon>
        <span>AI 咨询</span>
      </button>

      <div v-if="showAIChat" class="ai-chat-overlay" @click="closeAIChat">
        <div class="ai-chat-container" @click.stop :style="aiChatContainerStyle">
          <AIChat />
          <button class="close-button" @click="closeAIChat">
            <el-icon><Close /></el-icon>
          </button>
        </div>
      </div>

      <header class="home-header">
        <div class="container header-row">
          <button class="logo" @click="router.push('/')">
            <el-icon class="logo-icon"><Cpu /></el-icon>
            <span>{{ PLATFORM_NAME }}</span>
          </button>

          <nav class="nav-menu">
            <button v-for="item in navItems" :key="item.key" class="nav-link" @click="handleNavSelect(item.key)">
              {{ item.label }}
            </button>
          </nav>

          <div class="header-actions">
            <template v-if="!isLogin">
              <el-button @click="goToLogin">登录</el-button>
              <el-button type="primary" @click="goToRegister">注册</el-button>
            </template>
            <template v-else>
              <el-button @click="goToProfile">{{ userDisplayName }}</el-button>
              <el-button type="primary" plain @click="logout">退出登录</el-button>
            </template>
          </div>
        </div>
      </header>

      <main>
        <section class="hero">
          <div class="hero-grid">
            <div class="hero-copy">
              <span class="eyebrow">高校知识产权运营服务平台</span>
              <h1>{{ homeContent.heroTitle }}</h1>
              <p class="slogan">{{ homeContent.brandSlogan }}</p>
              <p class="desc">{{ homeContent.heroDescription }}</p>

              <div class="hero-actions">
                <el-button type="primary" size="large" @click="goToPatentSearch">立即检索专利</el-button>
                <el-button size="large" @click="goToRequirementPlaza">查看需求广场</el-button>
                <el-button size="large" @click="goToRequirementPublish">发布技术需求</el-button>
              </div>

              <div class="highlight-list">
                <span v-for="(item, index) in heroHighlights" :key="index">{{ item }}</span>
              </div>
            </div>

            <div class="hero-metrics">
              <article v-for="(item, index) in heroMetrics" :key="index" class="metric-card">
                <strong>{{ item.value }}</strong>
                <span>{{ item.label }}</span>
                <p>{{ item.detail }}</p>
              </article>
            </div>
          </div>
        </section>

        <section v-if="mobileOperationTips.length" class="tips">
          <div class="container tip-grid">
            <article v-for="(item, index) in mobileOperationTips" :key="index" class="tip-card">
              {{ item }}
            </article>
          </div>
        </section>

        <section class="content-section">
          <div class="container">
            <div class="section-head">
              <h2>{{ homeContent.coreFeaturesTitle }}</h2>
              <p>{{ homeContent.coreFeaturesIntro }}</p>
            </div>

            <div class="feature-grid">
              <FeatureCard
                v-for="(item, index) in renderedFeatures"
                :key="`${item.to}-${index}`"
                :icon="item.iconComponent"
                :title="item.title"
                :description="item.description"
                :detail="item.detail"
                :more-label="item.moreLabel"
                :to="item.to"
                @click="handleFeatureClick"
              />
            </div>
          </div>
        </section>

        <section class="content-section alt">
          <div class="container">
            <div class="section-head">
              <h2>平台优势</h2>
              <p>围绕专利检索、价值评估、需求匹配和成果转化，提供稳定可落地的业务链路。</p>
            </div>

            <div class="card-grid">
              <article v-for="(item, index) in renderedAdvantages" :key="index" class="info-card">
                <el-icon class="card-icon"><component :is="item.iconComponent" /></el-icon>
                <h3>{{ item.title }}</h3>
                <p>{{ item.description }}</p>
              </article>
            </div>
          </div>
        </section>

        <section class="content-section">
          <div class="container">
            <div class="section-head">
              <h2>{{ homeContent.articlesSectionTitle }}</h2>
              <p>{{ homeContent.articlesSectionSubtitle }}</p>
            </div>

            <div class="tip-grid kpi-grid">
              <article v-for="(kpi, index) in caseKpis" :key="index" class="tip-card">
                <strong>{{ kpi.value }}</strong>
                <span>{{ kpi.label }}</span>
              </article>
            </div>

            <div class="article-grid">
              <article v-for="item in articleCards" :key="item.key" class="article-card" @click="openArticle(item.slug)">
                <div class="article-cover" :style="{ backgroundImage: `url(${item.image})` }"></div>
                <div class="article-body">
                  <span class="article-status">{{ item.status }}</span>
                  <h3>{{ item.title }}</h3>
                  <p>{{ item.description }}</p>
                  <div class="article-meta">
                    <span><el-icon><OfficeBuilding /></el-icon>{{ item.company }}</span>
                    <span><el-icon><Calendar /></el-icon>{{ formatCaseTime(item.time) }}</span>
                  </div>
                </div>
              </article>
            </div>
          </div>
        </section>

        <section class="content-section">
          <div class="container">
            <div class="section-head">
              <h2>服务保障</h2>
              <p>平台整合数据、专家和业务流程，支持从咨询到落地的持续跟进。</p>
            </div>

            <div class="card-grid">
              <article v-for="item in renderedPromises" :key="item.title" class="info-card">
                <el-icon class="card-icon"><component :is="item.iconComponent" /></el-icon>
                <h3>{{ item.title }}</h3>
                <p>{{ item.text }}</p>
              </article>
            </div>
          </div>
        </section>

        <section class="cta-section">
          <div class="container">
            <div class="cta">
              <h3>开启您的知识产权运营工作台</h3>
              <p>从专利检索、需求发布到价值评估与成果转化，我们把核心入口集中在同一套系统里。</p>
              <div class="cta-actions">
                <el-button v-if="!isLogin" type="primary" size="large" @click="goToRegister">立即注册</el-button>
                <el-button v-else type="primary" size="large" @click="goToProfile">进入个人中心</el-button>
                <el-button size="large" @click="goToRequirementPlaza">浏览需求广场</el-button>
              </div>
            </div>
          </div>
        </section>
      </main>

      <footer class="footer">
        <div class="container footer-grid">
          <div>
            <div class="footer-brand">
              <el-icon><Cpu /></el-icon>
              <span>{{ PLATFORM_NAME }}</span>
            </div>
            <p>{{ homeContent.heroDescription }}</p>
          </div>

          <div>
            <h4>快速入口</h4>
            <div class="footer-links">
              <button type="button" class="footer-link" @click="handleNavSelect('patent')">专利检索</button>
              <button type="button" class="footer-link" @click="handleNavSelect('requirement')">需求广场</button>
              <button type="button" class="footer-link" @click="handleNavSelect('demand')">需求发布</button>
              <button type="button" class="footer-link" @click="handleNavSelect('evaluation')">价值评估</button>
              <button type="button" class="footer-link" @click="handleNavSelect('transformation')">成果转化</button>
            </div>
          </div>
        </div>
      </footer>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, markRaw, onMounted, onUnmounted, reactive, ref, type Component } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Calendar,
  ChatDotRound,
  Close,
  Cpu,
  DataAnalysis,
  DocumentChecked,
  EditPen,
  House,
  Lightning,
  Lock,
  Message,
  Money,
  OfficeBuilding,
  Service,
  Star,
  TrendCharts,
  User,
  UserFilled
} from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { cmsApi } from '@/api/cms'
import { PLATFORM_NAME } from '@/constants/brand'
import HomeSkeleton from '@/components/HomeSkeleton.vue'
import FeatureCard from '@/components/FeatureCard.vue'
import AIChat from '@/components/AIChat.vue'
import type {
  CmsArticle,
  HomeAdvantageItem,
  HomeContentPayload,
  HomeFeatureItem,
  HomeMetricItem,
  HomeServicePromiseItem
} from '@/types/cms'

type RenderFeature = HomeFeatureItem & { iconComponent: Component }
type RenderAdvantage = HomeAdvantageItem & { iconComponent: Component }
type RenderPromise = HomeServicePromiseItem & { iconComponent: Component }
type ArticleCard = {
  key: string
  slug?: string
  title: string
  status: string
  description: string
  company: string
  time?: string | null
  image: string
}

const router = useRouter()
const loading = ref(true)
const isLogin = ref(Boolean(localStorage.getItem('token')))
const isMobile = ref(window.innerWidth <= 900)
const showAIChat = ref(false)
const articles = ref<CmsArticle[]>([])
const userInfo = reactive({ username: '', nickname: '', userId: 0 })

const iconMap: Record<string, Component> = {
  DocumentChecked: markRaw(DocumentChecked),
  User: markRaw(User),
  UserFilled: markRaw(UserFilled),
  EditPen: markRaw(EditPen),
  DataAnalysis: markRaw(DataAnalysis),
  TrendCharts: markRaw(TrendCharts),
  Star: markRaw(Star),
  Lightning: markRaw(Lightning),
  Lock: markRaw(Lock),
  Service: markRaw(Service),
  Money: markRaw(Money),
  House: markRaw(House),
  Cpu: markRaw(Cpu),
  Message: markRaw(Message)
}

const createDefaultHomeContent = (): HomeContentPayload => ({
  heroTitle: PLATFORM_NAME,
  brandSlogan: '让专利检索、需求对接与成果转化形成一条高效协同链路',
  heroDescription: '面向高校、科研团队与合作企业，提供专利检索、需求发布、价值评估、智能匹配与成果转化的一体化运营服务。',
  coreFeaturesTitle: '核心功能',
  coreFeaturesIntro: '聚焦知识产权运营全流程，把检索、评估、撮合和落地入口集中到一个工作台。',
  heroMetrics: [
    { value: '120+', label: '服务高校', detail: '覆盖重点院校、科研团队与成果运营机构' },
    { value: '3200+', label: '入库专利成果', detail: '持续沉淀专利、需求与评估数据' },
    { value: '40%', label: '匹配效率提升', detail: '缩短检索、评估与转化推进周期' }
  ],
  features: [
    { icon: 'DocumentChecked', title: '专利检索', description: '通过数据库检索与 AI 智能搜索定位目标专利成果。', detail: '支持关键词、技术方向、应用场景和公开号入口。', moreLabel: '查看能力', to: '/patent' },
    { icon: 'Message', title: '需求广场', description: '集中浏览平台已公开的技术需求与合作机会。', detail: '按方向、主题和场景查看潜在合作项目。', moreLabel: '进入广场', to: '/requirement' },
    { icon: 'EditPen', title: '需求发布', description: '标准化录入技术需求，沉淀合作线索与转化机会。', detail: '适合高校、团队和企业发布待解决问题。', moreLabel: '立即发布', to: '/demand' },
    { icon: 'TrendCharts', title: '价值评估', description: '固定模型下完成专利价值评估，快速形成报告结论。', detail: '从技术、市场、法律和经济四个维度给出分析结果。', moreLabel: '查看能力', to: '/evaluation' }
  ],
  advantages: [
    { icon: 'Star', title: '资源沉淀', description: '整合高校专利、需求与专家资源，形成统一运营入口。' },
    { icon: 'Lightning', title: 'AI 协同', description: '基于 AI 的检索、评估与问答流程，提升成果转化效率。' },
    { icon: 'Lock', title: '稳定可靠', description: '提供可审计、可追踪的数据与咨询链路，保障业务使用。' }
  ],
  mobileOperationTips: ['今日推荐 26 条高匹配技术需求', '本周新增 320 项高校专利成果', 'AI 已完成 118 次快速咨询'],
  mobileServicePromises: [
    { icon: 'Lightning', title: '快速响应', text: '需求提交后可快速推送对应成果与团队。' },
    { icon: 'Money', title: '运营增值', text: '评估、转化、交易链路一站打通。' },
    { icon: 'Service', title: '持续跟进', text: '提供专家与项目顾问协同支持。' }
  ],
  heroHighlights: ['专利检索与运营协同', 'AI 辅助评估与咨询', '高校成果转化全流程支持'],
  caseKpis: [
    { label: '累计服务高校', value: '120+' },
    { label: '成果转化金额', value: '3.2 亿' },
    { label: '平均匹配效率提升', value: '40%' }
  ],
  articlesSectionTitle: '平台文章与案例',
  articlesSectionSubtitle: '查看最新成果转化案例、平台运营文章与政策解读。'
})

const homeContent = reactive<HomeContentPayload>(createDefaultHomeContent())
const navItems = [
  { key: 'data-screen', label: '数据大屏' },
  { key: 'home', label: '首页' },
  { key: 'patent', label: '专利检索' },
  { key: 'requirement', label: '需求广场' },
  { key: 'demand', label: '需求发布' },
  { key: 'evaluation', label: '价值评估' },
  { key: 'expert', label: '专家管理' },
  { key: 'transformation', label: '成果转化' }
]

const userDisplayName = computed(() => userInfo.nickname || userInfo.username || '用户')
const aiChatContainerStyle = computed(() => (
  isMobile.value
    ? { width: '100vw', height: '100dvh' }
    : { width: '420px', height: 'min(780px, calc(100dvh - 40px))' }
))

const resolveIcon = (iconKey: string | undefined, fallbackKey: string) => iconMap[iconKey || ''] || iconMap[fallbackKey] || iconMap.Cpu
const heroMetrics = computed(() => (homeContent.heroMetrics.length ? homeContent.heroMetrics : createDefaultHomeContent().heroMetrics).map((item: HomeMetricItem) => ({
  value: item.value || '-',
  label: item.label || '未命名指标',
  detail: item.detail || ''
})))
const heroHighlights = computed(() => (homeContent.heroHighlights.length ? homeContent.heroHighlights : createDefaultHomeContent().heroHighlights).filter(Boolean))
const mobileOperationTips = computed(() => (homeContent.mobileOperationTips.length ? homeContent.mobileOperationTips : createDefaultHomeContent().mobileOperationTips).filter(Boolean))
const caseKpis = computed(() => (homeContent.caseKpis.length ? homeContent.caseKpis : createDefaultHomeContent().caseKpis).map(item => ({
  label: item.label || '指标',
  value: item.value || '-'
})))

const renderedFeatures = computed<RenderFeature[]>(() => {
  const fallback = createDefaultHomeContent().features
  const source = homeContent.features.length ? homeContent.features : fallback
  return source.map((item, index) => ({
    ...item,
    title: item.title || fallback[index]?.title || `功能 ${index + 1}`,
    description: item.description || fallback[index]?.description || '',
    detail: item.detail || fallback[index]?.detail || '',
    moreLabel: item.moreLabel || fallback[index]?.moreLabel || '查看详情',
    to: item.to || fallback[index]?.to || '',
    iconComponent: resolveIcon(item.icon, fallback[index]?.icon || 'Cpu')
  }))
})

const renderedAdvantages = computed<RenderAdvantage[]>(() => {
  const fallback = createDefaultHomeContent().advantages
  const source = homeContent.advantages.length ? homeContent.advantages : fallback
  return source.map((item, index) => ({
    ...item,
    title: item.title || fallback[index]?.title || `优势 ${index + 1}`,
    description: item.description || fallback[index]?.description || '',
    iconComponent: resolveIcon(item.icon, fallback[index]?.icon || 'Star')
  }))
})

const renderedPromises = computed<RenderPromise[]>(() => {
  const fallback = createDefaultHomeContent().mobileServicePromises
  const source = homeContent.mobileServicePromises.length ? homeContent.mobileServicePromises : fallback
  return source.map((item, index) => ({
    ...item,
    title: item.title || fallback[index]?.title || `服务 ${index + 1}`,
    text: item.text || fallback[index]?.text || '',
    iconComponent: resolveIcon(item.icon, fallback[index]?.icon || 'Service')
  }))
})

const articleCards = computed<ArticleCard[]>(() => {
  const visibleArticles = articles.value.filter((item) => {
    const slug = item.slug || ''
    const title = item.title || ''
    return !slug.startsWith('codex-') && !title.includes('????')
  })

  if (visibleArticles.length) {
    return visibleArticles.map((item, index) => ({
      key: `${item.id}`,
      slug: item.slug,
      title: item.title,
      status: item.status === 'PUBLISHED' ? '已发布' : '草稿',
      description: item.summary || '点击查看文章详情。',
      company: '平台文章',
      time: item.publishedAt || item.updatedAt || item.createdAt,
      image: item.coverUrl || `https://picsum.photos/seed/home-article-${index + 1}/640/360`
    }))
  }

  return [
    {
      key: 'fallback-case',
      title: '新型材料专利转化案例',
      status: '案例精选',
      description: '围绕高校新材料成果完成评估、撮合与企业转化落地。',
      company: '平台案例',
      time: new Date().toISOString(),
      image: 'https://picsum.photos/seed/home-fallback/640/360'
    }
  ]
})

const updateViewport = () => {
  isMobile.value = window.innerWidth <= 900
}

const toggleAIChat = () => {
  showAIChat.value = !showAIChat.value
}

const closeAIChat = () => {
  showAIChat.value = false
}

const requireLoginAndGo = (target: string) => {
  if (isLogin.value) {
    router.push(target)
    return
  }
  ElMessage.warning('请先登录后再使用该功能')
  router.push(`/login?redirect=${encodeURIComponent(target)}`)
}

const handleNavSelect = (key: string) => {
  if (key === 'home') router.push('/')
  else if (key === 'data-screen') router.push('/data-screen')
  else if (key === 'patent') router.push('/patent')
  else if (key === 'requirement') router.push('/requirement')
  else if (key === 'demand') requireLoginAndGo('/demand')
  else if (key === 'evaluation') requireLoginAndGo('/evaluation')
  else if (key === 'expert') requireLoginAndGo('/expert')
  else if (key === 'transformation') requireLoginAndGo('/transformation')
}

const handleFeatureClick = (to: string) => {
  if (!to) return
  if (to === '/patent' || to === '/requirement') {
    router.push(to)
    return
  }
  requireLoginAndGo(to)
}

const goToPatentSearch = () => router.push('/patent')
const goToRequirementPlaza = () => router.push('/requirement')
const goToRequirementPublish = () => requireLoginAndGo('/demand')
const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToProfile = () => router.push('/profile')

const openArticle = (slug?: string) => {
  if (!slug) {
    ElMessage.info('当前内容暂无详情页')
    return
  }
  router.push(`/articles/${slug}`)
}

const formatCaseTime = (value?: string | null) => (value ? new Date(value).toLocaleDateString('zh-CN') : '最近更新')

const logout = () => {
  localStorage.removeItem('token')
  isLogin.value = false
  Object.assign(userInfo, { username: '', nickname: '', userId: 0 })
  router.push('/')
}

const loadHomeContent = async () => {
  try {
    Object.assign(homeContent, createDefaultHomeContent(), await cmsApi.getHomeContent())
  } catch (error) {
    console.error('加载首页 CMS 失败', error)
  }
}

const loadArticles = async () => {
  try {
    articles.value = await cmsApi.getArticles()
  } catch (error) {
    console.error('加载文章失败', error)
  }
}

const loadCurrentUser = async () => {
  if (!localStorage.getItem('token')) return
  try {
    const current = await authApi.getCurrentUser()
    Object.assign(userInfo, current?.user || current || {})
  } catch (error: any) {
    if (error?.response?.data?.code === 401 || error?.response?.status === 401) {
      localStorage.removeItem('token')
      isLogin.value = false
    }
  }
}

onMounted(async () => {
  window.addEventListener('resize', updateViewport)
  try {
    await Promise.all([loadHomeContent(), loadArticles(), loadCurrentUser()])
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', updateViewport)
})
</script>

<style scoped>
.home-page { min-height: 100vh; background: linear-gradient(180deg, #f6fbff 0%, #eef5fb 100%); color: #10263f; }
.container { width: min(calc(100% - 32px), 1180px); margin: 0 auto; }
.home-header { position: sticky; top: 0; z-index: 20; background: rgba(246, 251, 255, 0.94); backdrop-filter: blur(16px); border-bottom: 1px solid rgba(16,38,63,.08); }
.header-row { display: grid; grid-template-columns: auto 1fr auto; align-items: center; gap: 16px; min-height: 72px; }
.logo { display: inline-flex; align-items: center; gap: 10px; border: none; background: none; font-size: 18px; font-weight: 700; color: inherit; cursor: pointer; }
.logo-icon { color: #409eff; font-size: 26px; }
.nav-menu { display: flex; justify-content: center; gap: 8px; flex-wrap: wrap; }
.nav-link { border: none; background: none; padding: 10px 14px; border-radius: 999px; color: #4e6686; font-weight: 600; cursor: pointer; }
.nav-link:hover { background: rgba(64,158,255,.1); color: #2376db; }
.header-actions { display: flex; gap: 10px; }
.hero-grid, .tip-grid, .feature-grid, .card-grid, .article-grid, .footer-grid { display: grid; gap: 18px; }
.hero-grid { grid-template-columns: minmax(0,1.2fr) minmax(320px,.8fr); align-items: stretch; min-height: 720px; padding: 74px clamp(32px, 7vw, 136px); border-radius: 0 0 36px 36px; background: linear-gradient(135deg, #173b63 0%, #1d4f79 52%, #0f8f9d 100%); }
.hero-copy { position: relative; z-index: 1; }
.eyebrow { display: inline-flex; padding: 8px 14px; border-radius: 999px; background: rgba(255,255,255,.12); color: rgba(255,255,255,.9); font-size: 12px; font-weight: 700; }
.hero-copy h1 { margin: 18px 0 10px; font-size: clamp(42px,5vw,64px); line-height: 1.04; color: #fff; }
.slogan { margin: 0 0 14px; color: #d7f1ff; font-size: 22px; font-weight: 700; }
.desc, .section-head p, .info-card p, .article-body p, .footer p, .cta p { margin: 0; color: #5b708c; line-height: 1.8; }
.hero-copy .desc { max-width: 680px; color: rgba(232, 244, 255, .82); font-size: 16px; }
.hero-actions, .highlight-list, .cta-actions { display: flex; flex-wrap: wrap; gap: 10px; }
.hero-actions { margin-top: 22px; }
.highlight-list { margin-top: 18px; }
.highlight-list span { padding: 8px 12px; border-radius: 999px; background: rgba(255,255,255,.12); color: rgba(255,255,255,.92); font-weight: 600; }
.hero-metrics { display: grid; gap: 14px; padding: 18px; border-radius: 28px; background: rgba(255,255,255,.08); border: 1px solid rgba(255,255,255,.14); backdrop-filter: blur(16px); }
.metric-card { padding: 22px; border-radius: 22px; background: rgba(255,255,255,.08); border: 1px solid rgba(255,255,255,.12); color: #fff; }
.metric-card strong { display: block; font-size: 34px; }
.metric-card span { display: block; margin-top: 4px; font-size: 16px; font-weight: 700; }
.metric-card p { margin: 10px 0 0; color: rgba(255,255,255,.8); line-height: 1.6; }
.tips, .content-section, .cta-section { padding-top: 28px; }
.tip-grid { grid-template-columns: repeat(3,minmax(0,1fr)); }
.tip-card { padding: 18px 20px; border-radius: 20px; font-weight: 600; background: rgba(255,255,255,.84); border: 1px solid rgba(16,38,63,.08); box-shadow: 0 18px 40px rgba(16,38,63,.08); }
.section-head { max-width: 760px; margin: 0 auto 22px; text-align: center; }
.section-head h2 { margin: 0 0 10px; font-size: clamp(28px,4vw,40px); }
.feature-grid { grid-template-columns: repeat(4,minmax(0,1fr)); }
.card-grid { grid-template-columns: repeat(3,minmax(0,1fr)); }
.info-card { padding: 26px 24px; border-radius: 24px; background: linear-gradient(180deg, rgba(255,255,255,.96), rgba(242,248,255,.92)); border: 1px solid rgba(48, 112, 196, 0.16); box-shadow: 0 20px 44px rgba(19, 43, 74, 0.08); }
.card-icon { display: inline-flex; align-items: center; justify-content: center; width: 56px; height: 56px; border-radius: 18px; margin-bottom: 18px; font-size: 28px; color: #2d7ceb; background: linear-gradient(135deg, rgba(47,128,237,.12), rgba(86,204,242,.18)); }
.info-card h3 { margin: 0 0 10px; color: #12355c; font-size: 24px; }
.kpi-grid .tip-card { display: flex; flex-direction: column; align-items: center; gap: 6px; }
.kpi-grid strong { font-size: 30px; }
.article-grid { grid-template-columns: repeat(3,minmax(0,1fr)); }
.article-card { border-radius: 24px; overflow: hidden; cursor: pointer; background: linear-gradient(180deg, rgba(10,28,53,.96), rgba(14,41,76,.92)); box-shadow: 0 22px 46px rgba(3,11,28,.26); }
.article-cover { height: 200px; background-size: cover; background-position: center; background-color: #173b63; }
.article-body { padding: 20px; background: linear-gradient(180deg, rgba(14,34,63,.82), rgba(10,27,50,.92)); }
.article-status { display: inline-flex; padding: 6px 10px; border-radius: 999px; background: rgba(74,165,255,.16); color: #8fd4ff; font-weight: 700; font-size: 12px; }
.article-body h3 { margin: 12px 0 8px; color: #f4fbff; }
.article-body p { color: rgba(217, 234, 255, 0.78); }
.article-meta { margin-top: 14px; display: flex; flex-direction: column; gap: 8px; color: rgba(217, 234, 255, 0.72); }
.article-meta span { display: inline-flex; align-items: center; gap: 8px; }
.cta { padding: 42px 34px; text-align: center; background: linear-gradient(135deg, #16395f 0%, #1d5d92 52%, #16a0b4 100%); color: white; border-radius: 30px; box-shadow: 0 28px 60px rgba(8,26,53,.18); }
.cta h3 { margin: 0 0 14px; font-size: clamp(32px, 4vw, 44px); }
.cta p { color: rgba(240,247,255,.88); max-width: 760px; margin: 0 auto; font-size: 18px; }
.cta-actions { justify-content: center; margin-top: 22px; }
.footer { margin-top: 28px; padding: 36px 0 44px; background: #10263f; color: #fff; }
.footer-grid { grid-template-columns: repeat(2,minmax(0,1fr)); }
.footer-brand { display: inline-flex; align-items: center; gap: 10px; font-size: 18px; font-weight: 700; }
.footer-links { display: flex; flex-direction: column; gap: 10px; margin-top: 12px; }
.footer-link { border: none; background: none; padding: 0; color: rgba(255,255,255,.78); text-align: left; cursor: pointer; }
.footer-link:hover { color: #fff; }
.ai-float-button { position: fixed; right: 20px; bottom: 20px; z-index: 1000; background: linear-gradient(135deg, #409eff 0%, #67c23a 100%); color: white; padding: 12px 16px; border-radius: 50px; box-shadow: 0 4px 20px rgba(64,158,255,.4); cursor: pointer; display: flex; align-items: center; gap: 8px; border: none; }
.ai-float-button.active { background: linear-gradient(135deg, #67c23a 0%, #409eff 100%); }
.ai-chat-overlay { position: fixed; inset: 0; background: rgba(0,0,0,.5); z-index: 2000; display: flex; justify-content: flex-end; }
.ai-chat-container { background: white; position: absolute; top: 20px; right: 20px; border-radius: 24px; overflow: hidden; box-shadow: -2px 0 20px rgba(0,0,0,.1); }
.close-button { position: absolute; top: 16px; right: 16px; width: 32px; height: 32px; border-radius: 50%; border: none; background: #f5f7fa; display: flex; align-items: center; justify-content: center; cursor: pointer; z-index: 20; }
@media (max-width: 900px) { .header-row, .hero-grid, .tip-grid, .feature-grid, .card-grid, .article-grid, .footer-grid { grid-template-columns: 1fr; } .nav-menu, .header-actions { width: 100%; justify-content: flex-start; } .hero-grid { min-height: auto; padding: 40px 24px; border-radius: 0 0 28px 28px; } }
@media (max-width: 768px) { .container { width: min(calc(100% - 20px), 1180px); } .header-row { grid-template-columns: 1fr; align-items: stretch; min-height: auto; padding: 10px 0 12px; } .logo { justify-content: center; } .nav-menu { flex-wrap: nowrap; overflow-x: auto; padding-bottom: 4px; } .header-actions { display: grid; grid-template-columns: 1fr 1fr; } .header-actions :deep(.el-button) { width: 100%; margin: 0; } .hero-grid { padding: 28px 16px 24px; } .hero-copy h1 { font-size: clamp(34px, 13vw, 44px); } .slogan { font-size: 18px; } .hero-actions, .cta-actions { display: grid; grid-template-columns: 1fr; } .hero-actions :deep(.el-button), .cta-actions :deep(.el-button) { width: 100%; margin: 0; } .cta { padding: 24px; } .cta h3 { font-size: 24px; } .cta p { font-size: 15px; } .ai-float-button { right: 14px; bottom: 14px; } .ai-chat-overlay { align-items: flex-end; } .ai-chat-container { inset: auto 0 0 0; width: 100% !important; height: min(100dvh - 8px, 100%); border-radius: 20px 20px 0 0; } }
</style>
