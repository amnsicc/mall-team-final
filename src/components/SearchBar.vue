<script setup>
import { computed } from 'vue'
import { categoryLabel } from '@/data/categoryLabels'
defineProps({ categories: { type: Array, required: true } })
const keyword = defineModel('keyword', { type: String, default: '' })
const category = defineModel('category', { type: String, default: 'all' })
const priceMin = defineModel('priceMin', { type: Number, default: null })
const priceMax = defineModel('priceMax', { type: Number, default: Infinity })
const desc = defineModel('desc', { type: Boolean, default: false })
const emit = defineEmits({
  'do-search': (value) => typeof value === 'string',
  'do-reset': () => true,
})

const invalidRange = computed(() => (priceMin.value ?? 0) > priceMax.value)

function readPrice(event, fallback) {
  const input = event.target
  if (!Number.isFinite(input.valueAsNumber)) return fallback
  if (input.valueAsNumber < 0) input.value = '0'
  return input.valueAsNumber
}

function doReset() {
  keyword.value = ''
  category.value = 'all'
  priceMin.value = null
  priceMax.value = Infinity
  desc.value = false
  emit('do-reset')
}
</script>

<template>
  <form class="toolbar" @submit.prevent="keyword && emit('do-search', keyword)">
    <input v-focus v-model.trim="keyword" type="search" aria-label="搜索商品" placeholder="输入后按回车搜索" />
    <button class="search-button" type="submit" :disabled="!keyword">搜索</button>
    <button type="button" @click="doReset">重置筛选</button>
    <select v-model="category" aria-label="商品分类">
      <option v-for="item in categories" :key="item" :value="item">{{ item === 'all' ? '全部分类' : categoryLabel(item) }}</option>
    </select>
    <div class="filter-field" role="group" aria-label="价格范围">
      <span>价格</span>
      <input :value="priceMin ?? ''" type="number" min="0" step="0.01" inputmode="decimal"
        aria-label="最低价格" placeholder="最低价" :aria-invalid="invalidRange || undefined"
        @input="priceMin = readPrice($event, null)" />
      <span>至</span>
      <input :value="Number.isFinite(priceMax) ? priceMax : ''" type="number" min="0" step="0.01"
        inputmode="decimal" aria-label="最高价格" placeholder="最高价" :aria-invalid="invalidRange || undefined"
        @input="priceMax = readPrice($event, Infinity)" />
    </div>
    <label class="filter-field"><input v-model="desc" type="checkbox" />价格降序</label>
    <p v-if="invalidRange" class="price-error" role="status">最高价不能低于最低价</p>
  </form>
</template>

<style scoped>
.toolbar { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; margin-bottom: 20px; }
input[type='search'] { flex: 1 1 220px; min-width: 0; }
input[type='search'], select, button { height: 40px; padding: 0 12px; border: 1px solid #c6c1b8; border-radius: 6px; background: #fff; color: #252525; font: inherit; }
button { cursor: pointer; }
button:hover { border-color: #c43d2f; }
.search-button { background: #202020; color: #fff; border-color: #202020; }
.search-button:disabled { opacity: .45; cursor: not-allowed; }
input:focus-visible, select:focus-visible, button:focus-visible { outline: 2px solid #c43d2f; outline-offset: 2px; }
.filter-field { display: inline-flex; align-items: center; gap: 8px; color: #666; font-size: 13px; }
.filter-field input { accent-color: #c43d2f; }
.price-error { flex-basis: 100%; margin: 0; color: #a63225; font-size: 13px; }
input[type='number'] {
  box-sizing: border-box;
  width: 88px;
  height: 40px;
  padding: 0 8px;
  border: 1px solid #c6c1b8;
  border-radius: 6px;
  background: #fff;
  color: #252525;
  font: inherit;
}
@media (max-width: 560px) { input[type='search'] { flex-basis: 100%; } }
</style>
