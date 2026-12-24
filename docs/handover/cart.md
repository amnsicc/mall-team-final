# B 购物车与订单模块交接

主责：许登凯（功能点 20、30）。本记录由组长整理。已有实际协作贡献由组员核对，原始作者和时间未由 Git 证明。

- src/stores/cart.js 提供 add、setCount、remove、clear 与库存同步。
- src/composables/useCart.js 提供购物车访问接口；src/views/Cart.vue 提供界面。
- 基线购物车已有增减、清空、删除和总价计算。
- 结算及订单提交在答辩后由组长补齐，新增 src/views/Checkout.vue、src/api/order.js、OrderController.java，实际差异见 polish/order-auth。

本次 pnpm test 中库存边界、合计、删除、清空、商品变动同步及 ID 类型测试通过。订单真实数据库写入在此前开发验证，本次未重复写入正式验收数据。
