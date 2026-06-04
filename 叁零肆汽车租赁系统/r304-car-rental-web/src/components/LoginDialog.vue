<template>
  <el-dialog
    v-model="visibleProxy"
    width="420px"
    :show-close="false"
    class="login-dialog"
    align-center
  >
    <template #header>
      <div class="login-dialog__header">
        <p>{{ modeTitle }}</p>
        <span>{{ modeHint }}</span>
      </div>
    </template>

    <el-form @submit.prevent="handleSubmit">
      <el-form-item v-if="mode !== 'reset'">
        <div class="login-dialog__mode">
          <el-button
            class="login-dialog__mode-btn"
            :class="{ 'is-active': mode === 'login' }"
            @click="switchMode('login')"
          >
            登录
          </el-button>
          <el-button
            class="login-dialog__mode-btn"
            :class="{ 'is-active': mode === 'register' }"
            @click="switchMode('register')"
          >
            注册
          </el-button>
        </div>
      </el-form-item>
      <el-form-item>
        <el-input
          v-model="phone"
          size="large"
          maxlength="11"
          placeholder="请输入手机号"
        />
      </el-form-item>
      <el-form-item v-if="mode === 'login' || mode === 'register'">
        <el-input
          v-model="password"
          type="password"
          size="large"
          maxlength="64"
          show-password
          :placeholder="mode === 'register' ? '请设置密码（至少 6 位）' : '请输入密码（至少 6 位）'"
          :autocomplete="mode === 'register' ? 'new-password' : 'current-password'"
        />
      </el-form-item>
      <el-form-item v-if="mode === 'reset'">
        <el-input
          v-model="password"
          type="password"
          size="large"
          maxlength="64"
          show-password
          placeholder="请输入新密码（至少 6 位）"
          autocomplete="new-password"
        />
      </el-form-item>
      <el-form-item v-if="mode === 'register' || mode === 'reset'">
        <el-input
          v-model="confirmPassword"
          type="password"
          size="large"
          maxlength="64"
          show-password
          placeholder="请再次输入密码"
          autocomplete="new-password"
        />
      </el-form-item>
      <el-form-item v-if="mode === 'register' || mode === 'reset'">
        <div class="login-dialog__sms-row">
          <el-input
            v-model="code"
            size="large"
            maxlength="6"
            placeholder="6 位短信验证码"
          />
          <el-button
            class="login-dialog__sms-btn"
            size="large"
            :disabled="!canSendCode"
            :loading="sendingCode"
            @click="handleSendCode"
          >
            {{ cooldown > 0 ? `${cooldown}s` : '获取验证码' }}
          </el-button>
        </div>
      </el-form-item>
      <p v-if="mode === 'login'" class="login-dialog__forgot">
        <el-button text type="primary" @click="switchMode('reset')">忘记密码？</el-button>
      </p>
      <p v-if="mode === 'reset'" class="login-dialog__forgot">
        <el-button text type="primary" @click="switchMode('login')">返回登录</el-button>
      </p>
      <div class="login-dialog__actions">
        <el-button text @click="visibleProxy = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ submitLabel }}
        </el-button>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  checkPhoneExists,
  phoneLogin,
  phoneRegister,
  resetTenantPassword,
  sendSmsCode,
  sendSmsCodeForReset
} from '../services/auth'
import { setTenantSession } from '../services/session'

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const phone = ref('')
const password = ref('')
const confirmPassword = ref('')
const code = ref('')
const mode = ref('login')
const submitting = ref(false)
const sendingCode = ref(false)
const cooldown = ref(0)

let cooldownTimer = null

const visibleProxy = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const modeTitle = computed(() => {
  if (mode.value === 'register') return '手机号注册'
  if (mode.value === 'reset') return '找回密码'
  return '手机号登录'
})

const modeHint = computed(() => {
  if (mode.value === 'reset') {
    return '向已注册手机号发送验证码，验证通过后可设置新密码。'
  }
  if (mode.value === 'register') {
    return '注册需短信验证码；密码经加密存储，30 天未使用将自动退出登录。'
  }
  return '登录使用密码；忘记密码可通过短信验证码重置。'
})

const submitLabel = computed(() => {
  if (mode.value === 'register') return '注册'
  if (mode.value === 'reset') return '重置密码'
  return '登录'
})

const canSendCode = computed(() => {
  if (cooldown.value > 0 || sendingCode.value) {
    return false
  }
  return /^1\d{10}$/.test(phone.value)
})

function apiErrorMessage(error, fallback) {
  return error?.friendlyMessage || error?.response?.data?.message || fallback
}

