<template>
  <el-config-provider :locale="locale">
    <ThemeSwitcher />
    <router-view v-slot="{ Component, route }">
      <transition :name="getTransitionName(route)" mode="out-in" appear>
        <keep-alive :include="cachedViews">
          <component :is="Component" :key="route.path" v-if="route.meta.keepAlive !== false" />
        </keep-alive>
      </transition>
    </router-view>
    <div class="global-loading" v-if="isLoading">
      <div class="loading-spinner"></div>
    </div>

    <section v-if="showMobileQuickEntry" ref="mobileQuickEntryRef" class="mobile-quick-entry">
      <div class="mobile-entry-grid">
        <div class="mobile-entry-card" :class="{ active: activeNav === 'patent' }" @click="handleNavSelect('patent')">
          <el-icon><Document /></el-icon>
          <span>专利检索</span>
        </div>
        <div class="mobile-entry-card" :class="{ active: activeNav === 'demand' }" @click="handleNavSelect('demand')">
          <el-icon><Message /></el-icon>
          <span>发布需求</span>
        </div>
        <div class="mobile-entry-card" :class="{ active: activeNav === 'evaluation' }" @click="handleNavSelect('evaluation')">
          <el-icon><DataAnalysis /></el-icon>
          <span>价值评估</span>
        </div>
        <div class="mobile-entry-card" :class="{ active: activeNav === 'expert' }" @click="handleNavSelect('expert')">
          <el-icon><UserFilled /></el-icon>
          <span>专家对接</span>
        </div>
      </div>
    </section>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import type { RouteLocationNormalized } from 'vue-router'
import { useRoute, useRouter } from 'vue-router'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { ElMessage } from 'element-plus'
import ThemeSwitcher from './components/ThemeSwitcher.vue'
import { DataAnalysis, Document, Message, UserFilled } from '@element-plus/icons-vue'

const locale = zhCn
const router = useRouter()
const route = useRoute()
const showMobileQuickEntry = computed(() => !route.path.startsWith('/admin') && !route.path.startsWith('/articles/'))

const activeNav = ref('home')
const mobileQuickEntryRef = ref<HTMLElement | null>(null)
let mobileQuickEntryResizeObserver: ResizeObserver | null = null

function updateShellClasses(path: string): void {
  const body = document.body
  body.classList.toggle('front-theme-shell', !path.startsWith('/admin'))
  body.classList.toggle('admin-theme-shell', path.startsWith('/admin'))
  body.classList.toggle('screen-theme-shell', path === '/data-screen')
}

watch(() => route.path, (path) => {
  updateShellClasses(path)
  if (path.includes('/patent')) activeNav.value = 'patent'
  else if (path.includes('/demand')) activeNav.value = 'demand'
  else if (path.includes('/evaluation')) activeNav.value = 'evaluation'
  else if (path.includes('/expert')) activeNav.value = 'expert'
  else activeNav.value = 'home'

  void nextTick(() => {
    updateMobileQuickEntryMetrics()
  })
}, { immediate: true })

watch(showMobileQuickEntry, () => {
  void nextTick(() => {
    updateMobileQuickEntryOffset()
  })
}, { immediate: true })

const handleNavSelect = (index: string) => {
  const isLogin = !!localStorage.getItem('token')

  if (index === 'patent') {
    router.push('/patent')
    return
  }

  switch (index) {
    case 'patent':
      if (isLogin) router.push('/patent')
      else {
        ElMessage.warning('请先登录后使用该功能')
        router.push('/login?redirect=/patent')
      }
      break
    case 'demand':
      if (isLogin) router.push('/demand')
      else {
        ElMessage.warning('请先登录后使用该功能')
        router.push('/login?redirect=/demand')
      }
      break
    case 'evaluation':
      if (isLogin) router.push('/evaluation')
      else {
        ElMessage.warning('请先登录后使用该功能')
        router.push('/login?redirect=/evaluation')
      }
      break
    case 'expert':
      if (isLogin) router.push('/expert')
      else {
        ElMessage.warning('请先登录后使用该功能')
        router.push('/login?redirect=/expert')
      }
      break
  }
}

