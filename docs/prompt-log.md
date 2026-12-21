# Prompt Log：AI 辅助开发过程记录

> 说明：本文件记录课程项目中使用 AI 辅助开发的阶段、关键提示词、AI 输出判断与人工修正。仓库中不保存任何 Git 令牌、数据库密码或其他私密凭据。

## 阶段 0：输入材料与任务拆解

### 用户输入（摘要）

- 提供已有原型文件 `lol-hero-gallery-v3.html`；
- 提供《JavaEE企业级开发》期末考查试卷 A 卷；
- 提供 Gitee 账号与仓库，要求将项目成果提交到远程仓库。

### AI 处理

1. 读取原型 HTML：确认是纯前端单文件页面，数据保存在 `localStorage`，已有 36 位英雄、6 个地区、英雄 CRUD 和"实验报告"页，但没有真实后端、数据库、注册和前后端分离。
2. 解析试卷要求：
   - Spring Boot 4.x + Java 21 + Maven + MySQL 8；
   - 前后端分离，前端推荐 Vue 3；
   - 用户注册登录、核心数据 CRUD、完整业务闭环；
   - README、SQL、`.gitignore`、分阶段 Git 提交；
   - 7 个进阶加分项。
3. 将原型升级为全栈项目，而不是保留静态 `localStorage` 版本。

### 人工确认的设计决策

- 主题继续沿用"英雄联盟英雄图鉴"；
- 核心业务数据：Champion；
- 支撑数据：User、Force、HeroRole、Lane、Guide、Favorite；
- 核心业务闭环：注册登录 → 浏览检索英雄 → 收藏 → 投稿攻略 → 管理员审核 → 攻略发布。

## 阶段 1：技术版本核对

### 提示词（摘要）

> 检查试卷要求的 Spring Boot 4.1.11 是否能在 Maven Central 解析，并确认 Spring Boot 4 的 starter 名称。

### AI 输出与验证

- 查询 Maven Central metadata：`spring-boot-starter-parent` 的最新 4.1.x 版本为 **4.1.3**，不存在 4.1.11；4.2.0 也已发布。
- 确认 Spring Boot 4 采用 `spring-boot-starter-webmvc`，测试使用 `spring-boot-starter-webmvc-test`。
- 结论：不伪造依赖版本，改用可真实构建的 4.1.3，并在 README 和项目报告中写明原因。

### 人工修正

- 没有把 `4.1.11` 写进 `pom.xml`，因为那样项目无法构建和演示，违反"可复现"原则；
- 保留"Spring Boot 4.x"这一硬性要求。

## 阶段 2：数据抽取与数据库设计

### 提示词（摘要）

> 从原型 HTML 抽取 6 个地区、36 位英雄和 180 个技能，生成后端种子数据和 MySQL 初始化脚本。

### AI 处理

- 用 Node `vm` 读取原型的 `REGIONS` 和 `DEFAULT_HEROES` 常量，生成种子数据；
- 设计 8 张表：
  - `users`
  - `forces`
  - `hero_roles`
  - `lanes`
  - `champions`
  - `champion_spells`
  - `guides`
  - `favorites`
- 生成 BCrypt 密码哈希用于 SQL 默认账号；
- 生成后端 `SeedData.java` 与 `sql/lol_manager.sql`。

### 人工检查

- 表字段与实体字段一一对应；
- 英雄 CID 唯一，收藏 `(user_id, champion_id)` 唯一；
- 攻略状态、审核人、时间戳字段完整；
- 区域背景、技能图标文件名、难度等业务数据与原型一致。

## 阶段 3：后端骨架与安全认证

### 提示词（摘要）

> 按 controller / service / repository / entity / dto / config / security 分层实现 Spring Boot 后端，并使用 JWT + RBAC。

### AI 输出

- 实体与 Repository；
- `JwtService`、`JwtAuthenticationFilter`、`SecurityConfig`；
- `AuthService` 注册 / 登录，BCrypt 校验；
- 统一异常处理和 JSON 错误结构；
- 公开只读接口 + 登录后写接口 + `ADMIN` 方法级权限。

### 关键设计

- 不使用服务端 Session，采用无状态 JWT；
- Filter 只负责解析 JWT 和写入 `SecurityContext`；
- 业务 Service 通过 `CurrentUserService` 获取当前用户；
- 控制器上的 `@PreAuthorize` 做最后一道权限校验。

## 阶段 4：业务功能实现

### 提示词（摘要）

> 实现英雄组合查询、后端分页、完整 CRUD、CSV 导入导出；实现攻略草稿 → 提交 → 审核工作流、收藏和统计接口。

### AI 输出

- `ChampionService`：JPA Specification 组合筛选、分页、详情、CRUD、CSV 导入导出；
- `GuideService`：状态机与作者 / 管理员权限判断；
- `FavoriteService`、`StatsService`、`MetaService`；
- 对应 Controller 和 DTO。

### 人工检查与修正

- 删除英雄时先检查关联攻略，避免外键异常；
- CSV 导入逐行捕获错误，不因单行失败中断整个文件；
- 攻略只在 `PENDING` 时可审核，驳回必须填写原因；
- 公开攻略列表只展示 `APPROVED`。

## 阶段 5：第一次后端测试与缺陷修复

### 首次运行

```bash
mvn test
```

### 现象

4 个集成测试中 1 个失败：