function startCooldown(seconds) {
  if (cooldownTimer) {
    clearInterval(cooldownTimer)
    cooldownTimer = null
  }
  cooldown.value = seconds
  cooldownTimer = setInterval(() => {
    cooldown.value--
    if (cooldown.value <= 0) {
      clearInterval(cooldownTimer)
      cooldownTimer = null
    }
  }, 1000)
}

function resetForm() {
  phone.value = ''
  password.value = ''
  confirmPassword.value = ''
  code.value = ''
  mode.value = 'login'
  if (cooldownTimer) {
    clearInterval(cooldownTimer)
    cooldownTimer = null
  }
  cooldown.value = 0
}

function switchMode(next) {
  mode.value = next
  password.value = ''
  confirmPassword.value = ''
  code.value = ''
}

function validatePassword(requireConfirm = false) {
  if (password.value.length < 6) {
    ElMessage.error('密码至少 6 位')
    return false
  }
  if (requireConfirm && password.value !== confirmPassword.value) {
    ElMessage.error('两次输入的密码不一致')
    return false
  }
  return true
}

watch(
  () => props.modelValue,
  (open) => {
    if (!open) {
      resetForm()
    }
  }
)

onUnmounted(() => {
  if (cooldownTimer) {
    clearInterval(cooldownTimer)
  }
})

async function handleSendCode() {
  if (!/^1\d{10}$/.test(phone.value)) {
    ElMessage.error('请输入正确的 11 位手机号')
    return
  }
  sendingCode.value = true
  try {
    if (mode.value === 'reset') {
      const { data: existsResp } = await checkPhoneExists(phone.value)
      if (!existsResp?.data?.exists) {
        ElMessage.warning('该手机号尚未注册，请先注册')
        switchMode('register')
        return
      }
    }
    const request = mode.value === 'reset' ? sendSmsCodeForReset : sendSmsCode
    const { data } = await request(phone.value)
    const demo = data?.data?.demoCode
    if (demo != null) {
      ElMessage.success(`${data.message} 演示验证码：${demo}`)
    } else {
      ElMessage.success(data.message || '验证码已发送')
    }
    startCooldown(60)
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '发送失败'))
  } finally {
    sendingCode.value = false
  }
}

async function completeLogin() {
  const { data } = await phoneLogin(phone.value, password.value)
  setTenantSession(data.data)
  ElMessage.success(data.message || '登录成功')
  emit('success', data.data)
  visibleProxy.value = false
}

async function handleResetPassword() {
  if (!validatePassword(true)) {
    return
  }
  if (!/^\d{6}$/.test(code.value)) {
    ElMessage.error('请输入 6 位验证码')
    return
  }
  const { data } = await resetTenantPassword(phone.value, code.value, password.value)
  ElMessage.success(data.message || '密码已重置，请登录')
  switchMode('login')
  confirmPassword.value = ''
  code.value = ''
}

async function handleSubmit() {
  if (!/^1\d{10}$/.test(phone.value)) {
    ElMessage.error('请输入正确的 11 位手机号')
    return
  }

  submitting.value = true
  try {
    if (mode.value === 'reset') {
      await handleResetPassword()
      return
    }

    if (!validatePassword(mode.value === 'register')) {
      return
    }
    if (mode.value === 'register' && !/^\d{6}$/.test(code.value)) {
      ElMessage.error('请输入 6 位验证码')
      return
    }

    const { data: existsResp } = await checkPhoneExists(phone.value)
    const exists = Boolean(existsResp?.data?.exists)

    if (mode.value === 'login') {
      if (!exists) {
        switchMode('register')
        ElMessage.warning('手机号未注册，已切换到注册')
        return
      }
      await completeLogin()
      return
    }

    if (exists) {
      switchMode('login')
      ElMessage.warning('手机号已存在，已切换到登录')
      return
    }

    const { data } = await phoneRegister(phone.value, code.value, password.value)
    ElMessage.success(data.message || '注册成功')
    await completeLogin()
  } catch (error) {
    ElMessage.error(apiErrorMessage(error, '操作失败'))
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-dialog__sms-row {
  display: flex;
  gap: 8px;
  width: 100%;
}

.login-dialog__sms-row .el-input {
  flex: 1;
  min-width: 0;
}

.login-dialog__mode {
  display: flex;
  gap: 8px;
  width: 100%;
}

.login-dialog__mode .el-button {
  flex: 1;
}

.login-dialog__forgot {
  margin: -4px 0 8px;
  text-align: right;
}

.login-dialog__forgot .el-button {
  padding: 0;
  height: auto;
}
</style>