interface AppRouteMeta {
  title?: string
  requiresAuth?: boolean
  transition?: string
  keepAlive?: boolean
}

declare module 'vue-router' {
  interface RouteMeta extends AppRouteMeta {}
}

const cachedViews = ref<string[]>([])
const isLoading = ref(false)

const getTransitionName = (currentRoute: RouteLocationNormalized): string => {
  if (!currentRoute?.meta) return 'fade'
  if (typeof currentRoute.meta.transition !== 'string') return 'fade'
  return currentRoute.meta.transition || 'fade'
}

const handleRouteChange = (): void => {
  isLoading.value = true
  setTimeout(() => {
    isLoading.value = false
  }, 300)
}

const updateMobileQuickEntryOffset = (): void => {
  const viewport = window.visualViewport
  const root = document.documentElement

  if (!viewport) {
    root.style.setProperty('--mobile-quick-entry-offset', '0px')
    updateMobileQuickEntryMetrics()
    return
  }

  const offset = Math.max(0, window.innerHeight - viewport.height - viewport.offsetTop)
  root.style.setProperty('--mobile-quick-entry-offset', `${offset}px`)
  updateMobileQuickEntryMetrics(offset)
}

const updateMobileQuickEntryMetrics = (
  offset = Number.parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--mobile-quick-entry-offset')) || 0
): void => {
  const root = document.documentElement

  if (!showMobileQuickEntry.value) {
    root.style.setProperty('--mobile-quick-entry-height', '0px')
    root.style.setProperty('--mobile-quick-entry-safe-area', '0px')
    return
  }

  const measuredHeight = mobileQuickEntryRef.value?.offsetHeight ?? 64
  const safeArea = Math.max(measuredHeight + offset + 12, 76)

  root.style.setProperty('--mobile-quick-entry-height', `${measuredHeight}px`)
  root.style.setProperty('--mobile-quick-entry-safe-area', `${safeArea}px`)
}

onMounted(() => {
  updateShellClasses(route.path)
  window.addEventListener('route-change', handleRouteChange)
  window.addEventListener('resize', updateMobileQuickEntryOffset)
  window.visualViewport?.addEventListener('resize', updateMobileQuickEntryOffset)
  window.visualViewport?.addEventListener('scroll', updateMobileQuickEntryOffset)
  updateMobileQuickEntryOffset()

  if (typeof ResizeObserver !== 'undefined' && mobileQuickEntryRef.value) {
    mobileQuickEntryResizeObserver = new ResizeObserver(() => {
      updateMobileQuickEntryMetrics()
    })
    mobileQuickEntryResizeObserver.observe(mobileQuickEntryRef.value)
  }
})

onUnmounted(() => {
  document.body.classList.remove('front-theme-shell', 'admin-theme-shell', 'screen-theme-shell')
  window.removeEventListener('route-change', handleRouteChange)
  window.removeEventListener('resize', updateMobileQuickEntryOffset)
  window.visualViewport?.removeEventListener('resize', updateMobileQuickEntryOffset)
  window.visualViewport?.removeEventListener('scroll', updateMobileQuickEntryOffset)
  mobileQuickEntryResizeObserver?.disconnect()
})

defineExpose({
  setLoading: (status: boolean): void => {
    isLoading.value = status
  },
  addCachedView: (viewName: string): void => {
    if (!cachedViews.value.includes(viewName)) {
      cachedViews.value.push(viewName)
    }
  }
})
</script>

<style>
:root {
  --mobile-quick-entry-height: 64px;
  --mobile-quick-entry-safe-area: 76px;
}

