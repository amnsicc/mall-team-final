# A 商品模块交接

主责：周子豪（功能点 5、16）。本记录由组长整理，依据现有源码与本次验收。原协作提交时间及个人作者尚无独立 Git 证据。

- 商品目录入口：src/views/ProductList.vue。
- 图片与分类：src/components/ProductCard.vue、src/components/ProductDetailView.vue、src/data/categoryLabels.js、IMAGE_SOURCES.md。
- 搜索和筛选：src/components/SearchBar.vue、src/composables/useProductFilter.js。
- 插槽：src/components/Panel.vue；调用方为 ProductList.vue。
- 基线已有目录、搜索、截图组件及插槽，后续商品扩充与分类改造由组长在 polish/catalog-ui 补录。

本次 pnpm test 中目录关键词、分类、价格上限、排序和重置断言通过。最终版本商品接口返回 109 条。图片逐张视觉验收未在本次重新进行。
