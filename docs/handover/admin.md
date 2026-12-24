# C 登录与后台交接

主责登记：王正亦（功能点 46、50）。实际完成情况以个人可核实材料为准。本记录由组长整理。

保留的协作交接事项：登录表单与校验、后台表单字段核对。组长接手登录异常验证和商品管理验收。

- src/views/Login.vue：登录表单与错误提示。
- src/views/AdminProducts.vue：商品表单、分页与操作。
- src/views/AdminOrders.vue：当前采用样例订单表格。
- src/views/AdminLayout.vue：后台布局与退出入口。
- src/api/auth.js、src/api/request.js、src/stores/user.js：共享身份和错误处理，顾客与管理员分流由组长补齐。

本次 HTTP 契约测试通过，覆盖登录、Bearer、分页、PUT、删除与 401。实际商品后端分类约束与扩充后的分类仍存在边界；后台订单表格尚未连接真实下单列表。