.global-loading {
  position: fixed;
  inset: 0;
  background-color: var(--bg-overlay);
  backdrop-filter: blur(5px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid var(--border-light);
  border-top: 4px solid var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.mobile-quick-entry {
  display: none;
  position: fixed !important;
  left: 0;
  right: 0;
  bottom: var(--mobile-quick-entry-offset, 0px);
  z-index: 1200;
  background: linear-gradient(180deg, rgba(8, 24, 46, 0.96) 0%, rgba(10, 31, 58, 0.98) 100%);
  border-top: 1px solid rgba(134, 196, 255, 0.18);
  padding: 8px 10px calc(8px + env(safe-area-inset-bottom));
  box-shadow: 0 -16px 34px rgba(4, 14, 32, 0.24);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  transform: translateZ(0);
  will-change: transform, bottom;
  contain: paint;
  pointer-events: auto;
}

@media (max-width: 768px) {
  .page-container,
  .home-page,
  .auth-container,
  .profile-container,
  .evaluation-container,
  .expert-manage-container,
  .transformation-manage-container,
  .valuation-manage-container,
  .data-screen-container {
    box-sizing: border-box;
    padding-bottom: var(--mobile-quick-entry-safe-area) !important;
  }

  .mobile-quick-entry {
    display: block !important;
    visibility: visible !important;
    opacity: 1 !important;
    transform: translateZ(0) !important;
    padding: 7px 10px calc(7px + env(safe-area-inset-bottom));
  }
}

.mobile-entry-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: clamp(4px, 1.2vw, 8px);
  width: min(100%, 560px);
  margin: 0 auto;
}

.mobile-entry-card {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(134, 196, 255, 0.08);
  border-radius: clamp(10px, 2.6vw, 14px);
  min-height: clamp(46px, 13vw, 56px);
  padding: clamp(4px, 1.1vw, 6px) 2px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: clamp(2px, 0.8vw, 4px);
  color: rgba(231, 242, 255, 0.78);
  font-size: clamp(10px, 2.8vw, 12px);
  font-weight: 600;
  cursor: pointer;
}

.mobile-entry-card .el-icon {
  font-size: clamp(15px, 4.5vw, 18px);
}

.mobile-entry-card.active {
  color: #ffffff;
  background: linear-gradient(135deg, rgba(31, 113, 241, 0.82), rgba(24, 186, 204, 0.76));
  border-color: rgba(134, 196, 255, 0.3);
  box-shadow: 0 10px 24px rgba(19, 91, 188, 0.28);
}

[data-theme="dark"] .mobile-quick-entry {
  background: linear-gradient(180deg, rgba(6, 19, 38, 0.98) 0%, rgba(9, 26, 50, 1) 100%);
  border-top: 1px solid rgba(134, 196, 255, 0.16);
  box-shadow: 0 -12px 28px rgba(0, 0, 0, 0.34);
}

[data-theme="dark"] .mobile-entry-card {
  color: rgba(231, 242, 255, 0.78);
}

[data-theme="dark"] .mobile-entry-card.active {
  color: #ffffff;
  background: linear-gradient(135deg, rgba(31, 113, 241, 0.88), rgba(24, 186, 204, 0.82));
  border-color: rgba(134, 196, 255, 0.26);
  box-shadow: 0 10px 24px rgba(10, 44, 94, 0.32);
}

.mobile-entry-card span {
  white-space: nowrap;
  line-height: 1.05;
  transform: scale(0.98);
  transform-origin: center;
}

@media (max-width: 480px) {
  .mobile-quick-entry {
    padding: 5px 8px calc(5px + env(safe-area-inset-bottom));
  }

  .mobile-entry-grid {
    gap: 4px;
  }

  .mobile-entry-card {
    min-height: 42px;
    font-size: 10px;
  }
}

@media (max-width: 390px) {
  .mobile-quick-entry {
    padding: 5px 7px calc(5px + env(safe-area-inset-bottom));
  }

  .mobile-entry-grid {
    gap: 3px;
  }

  .mobile-entry-card {
    min-height: 40px;
    padding: 4px 1px;
    font-size: 10px;
    gap: 2px;
  }

  .mobile-entry-card .el-icon {
    font-size: 15px;
  }

  .mobile-entry-card span {
    letter-spacing: -0.2px;
  }
}

@media (max-width: 360px) {
  .mobile-quick-entry {
    padding: 5px 7px calc(5px + env(safe-area-inset-bottom));
  }

  .mobile-entry-card {
    min-height: 39px;
    font-size: 10px;
  }

  .mobile-entry-card .el-icon {
    font-size: 14px;
  }
}
</style>
