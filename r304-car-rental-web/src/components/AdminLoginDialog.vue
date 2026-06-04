<template>
  <el-dialog
    v-model="visibleProxy"
    width="420px"
    :show-close="false"
    class="login-dialog admin-login-dialog"
    align-center
    :close-on-click-modal="false"
  >
    <template #header>
      <div class="login-dialog__header">
        <p>管理员登录</p>
      </div>
    </template>

    <el-form @submit.prevent="handleSubmit">
      <el-form-item>
        <el-input v-model="username" size="large" maxlength="50" placeholder="管理员账号" clearable />
      </el-form-item>
      <el-form-item>
        <el-input
          v-model="password"
          size="large"
          type="password"
          maxlength="64"
          placeholder="密码"
          show-password
          clearable
        />
      </el-form-item>
      <p class="login-dialog__hint">演示账号：admin，密码：admin123456</p>
      <div class="login-dialog__actions">
        <el-button text @click="handleBack">返回</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">登录</el-button>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { adminLogin } from '../services/auth'

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'success'])
const router = useRouter()
const username = ref('')
const password = ref('')
const submitting = ref(false)

const visibleProxy = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

watch(
  () => props.modelValue,
  (open) => {
    if (!open) {
      username.value = ''
      password.value = ''
    }
  }
)

async function handleSubmit() {
  const account = username.value.trim()
  if (!account) {
    ElMessage.warning('请输入管理员账号')
    return
  }
  if (!password.value) {
    ElMessage.warning('请输入密码')
    return
  }
  submitting.value = true
  try {
    const { data } = await adminLogin(account, password.value)
    if (!data.success || !data.data) {
      ElMessage.error(data.message || '登录失败')
      return
    }
    ElMessage.success(data.message || '登录成功')
    emit('success', data.data)
    visibleProxy.value = false
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '登录失败')
  } finally {
    submitting.value = false
  }
}

function handleBack() {
  visibleProxy.value = false
  router.push('/')
}
</script>
