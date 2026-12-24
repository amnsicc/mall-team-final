const labels = new Map([
  ['keyboard', '电脑数码'],
  ['mouse', '电脑数码'],
  ['hub', '电脑数码'],
])

export function categoryLabel(category) {
  return labels.get(category) ?? (category || '其他')
}
