import { computed, ref } from 'vue'
import { categoryLabel } from '../data/categoryLabels.js'

export function useProductFilter(products) {
  const keyword = ref('')
  const category = ref('all')
  const priceMin = ref(null)
  const priceMax = ref(Infinity)
  const desc = ref(false)
  const query = ref('')

  function search(value = keyword.value) {
    query.value = value.trim().toLowerCase()
  }

  function resetFilters() {
    keyword.value = ''
    query.value = ''
    category.value = 'all'
    priceMin.value = null
    priceMax.value = Infinity
    desc.value = false
  }

  const filtered = computed(() => {
    return products.value.filter(
      (product) =>
        product.name.toLowerCase().includes(query.value) &&
        (category.value === 'all' || product.category === category.value || categoryLabel(product.category) === category.value),
    )
  })

  const priced = computed(() =>
    filtered.value.filter((product) => product.price >= (priceMin.value ?? 0) && product.price <= priceMax.value),
  )

  const sorted = computed(() =>
    [...priced.value].sort((a, b) =>
      desc.value ? b.price - a.price : a.price - b.price,
    ),
  )

  const categories = computed(() => [
    'all',
    ...new Set(products.value.map((product) => categoryLabel(product.category))),
  ])

  return {
    keyword,
    query,
    search,
    resetFilters,
    category,
    priceMin,
    priceMax,
    desc,
    categories,
    filtered,
    priced,
    sorted,
  }
}
