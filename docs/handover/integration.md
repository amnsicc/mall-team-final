# D 公共集成与最终验收

主责：谢鹏博（功能点 52、59），负责路由、状态、接口、数据库、系统整合及最终打磨。

- src/main.js 先安装 Pinia 再安装 Router；src/router/index.js 守卫显式传入共享 Pinia。
- src/stores/index.js 创建共享实例，src/stores/user.js 管理用户状态。
- src/api/product.js、server/src/main/java/com/example/mall/ProductController.java 和 server/src/main/resources/schema.sql 为商品接口与数据库字段核对依据。
- 最终结算使用 OrderController.java 对应的订单表及订单项表。登录仍依赖本地演示服务；现有凭证处理不等同于生产环境身份验证。

共同底稿为 2026-12-07 的 3aef6bc。组长确认其后当前工作树的改动作为最终打磨成果补录。组员未提供原始 Git 历史，本文档与提交时间均为当前整理日期，采用组长账号提交并由 AI 协助梳理。
