# 微商城小组项目

当前 `main` 为小组开发前的第 13 周共同底稿。基线来自既有课程项目提交 `42bff072797c17d48da1bafcca7bcde05a7671ca`。商品已有 Spring Boot 与 MySQL 接入，购物车已有 Pinia，登录仍由 json-server 提供。小组整合版会把用户与订单接入 MySQL，并统一接口与路由。

## 分支

| 分支 | 模块 |
| --- | --- |
| `feature/front-catalog` | A 前台商品与服务端分页 |
| `feature/front-order` | B 购物车、结算与我的订单 |
| `feature/admin` | C 后台商品、订单与用户页面 |
| `main` | 组长维护共同基线，通过 PR 集成 |

先确认自己能克隆仓库，再切换至自己的分支。按角色包里的说明复用组员提供的参考源码，实际接入、迭代、测试后提交；PR 描述写清复用来源、本人做的改动、验证结果和联调依赖。公共 API、路由、数据库和全局配置由组长统筹。

## 启动共同底稿

需要 Node.js 22.18+ 或 24.12+、pnpm、JDK 25 和 MySQL。执行 `pnpm install --frozen-lockfile`，在本地 MySQL 建 `mall` 库并配置 `DB_USER`、`DB_PASSWORD`。Spring Boot 启动时执行本项目的 schema.sql 和 data.sql。

```powershell
# 终端 1（数据库环境变量在该终端设置）
cd server
.\gradlew.bat bootRun
```

```powershell
# 终端 2 / 终端 3 分别在仓库根目录运行
pnpm mock
pnpm dev
```

前端默认 `http://localhost:5173/#/products`。Spring Boot 使用 8080，mock 使用 3001。可用 `pnpm test` 与 `pnpm build` 验证。数据库口令、本机配置、依赖与构建产物请留在工作区。
