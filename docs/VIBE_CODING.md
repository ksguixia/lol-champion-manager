# Vibe Coding 工程过程档案

## 1. 开发方式

本项目使用“本人主导设计 + AI 辅助实现 + 自动化验证”的 Vibe Coding 方式完成：

1. **先读材料**：阅读课程试卷与原始原型 HTML，梳理硬性要求和已有素材；
2. **先定规则**：在 `RULES.md` 中固定架构、安全、编码、测试和提交约束；
3. **先做可验证的闭环**：优先完成注册登录、英雄查询、攻略审核等核心流程；
4. **用测试和真实浏览器验证**：不把“代码生成完成”当作“功能完成”；
5. **保留真实过程**：记录版本核对、编译错误、测试失败和修复，不伪造结果。

## 2. 从原型到完整系统

原始文件 `lol-hero-gallery-v3.html` 是一个单文件前端原型：

- 36 位英雄、6 个地区、180 个技能直接写在 JS 中；
- 登记与修改保存在 `localStorage`；
- 有一个未连接的“实验报告”页面；
- 没有注册、没有数据库、没有真实后端和权限校验。

本项目保留原型的主题、数据、暗金视觉和交互体验，同时补齐：

| 原型 | 本项目 |
|---|---|
| localStorage 英雄列表 | MySQL 8 + Spring Data JPA |
| 前端静态筛选 | 后端 Specification 组合查询 |
| 前端数组分页 | Spring Data 后端分页 |
| 前端假登录 | 注册 + BCrypt + JWT + RBAC |
| 浏览器本地 CRUD | RESTful 接口 + 管理员权限 |
| 没有审核流程 | 攻略 DRAFT → PENDING → APPROVED / REJECTED |
| 没有数据统计 | ECharts 数据看板 |
| 单 HTML 文件 | backend/ + frontend/ + sql/ 工程结构 |

## 3. 关键架构决策

### 3.1 为什么使用 DTO 而不是直接返回 Entity

- 避免 User.password 等敏感字段被序列化；
- 避免 Champion → Force / ChampionSpell 的延迟加载和循环引用问题；
- 让接口结构稳定，不受实体字段调整影响；
- 与前端固定字段对齐，便于课程演示和接口文档。

### 3.2 为什么选择 JWT 并保持无状态

- 前后端分离场景不需要服务端 Session；
- 前端 Axios 统一携带 `Authorization: Bearer`；
- 后端每次请求解析 Token，写入 Spring Security Context；
- `@PreAuthorize` 在控制器方法上做角色与登录校验。

### 3.3 为什么用 Specification 做组合搜索

英雄筛选有 5 个可选条件：关键字、地区、定位、分路、难度区间。使用 JPA `Specification` 可以动态组合 `AND` 条件，同时保持分页由数据库完成，不需要写大量重载方法或拼接 SQL 字符串。

### 3.4 为什么攻略使用状态机

简单的“管理员直接改攻略”无法体现典型业务主流程。本项目让攻略经历：

```text
DRAFT → PENDING → APPROVED
                 ↘ REJECTED →（修改后）→ PENDING
```

这样既可以演示普通用户投稿，也可以演示管理员审核、驳回、作者修改和重新提交，符合试卷中“信息发布 → 状态流转 / 审核 → 业务查询管理”的要求。

### 3.5 为什么提供 H2 测试配置

- 自动化测试不依赖本机 MySQL，可在任何机器运行；
- 快速验证 Controller → Service → Repository → 数据库全链路；
- MySQL 仍是正式运行环境，H2 仅用于测试和临时演示。

## 4. 实际调试过程

### 4.1 Spring Boot 版本冲突

试卷要求 4.1.11，但 Maven Central 实际不存在该版本。AI 先查询 metadata，再决定使用 4.1.3，避免“版本写出来但构建失败”。这个判断没有降低技术要求，而是确保项目能运行。

### 4.2 CLOB 模糊搜索失败

第一次 `mvn test` 时，攻略搜索返回 500：

```text
Parameter 1 of function 'lower()' has type 'STRING',
but argument is of type 'java.lang.String' mapped to 'CLOB'
```

定位过程：

1. 查看 Spring Boot 测试输出，确认是 `GET /api/guides` 的搜索；
2. 查看 `GuideService` 的 Specification，发现对 `content` 用了 `lower()`；
3. 查看实体，`content` 是 `@Lob`，映射为 CLOB；
4. H2 / Hibernate 7 不允许对 CLOB 直接调用 `lower()`。

