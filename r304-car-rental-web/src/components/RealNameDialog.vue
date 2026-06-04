<template>
  <el-dialog v-model="visibleProxy" width="460px" :show-close="false" class="login-dialog" align-center :close-on-click-modal="false">
    <template #header>
      <div class="login-dialog__header">
        <p>实名认证</p>
        <span>为保障交易安全，请填写真实姓名与身份证号（18 位，最后一位可为 X）。</span>
      </div>
    </template>
    <el-form @submit.prevent="handleSubmit">
      <el-form-item>
        <el-input v-model="realName" size="large" maxlength="50" placeholder="真实姓名" clearable />
      </el-form-item>
      <el-form-item>
        <el-input v-model="idCard" size="large" maxlength="18" placeholder="身份证号（18位）" clearable />
      </el-form-item>
      <div class="login-dialog__actions">
        <el-button text @click="visibleProxy = false">返回</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交实名</el-button>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { submitRealName } from '../services/auth'
import { getTenantSession } from '../services/session'

const props = defineProps({
  modelValue: { type: Boolean, required: true },
  userId: { type: Number, default: null }
})
const emit = defineEmits(['update:modelValue', 'success'])

const realName = ref('')
const idCard = ref('')
const submitting = ref(false)

const visibleProxy = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

watch(
  () => props.modelValue,
  (open) => {
    if (!open) {
      realName.value = ''
      idCard.value = ''
    }
  }
)

function isValidIdCard(id) {
  const text = String(id || '').trim().toUpperCase()
  if (!/^\d{17}[\dX]$/.test(text)) return false
  const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
  const map = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']
  let sum = 0
  for (let i = 0; i < 17; i++) {
    sum += Number(text[i]) * weights[i]
  }
  return map[sum % 11] === text[17]
}

async function handleSubmit() {
  if (!getTenantSession()?.id) {
    ElMessage.error('登录状态异常，请重新登录')
    return
  }
  if (!realName.value.trim()) {
    ElMessage.warning('请输入真实姓名')
    return
  }
  if (!isValidIdCard(idCard.value)) {
    ElMessage.warning('请输入正确的 18 位身份证号')
    return
  }
  submitting.value = true
  try {
    const { data } = await submitRealName(realName.value.trim(), idCard.value.trim().toUpperCase())
    if (!data.success || !data.data) {
      ElMessage.error(data.message || '实名认证失败')
      return
    }
    ElMessage.success(data.message || '实名认证成功')
    emit('success', data.data)
    visibleProxy.value = false
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '实名认证失败')
  } finally {
    submitting.value = false
  }
}
</script>

