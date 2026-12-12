# AI 协作与工程规则（RULES）

本文件用于约束本课程项目中的 AI 辅助开发（Vibe Coding）行为，保证项目可复现、可构建、可答辩。

## 1. 需求与范围

1. 先读课程试卷要求和已有原型 HTML，再确定数据模型与功能范围。
2. 不伪造不可用的框架版本；所有版本必须能在 Maven Central / npm 实际解析。
3. 以“可演示、可运行、可解释”为第一优先级，不堆砌无法在答辩中讲清的功能。
4. 核心业务数据为 Champion；User、Force、HeroRole、Lane、Guide、Favorite 为支撑业务数据。
5. 主题保持“英雄联盟英雄图鉴”，不改变业务背景。

## 2. 架构硬约束

- 必须前后端分离：`backend/` 只返回 JSON，`frontend/` 独立构建。
- 后端必须使用 Spring Boot 4.x、Java 21、Maven、MySQL 8。
- 后端按 `controller / service / repository / entity / dto / config / security` 分层。
- 前端使用 Vue 3 + Vite，组件库使用 Element Plus，图表使用 ECharts。
- 数据库初始化脚本放在 `sql/`，表结构以脚本和 JPA 实体保持一致。

## 3. 安全约束

1. Git 令牌、数据库密码、JWT 密钥不得写入源码、README、日志或提交历史。
2. 数据库密码通过环境变量 `DB_PASSWORD` 注入；默认值仅用于本地课程演示。
3. 用户密码使用 BCrypt 哈希存储。
4. JWT 必须校验签名和过期时间；前后端分离项目使用无状态 Session。
5. 所有写操作必须在后端做权限校验，不能只依赖前端隐藏按钮。
6. 接口错误不得向前端泄露堆栈、SQL、密钥和内部类名。

## 4. 编码规范

1. Controller 只做参数接收、校验和响应封装，不写业务逻辑。
2. Service 负责事务、权限、业务状态流转；Repository 负责数据访问。
3. 对外接口使用 DTO，不直接序列化 JPA Entity，避免循环引用和敏感字段泄露。
4. 请求 DTO 使用 Jakarta Validation；统一异常处理返回 `{ message, errors, timestamp }`。
5. 数据库字段使用蛇形命名，Java 字段使用驼峰命名。
6. 分页由后端完成；筛选条件在 Repository Specification 中组合。
7. 列表页必须处理空数据、加载中和接口错误提示。
8. 不提交 `target/`、`node_modules/`、`dist/`、IDE 配置、日志和 `.env`。

## 5. 数据库规范

1. MySQL 8，字符集 `utf8mb4`，排序规则 `utf8mb4_0900_ai_ci`。
2. 每张表使用自增主键；外键需要索引。
3. 用户、地区、定位、分路、英雄 CID 建唯一约束；收藏使用 `(user_id, champion_id)` 唯一约束。
4. 攻略状态使用枚举字符串：`DRAFT / PENDING / APPROVED / REJECTED`。
5. 删除英雄前必须检查是否存在关联攻略；收藏随英雄级联删除。
6. SQL 初始化脚本可独立执行，重复导入时先清理表再重建。

## 6. 前端规范

1. Axios 统一挂在 `src/api/http.js`，自动携带 JWT；401 时清理本地登录态。
2. 登录态存放在 `localStorage`，通过 `authStore` 读写。
3. 需要登录的路由使用 `meta.requiresAuth` 和全局前置守卫。
4. 管理员按钮根据角色显示，但接口权限仍以后端为准。
5. 图标 / 原画加载失败时显示文字占位，不出现破图。
6. 表单必须有必填、长度、格式校验；提交失败必须给出可读提示。
7. 保持 LoL 暗金主题一致，适配 1000px、760px、520px 断点。

## 7. 测试与提交

1. 新增核心接口必须补集成测试；合并前运行 `mvn test`。
2. 前端改动后运行 `pnpm build`；核心页面用浏览器自动化回归。
3. Git 提交按阶段拆分，每个提交只包含一个清晰主题；提交信息使用 `feat / fix / docs / test / chore` 前缀。
4. 远程仓库必须保留完整的本地分阶段提交记录，禁止答辩前一次性上传。
5. README 必须写明启动方式、数据库初始化、测试账号、远程仓库和功能验收点。

## 8. AI 辅助边界

- AI 可以生成代码、测试、SQL、文档和排错建议；
- 本人负责确认业务逻辑、数据真实性、测试结果和演示流程；
- 发现 AI 生成内容与实际环境不符时，必须以实际验证结果为准并记录在 `docs/prompt-log.md`；
- 不把 AI 生成的“理论上可行”当作“已经验证”。