最终修复：关键字只搜索标题和关联英雄名称，不再对攻略正文做 SQL 模糊查询。修复后 4 个集成测试全部通过。

### 4.3 pnpm 11 构建脚本策略

pnpm 11 默认阻止依赖执行 postinstall，导致 `esbuild` 二进制准备不完整；同时 pnpm 11 不再读取 `package.json` 中的 `pnpm` 字段。最终使用：

```yaml
# frontend/pnpm-workspace.yaml
allowBuilds:
  esbuild: true
```

重新安装后构建成功。这个问题说明不能照搬旧版工具链经验，必须根据实际报错调整。

### 4.4 前端运行时排查

使用 Edge + Playwright 打开真实页面，监听控制台和网络错误。首轮发现：

- 登录按钮选择器在页面头部和表单中各有一个，自动化脚本需要明确选择表单按钮；
- 前端路由、Element Plus、ECharts 和数据加载没有运行时错误；
- 原型的 Data Dragon 图片正常加载，加载失败时有占位图兜底。

第二轮覆盖管理员 CRUD 和普通用户攻略工作流，全部通过。

### 4.5 MySQL 8 表结构映射问题

在真实 MySQL 8.0.46 上执行初始化 SQL 并启动后端时，Hibernate `ddl-auto=update` 试图把 `guides.content` 从 `TEXT` 改成 `tinytext`，报表结构校验失败：

```text
alter table guides modify column content tinytext not null
Data truncation: Data too long for column 'content' at row 1
```

原因是 `Guide.content` 只用 `@Lob` 标注，Hibernate 7 在 MySQL 下默认把该字段映射为 `tinytext`，而 SQL 脚本设计为 `TEXT`，两边不一致。修复方式是显式指定：

```java
@Column(nullable = false, columnDefinition = "TEXT")
private String content;
```

修复后重新执行 `mvn test`，并连接 MySQL 8 启动后端，日志无 `alter table` 异常；通过接口创建了一篇 810 个字符的测试攻略并完成提交、审核，验证 MySQL `TEXT` 可正常保存长文本。这体现了“H2 测试通过”和“真实 MySQL 可运行”之间仍可能存在差异，必须做真实数据库验证。

## 5. 验证证据

### 5.1 后端测试

```bash
mvn test
```

结果：

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

测试覆盖：

- 公开数据与分页；
- 注册登录和权限；
- 英雄 CRUD 和 CSV；
- 攻略状态机；
- 收藏。

### 5.2 前端构建

```bash
pnpm build
```

结果：`vite v7.3.8 building client environment for production`，构建成功。

### 5.3 浏览器自动化

验证页面：

- `/` 首页；
- `/heroes` 英雄库；
- `/regions` 地区档案；
- `/guides` 攻略社区；
- `/dashboard` 数据看板；
- `/report` 项目报告；
- `/login`、`/profile`；
- 管理员英雄 CRUD、普通用户攻略投稿 / 管理员审核。

结果：搜索、筛选、详情、登录、CRUD、攻略状态流转均正常，控制台错误 0。

## 6. 人工把控点

以下内容由开发者在 AI 输出基础上进行检查和确认：

1. 业务主线是否真的能从页面点击走通；
2. 角色权限是否由后端校验，而不是仅仅隐藏按钮；
3. SQL 初始化脚本和 Java 实体字段是否一致；
4. 攻略状态转换是否覆盖驳回和重新提交；
5. 删除英雄时是否会破坏外键；
6. 测试、构建、浏览器回归是否实际执行并得到通过结果；
7. 远程仓库是否保留分阶段提交，而不是一次性上传。

## 7. 交付清单

- 源码：`backend/`、`frontend/`
- 数据库脚本：`sql/lol_manager.sql`
- 运行说明：`README.md`
- 接口文档：`docs/API.md`
- AI 过程档案：`RULES.md`、`docs/prompt-log.md`、本文件
- 部署配置：`docker-compose.yml`、`backend/Dockerfile`、`frontend/Dockerfile`、`frontend/nginx.conf`
- 实验报告：`docs/实验报告.docx`、`docs/实验报告.md`
- 运行截图：`docs/screenshots/`
