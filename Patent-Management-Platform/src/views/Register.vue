<template>
  <div class="auth-container">
    <div class="bg-shape shape-1"></div>
    <div class="bg-shape shape-2"></div>

    <div class="auth-card glass-card">
      <div class="auth-header">
        <div class="logo-icon-wrapper">
          <el-icon class="logo-icon"><User /></el-icon>
        </div>
        <h1 class="auth-title">{{ PLATFORM_NAME }}</h1>
        <p class="auth-subtitle">创建您的平台账号</p>
      </div>

      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top" class="register-form">
        <el-form-item prop="username" class="glass-form-item">
          <el-input v-model="registerForm.username" placeholder="用户名（3-20 位，支持字母、数字、下划线）" size="large" class="glass-input" @keyup.enter="handleRegister">
            <template #prefix>
              <el-icon class="input-icon"><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password" class="glass-form-item">
          <el-input v-model="registerForm.password" type="password" placeholder="密码（6-20 位，需包含字母和数字）" show-password size="large" class="glass-input" @keyup.enter="handleRegister">
            <template #prefix>
              <el-icon class="input-icon"><Lock /></el-icon>
            </template>
          </el-input>
          <div v-if="registerForm.password" class="password-strength">
            <div class="strength-bar-bg">
              <div class="strength-bar" :style="{ width: strengthWidth + '%', background: strengthColor }"></div>
            </div>
            <span class="strength-text" :style="{ color: strengthColor }">{{ strengthText }}</span>
          </div>
        </el-form-item>

        <el-form-item prop="confirmPassword" class="glass-form-item">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" show-password size="large" class="glass-input" @keyup.enter="handleRegister">
            <template #prefix>
              <el-icon class="input-icon"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="phone" class="glass-form-item">
          <el-input v-model="registerForm.phone" placeholder="手机号（选填）" size="large" class="glass-input">
            <template #prefix>
              <el-icon class="input-icon"><Iphone /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister" size="large" class="register-button apple-btn" round style="width: 100%">
            立即注册
          </el-button>
        </el-form-item>

        <div class="register-footer">
          <span class="has-account">已有账号？</span>
          <el-link type="primary" @click="goToLogin" class="login-link">立即登录</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Iphone } from '@element-plus/icons-vue'
import { authApi } from '../api'
import type { RegisterParams } from '../types/auth'
import type { FormInstance, FormRules } from 'element-plus'
import { PLATFORM_NAME } from '@/constants/brand'

const router = useRouter()
const registerFormRef = ref<FormInstance>()
const loading = ref(false)
const strengthWidth = ref(0)
const strengthText = ref('')

const strengthColor = computed(() => {
  if (strengthWidth.value < 40) return '#FF3B30'
  if (strengthWidth.value < 80) return '#FF9500'
  return '#34C759'
})

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  nickname: ''
})

const checkPasswordStrength = (password: string) => {
  let score = 0
  if (password.length >= 8) score += 25
  else if (password.length >= 6) score += 10
  if (/[a-zA-Z]/.test(password)) score += 25
  if (/\d/.test(password)) score += 25
  if (/[^a-zA-Z0-9]/.test(password)) score += 25

  strengthWidth.value = Math.min(score, 100)
  if (score < 50) strengthText.value = '弱'
  else if (score < 80) strengthText.value = '中'
  else strengthText.value = '强'
}

watch(() => registerForm.password, val => {
  if (val) checkPasswordStrength(val)
  else {
    strengthWidth.value = 0
    strengthText.value = ''
  }
})

const validateUsername = (_rule: any, value: string, callback: any) => {
  const reg = /^[a-zA-Z0-9_]{3,20}$/
  if (value && !reg.test(value)) {
    callback(new Error('用户名仅支持字母、数字和下划线，长度为 3 到 20 位'))
    return
  }
  callback()
}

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

const registerRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { validator: validateUsername, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6 到 20 个字符之间', trigger: 'blur' },
    { validator: validatePasswordStrength, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' },
    { required: false }
  ]
})

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async valid => {
    if (!valid) return

    try {
      loading.value = true
      const registerData: RegisterParams = {
        username: registerForm.username,
        password: registerForm.password,
        phone: registerForm.phone,
        email: registerForm.email,
        nickname: registerForm.nickname
      }

      await authApi.register(registerData)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error: any) {
      ElMessage.error(error?.message || '注册失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.auth-container { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: radial-gradient(circle at 30% 30%, #5f9cff, transparent 50%), radial-gradient(circle at 70% 70%, #7f5fff, transparent 50%), #0d1117; padding: 20px; position: relative; overflow: hidden; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(80px); z-index: 0; opacity: 0.6; }
.shape-1 { width: 400px; height: 400px; background: #007AFF; top: -100px; left: -100px; animation: float 10s infinite ease-in-out; }
.shape-2 { width: 300px; height: 300px; background: #5856D6; bottom: -50px; right: -50px; animation: float 15s infinite ease-in-out reverse; }
@keyframes float { 0% { transform: translate(0, 0); } 50% { transform: translate(30px, 50px); } 100% { transform: translate(0, 0); } }
.auth-card { width: 100%; max-width: 460px; padding: 40px; z-index: 1; background: rgba(255, 255, 255, 0.75) !important; backdrop-filter: blur(30px) !important; border: 1px solid rgba(255, 255, 255, 0.5) !important; box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1) !important; animation: slideUp 0.6s cubic-bezier(0.25, 0.8, 0.25, 1); border-radius: 24px !important; }
@keyframes slideUp { from { opacity: 0; transform: translateY(40px); } to { opacity: 1; transform: translateY(0); } }
.auth-header { text-align: center; margin-bottom: 32px; }
.logo-icon-wrapper { width: 64px; height: 64px; background: linear-gradient(135deg, #007AFF 0%, #0062cc 100%); border-radius: 16px; display: flex; align-items: center; justify-content: center; margin: 0 auto 24px; box-shadow: 0 8px 16px rgba(0, 122, 255, 0.3); }
.logo-icon { font-size: 32px; color: white; }
.auth-title { font-size: 28px; font-weight: 700; color: var(--text-primary); margin-bottom: 8px; letter-spacing: -0.5px; }
.auth-subtitle { color: var(--text-secondary); font-size: 16px; }
.register-form { width: 100%; }
.glass-form-item { margin-bottom: 24px; }
:deep(.el-input__wrapper) { background: rgba(255, 255, 255, 0.5) !important; border: 1px solid rgba(0, 0, 0, 0.1) !important; border-radius: 12px !important; height: 48px; padding-left: 12px; box-shadow: none !important; transition: all 0.3s ease; }
:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) { background: rgba(255, 255, 255, 0.9) !important; border-color: var(--primary-color) !important; box-shadow: 0 0 0 2px rgba(0, 122, 255, 0.1) !important; }
.input-icon { font-size: 20px; color: #1D1D1F; opacity: 0.6; transition: all 0.3s ease; }
:deep(.el-input__wrapper.is-focus) .input-icon { opacity: 1; color: var(--primary-color); transform: scale(1.05); }
.register-button { width: 100%; height: 48px; font-size: 16px; letter-spacing: 1px; background: linear-gradient(135deg, #007AFF 0%, #0062cc 100%); border: none; margin-top: 16px; border-radius: 999px; }
.register-footer { text-align: center; margin-top: 24px; color: var(--text-secondary); }
.has-account { margin-right: 8px; }
.login-link { font-weight: 600; color: var(--primary-color); }
.password-strength { margin-top: 12px; display: flex; align-items: center; gap: 12px; }
.strength-bar-bg { flex: 1; height: 4px; background: rgba(0, 0, 0, 0.1); border-radius: 2px; overflow: hidden; }
.strength-bar { height: 100%; border-radius: 2px; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.strength-text { font-size: 12px; font-weight: 500; min-width: 24px; }
</style>
