<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { matchesLoginRole } from '@/data/loginRoles.js'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const audience = computed(() => route.name === 'customer-login' ? 'customer' : 'admin')
const customer = computed(() => audience.value === 'customer')
const switching = computed(() => userStore.isLogin && !matchesLoginRole(userStore.profile?.role, audience.value))
const form = reactive({ username: '', password: '' })
const formRef = ref()
const busy = ref(false)
const error = ref('')
const rules = {
  username: [{ required: true, whitespace: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
watch(audience, () => {
  form.password = ''
  error.value = ''
})
async function login() {
  if (busy.value) return
  try { await formRef.value.validate() } catch { return }
  busy.value = true
  error.value = ''
  try {
    const loginAudience = audience.value
    const requested = route.query.from
    const user = await userStore.login(form, loginAudience)
    ElMessage.success(`欢迎，${user.nickname}`)
    const destination = typeof requested === 'string' && requested.startsWith('/') && !requested.startsWith('//')
      && router.resolve(requested).meta.loginAudience === loginAudience
      ? requested
      : loginAudience === 'customer' ? '/products' : '/admin/products'
    await router.replace(destination)
  } catch (reason) { error.value = reason.response ? '登录服务暂不可用，请重试' : reason.message }
  finally { busy.value = false }
}
</script>
<template>
  <section class="login-page">
    <p>{{ customer ? '微商城 · 顾客' : '微商城 · 后台' }}</p>
    <h1>{{ customer ? '顾客登录' : '登录' }}</h1>
    <p v-if="switching">{{ customer ? '请切换为顾客账号后继续。' : '请切换为后台账号后继续。' }}</p>
    <p v-else-if="customer && route.query.from">登录后继续结算，购物车已保留。</p>
    <el-alert v-if="error" :title="error" type="error" :closable="false" />
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="login">
      <el-form-item label="用户名" prop="username"><el-input v-model.trim="form.username" autocomplete="username" /></el-form-item>
      <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" show-password autocomplete="current-password" /></el-form-item>
      <el-button type="primary" native-type="submit" :loading="busy">登录</el-button>
    </el-form>
    <RouterLink to="/products">返回商城</RouterLink>
  </section>
</template>
<style scoped>
.login-page { max-width: 360px; margin: 32px auto; }
.login-page > p { color: #777; font-size: 13px; }
h1 { margin: 12px 0 28px; font-size: 32px; }
.el-form { margin: 24px 0; }
.el-button { width: 100%; }
a { color: #666; }
</style>
