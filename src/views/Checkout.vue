<script setup>
import { ref } from 'vue'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api/order'

const cart = useCartStore()
const submitting = ref(false)
const order = ref(null)
const error = ref('')
const retryKey = 'mall-pending-checkout'

function orderRequest(items) {
  const signature = JSON.stringify(items)
  const previous = JSON.parse(sessionStorage.getItem(retryKey) || 'null')
  const requestId = previous?.signature === signature ? previous.requestId : crypto.randomUUID()
  sessionStorage.setItem(retryKey, JSON.stringify({ signature, requestId }))
  return { requestId, items }
}

async function submitOrder() {
  if (submitting.value || order.value || cart.isEmpty) return
  const items = cart.items.map(({ id, quantity }) => ({ productId: Number(id), quantity }))
    .sort((a, b) => a.productId - b.productId)
  submitting.value = true
  error.value = ''
  try {
    const result = await createOrder(orderRequest(items))
    for (const item of items) {
      const current = cart.items.find((entry) => Number(entry.id) === item.productId)
      if (current) cart.setCount(current.id, current.quantity - item.quantity)
    }
    sessionStorage.removeItem(retryKey)
    order.value = result
  } catch (reason) {
    error.value = reason.response?.data?.message || '订单提交失败，请检查库存或稍后重试。'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <section class="checkout">
    <h1>确认订单</h1>
    <template v-if="order">
      <el-alert title="订单提交成功" type="success" :closable="false" />
      <p>订单号 {{ order.id }}</p>
      <p>状态 {{ order.status }} · 订单金额 ¥ {{ order.total }}</p>
      <RouterLink to="/products">继续选购</RouterLink>
    </template>
    <template v-else-if="cart.isEmpty">
      <p>购物车里没有可以下单的商品。</p>
      <RouterLink to="/products">去选购</RouterLink>
    </template>
    <form v-else @submit.prevent="submitOrder">
      <ul>
        <li v-for="item in cart.items" :key="item.id">
          <span>{{ item.name }} × {{ item.quantity }}</span>
          <span>¥ {{ (item.price * item.quantity).toFixed(2) }}</span>
        </li>
      </ul>
      <p>预计合计 <strong>¥ {{ cart.totalPrice }}</strong></p>
      <p>实际金额和库存以提交时服务端核算为准。</p>
      <el-alert v-if="error" :title="error" type="error" :closable="false" />
      <footer>
        <RouterLink to="/cart">返回购物车</RouterLink>
        <el-button type="primary" native-type="submit" :loading="submitting">提交订单</el-button>
      </footer>
    </form>
  </section>
</template>

<style scoped>
.checkout { max-width: 700px; margin: 32px auto; }
ul { list-style: none; padding: 0; }
li, footer { display: flex; justify-content: space-between; align-items: center; gap: 16px; padding: 14px 0; }
li { border-bottom: 1px solid #ddd; }
</style>
