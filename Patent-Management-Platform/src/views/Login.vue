<template>
  <div class="auth-container">
    <div class="bg-shape shape-1"></div>
    <div class="bg-shape shape-2"></div>
    <div class="bg-shape shape-3"></div>

    <div class="auth-shell">
      <div class="auth-card panel-glow">
        <div class="auth-header">
          <div class="brand-badge">{{ PLATFORM_NAME }}</div>
          <div class="logo-icon-wrapper">
            <el-icon class="logo-icon"><CollectionTag /></el-icon>
          </div>
          <h1 class="auth-title">欢迎回来</h1>
          <p class="auth-subtitle">登录 {{ PLATFORM_NAME }}，继续您的专利检索与成果转化工作。</p>
        </div>

        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top" class="login-form" @submit.prevent="handleLogin">
          <el-form-item label="账号" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名、邮箱或手机号" size="large" clearable class="glass-input" @keyup.enter="handleLogin">
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" clearable show-password class="glass-input" @keyup.enter="handleLogin">
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <div class="form-actions">
            <el-checkbox v-model="rememberMe" class="remember-me">记住我</el-checkbox>
            <el-link type="primary" class="forgot-password">如忘记密码，请联系管理员</el-link>
          </div>

          <el-form-item>
            <el-button type="primary" :loading="loading" size="large" class="login-button btn-primary" style="width: 100%" @click="handleLogin">
              登录
            </el-button>
          </el-form-item>

          <div class="login-footer">
            <span class="no-account">还没有账号？</span>
            <el-link type="primary" @click="goToRegister" class="register-link">立即注册</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, CollectionTag } from '@element-plus/icons-vue'
import { authApi } from '../api'
import type { LoginParams } from '../types/auth'
import type { FormInstance, FormRules } from 'element-plus'
import { PLATFORM_NAME } from '@/constants/brand'

const router = useRouter()
const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive<LoginParams>({
  username: '',
  password: ''
})

const validatePasswordStrength = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback()
    return
  }
  const hasLetter = /[a-zA-Z]/.test(value)
  const hasNumber = /\d/.test(value)
  if (!hasLetter || !hasNumber) {
    callback(new Error('密码需同时包含字母和数字'))
    return
  }
  callback()
}

const loginRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 50, message: '账号长度需在 3 到 50 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6 到 20 个字符之间', trigger: 'blur' },
    { validator: validatePasswordStrength, trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async valid => {
    if (!valid) return

    try {
      loading.value = true
      const response = await authApi.login(loginForm)
      const token = typeof response === 'string' ? response : (response as any)?.token
      if (!token || typeof token !== 'string') {
        throw new Error('登录返回格式异常')
      }

      localStorage.setItem('token', token)
      if (rememberMe.value) {
        localStorage.setItem('rememberedUsername', loginForm.username)
      } else {
        localStorage.removeItem('rememberedUsername')
      }

      ElMessage.success('登录成功')
      const redirect = router.currentRoute.value.query.redirect as string
      router.push(redirect || '/')
    } catch (error: any) {
      ElMessage.error(error?.message || '登录失败，请检查账号和密码')
    } finally {
      loading.value = false
    }
  })
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.auth-container { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(160deg, #f5f9ff 0%, #eef5ff 50%, #f7fbff 100%); padding: 20px; position: relative; overflow: hidden; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(100px); z-index: 0; opacity: 0.28; }
.shape-1 { width: 500px; height: 500px; background: var(--brand-bright-blue); top: -100px; left: -100px; animation: float 15s infinite ease-in-out; }
.shape-2 { width: 400px; height: 400px; background: var(--brand-cyan); bottom: -50px; right: -50px; animation: float 20s infinite ease-in-out reverse; }
.shape-3 { width: 300px; height: 300px; background: var(--brand-teal-blue); top: 40%; left: 40%; animation: pulse 10s infinite ease-in-out; }
.auth-shell { width: 100%; max-width: 460px; position: relative; z-index: 2; }
@keyframes float { 0% { transform: translate(0, 0) rotate(0deg); } 50% { transform: translate(50px, 50px) rotate(10deg); } 100% { transform: translate(0, 0) rotate(0deg); } }
@keyframes pulse { 0% { transform: scale(1); opacity: 0.3; } 50% { transform: scale(1.2); opacity: 0.5; } 100% { transform: scale(1); opacity: 0.3; } }
.auth-card { width: 100%; max-width: 460px; padding: 42px 36px; z-index: 1; background: rgba(255, 255, 255, 0.76) !important; backdrop-filter: blur(16px) !important; border: 1px solid rgba(61, 125, 255, 0.18) !important; box-shadow: 0 18px 38px rgba(67, 94, 153, 0.14), inset 0 1px 0 rgba(255, 255, 255, 0.8) !important; animation: slideUp 0.6s cubic-bezier(0.25, 0.8, 0.25, 1); border-radius: 20px; }
@keyframes slideUp { from { opacity: 0; transform: translateY(40px); } to { opacity: 1; transform: translateY(0); } }
.auth-header { text-align: center; margin-bottom: 28px; position: relative; }
.brand-badge { display: inline-flex; align-items: center; justify-content: center; max-width: min(100%, 280px); margin: 0 auto 12px; font-size: 11px; font-weight: 700; letter-spacing: 0.4px; line-height: 1.35; padding: 6px 12px; border-radius: 999px; color: #3a5f9b; background: rgba(61, 125, 255, 0.1); border: 1px solid rgba(61, 125, 255, 0.2); white-space: normal; word-break: break-word; }
.logo-icon-wrapper { width: 58px; height: 58px; background: linear-gradient(135deg, #5d97ff 0%, #66c8ff 100%); border-radius: 14px; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px; box-shadow: 0 10px 22px rgba(61, 125, 255, 0.3); }
.logo-icon { font-size: 32px; color: white; }
.auth-title { font-size: 30px; font-weight: 700; color: #243f72; margin-bottom: 8px; letter-spacing: -0.5px; }
.auth-subtitle { color: #6680a7; font-size: 14px; line-height: 1.6; }
.login-form { width: 100%; }
:deep(.el-input__wrapper) { background-color: rgba(255, 255, 255, 0.9) !important; box-shadow: 0 0 0 1px rgba(61, 125, 255, 0.18) inset !important; border-radius: 10px; padding-left: 12px; transition: all 0.3s ease; }
:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) { background-color: rgba(255, 255, 255, 1) !important; box-shadow: 0 0 0 2px rgba(61, 125, 255, 0.52) inset !important; }
:deep(.el-input__inner) { color: var(--text-primary) !important; height: 48px; }
.input-icon { color: #6a86b0; font-size: 18px; opacity: 0.8; transition: all 0.3s ease; }
:deep(.el-input__wrapper.is-focus) .input-icon { opacity: 1; color: #3d7dff; transform: scale(1.1); }
:deep(.el-form-item__label) { color: #4f698f; font-weight: 600; margin-bottom: 6px; }
.form-actions { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; gap: 12px; }
:deep(.el-checkbox__label) { color: #617a9f; }
:deep(.el-checkbox__input.is-checked .el-checkbox__inner) { background-color: var(--brand-bright-blue); border-color: var(--brand-bright-blue); }
.forgot-password { color: #3d7dff; font-weight: 500; }
.login-button { height: 48px; font-size: 16px; letter-spacing: 1px; border: none; border-radius: 999px; background: linear-gradient(135deg, #3d7dff 0%, #64b8ff 100%); box-shadow: 0 12px 24px rgba(61, 125, 255, 0.3); }
.login-footer { text-align: center; margin-top: 24px; color: #6a82a8; }
.no-account { margin-right: 8px; }
.register-link { font-weight: 600; color: #3d7dff; text-decoration: underline; text-underline-offset: 2px; }
</style>
