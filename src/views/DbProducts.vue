<script setup>
import { ref, onMounted } from 'vue'
import { getDbMeta, getProductsFromDb, patchProductInDb } from '@/api/database'
const meta = ref(null)
const products = ref([])
const loading = ref(false)
const error = ref('')
const saving = ref(false)
async function load() {
  loading.value = true
  error.value = ''
  try {
    const [info, rows] = await Promise.all([getDbMeta(), getProductsFromDb()])
    meta.value = info
    products.value = rows
  } catch {
    error.value = '连不上 Spring Boot 后端，请检查服务与数据库后重试。'
  } finally { loading.value = false }
}
async function renameFirst() {
  if (!products.value.length || saving.value) return
  const first = products.value[0]
  const name = prompt('把第一件商品改名为', first.name)
  if (!name?.trim()) return
  saving.value = true
  try {
    await patchProductInDb(first.id, { name: name.trim() })
    await load()
  } catch { error.value = '改名失败，请检查名称长度和后端连接后重试。' }
  finally { saving.value = false }
}
onMounted(load)
</script>
<template>
  <section>
    <h1>数据库商品</h1>
    <p v-if="loading" role="status">正在查询数据库…</p>
    <div v-else-if="error" role="alert">{{ error }} <button @click="load">重试</button></div>
    <template v-else-if="meta">
      <p class="db-meta">{{ meta.engine }} · 库 {{ meta.database }} · 表 {{ meta.table }} · {{ meta.products }} 行</p>
      <div class="db-actions"><button @click="load">重新查询数据库</button><button :disabled="saving || !products.length" @click="renameFirst">修改第一件商品名称</button></div>
      <div class="db-table"><table><thead><tr><th>ID</th><th>名称</th><th>价格</th><th>库存</th><th>分类</th></tr></thead>
        <tbody><tr v-for="p in products" :key="p.id"><td>{{ p.id }}</td><td>{{ p.name }}</td><td>¥ {{ p.price }}</td><td>{{ p.stock }}</td><td>{{ p.category }}</td></tr></tbody>
      </table></div>
      <p v-if="!products.length">数据库中暂无商品。</p>
    </template>
  </section>
</template>
<style scoped>
h1 { font-size: 28px; } .db-meta { padding: 16px 0; border-block: 1px solid #ddd; }
.db-actions { display: flex; flex-wrap: wrap; gap: 12px; margin: 20px 0; }
button { background: #fff; padding: 10px 14px; border: 1px solid #bbb; border-radius: 4px; cursor: pointer; }
.db-table { overflow-x: auto; } table { border-collapse: collapse; width: 100%; }
th, td { border-bottom: 1px solid #ddd; padding: 14px; text-align: left; white-space: nowrap; } [role=alert] { color: #a32c22; }
</style>