```text
GET /api/guides?keyword=...
Status expected:<200> but was:<500>
```

### 日志定位

```text
org.springframework.dao.InvalidDataAccessResourceUsageException:
Parameter 1 of function 'lower()' has type 'STRING',
but argument is of type 'java.lang.String' mapped to 'CLOB'
```

### 原因分析

`Guide.content` 使用 `@Lob` 映射为 CLOB，H2 / Hibernate 不支持直接对 CLOB 使用 `lower()` 做模糊搜索。

### 修复

- 攻略关键字搜索改为只匹配 `title` 和关联英雄 `champion.name`；
- 保留标题 / 英雄搜索，避免对正文 CLOB 做数据库函数；
- 重新运行 `mvn test`，4 个测试全部通过。

### 额外发现

- `@Valid` 放在 `List` 字段上产生 Hibernate Validator 弃用警告，改为 `List<@Valid SpellInput>`；
- 重新测试后警告消失。

## 阶段 6：前端实现与构建问题排查

### 提示词（摘要）

> 用 Vue 3 + Vite + Element Plus + Axios + ECharts 实现首页、英雄库、地区、攻略、看板、个人中心、登录和项目报告页，保持原型暗金主题。

### AI 输出

- 路由、登录守卫、Axios 封装、authStore；
- `HeroCard`、`HeroImage`、`HeroDetailDialog`、`HeroFormDialog`、`GuideFormDialog` 等组件；
- 8 个页面视图、响应式样式、ECharts 图表。

### 构建过程问题

1. `pnpm install` 后提示 `Ignored build scripts: esbuild`，退出码非 0；
2. 初次按旧版 pnpm 习惯把 `onlyBuiltDependencies` 放在 `package.json`，pnpm 11 报字段不再读取；
3. 改为 `pnpm-workspace.yaml` 的 `allowBuilds: { esbuild: true }`；
4. 重新安装后 esbuild postinstall 执行成功，`pnpm build` 退出码为 0。

### 开发服务器问题

- `pnpm install` 修改 `package.json` 期间，Vite 的文件监听器监听到临时文件并抛出 `EBUSY`；
- 原因是 Windows 下文件监听与 pnpm 临时目录竞争；
- 安装完成后重新启动 `pnpm dev` 即可；该问题不影响生产构建和最终代码。

## 阶段 7：浏览器自动化验证

### 提示词（摘要）

> 启动前后端，用真实浏览器访问每个页面，检查控制台错误、接口数据、登录、管理员界面、收藏和攻略审核。

### 验证内容

- 首页统计：36 位英雄、6 个地区、6 种定位、平均难度 5.0；
- 英雄库：12 张卡片 / 页，搜索"亚索"返回 1 条；
- 详情弹窗：亚索、5 个技能；
- 地区页：6 张地区卡；
- 攻略页：4 篇已发布攻略；
- 数据看板：4 个 ECharts 画布；
- 管理员登录：显示新增 / 导入 / 导出按钮和审核管理 Tab；
- 浏览器控制台错误：0。

### 工作流验证

1. 管理员在 UI 新增"界面测试英雄" → 搜索可见 → 删除成功；
2. 普通用户 `demo` 创建攻略草稿 → 保存后出现在"我的攻略"；
3. 提交审核 → 状态变为"待审核"；
4. 管理员在"审核管理"通过 → 公共攻略列表可见；
5. 整个流程无控制台、接口或页面异常。

## 阶段 8：MySQL 验证与交付

### 验证内容

- 下载并启动 MySQL 8.0.46，执行 `sql/lol_manager.sql`，确认建库、8 张表、外键、唯一约束和种子数据可导入；
- 核对导入结果：36 位英雄、180 个技能、2 个默认账号、6 篇示例攻略、3 条收藏；
- 使用 MySQL 配置启动后端，验证登录、英雄列表、英雄详情、攻略列表，以及超过 255 个字符的长攻略正文写入；
- 重新运行 `mvn test`，4 个集成测试通过；
- 生成 Docker 配置、文档、实验报告和 Git 提交记录。

### MySQL 验证中发现的映射问题

后端首次连接通过 SQL 脚本导入的 MySQL 库时，Hibernate `ddl-auto=update` 尝试执行：

```text
alter table guides modify column content tinytext not null
```

但 `guides.content` 中已有长文本，MySQL 报：

```text
Data truncation: Data too long for column 'content' at row 1
```

原因是实体字段最初只写了 `@Lob`，Hibernate 7 在 MySQL 下默认映射为 `tinytext`（最大 255 字节），而 SQL 脚本中该列是 `TEXT`，两者不一致。修复为：

```java
@Column(nullable = false, columnDefinition = "TEXT")
private String content;
```

修复后重新运行 `mvn test` 并连接 MySQL 8 启动后端，启动日志中不再出现 `alter table` 异常；通过接口创建并审核了一篇 810 字符的攻略，验证了长文本可正常写入。该问题也补充记录在 `VIBE_CODING.md` 中。

### 交付检查

- [x] 后端 Maven 构建成功
- [x] 后端集成测试通过
- [x] 前端 `pnpm build` 成功
- [x] 浏览器端到端流程通过
- [x] SQL 初始化脚本可导入
- [x] `.gitignore` 过滤构建产物
- [x] README / 接口文档 / 过程文档 / 实验报告
- [x] 分阶段 Git 提交并推送 Gitee
