# 英雄联盟英雄图鉴与攻略管理系统

《JavaEE企业级开发》期末考查课程项目，采用 **Spring Boot 4.1.3 + Java 21 + MySQL 8 + Maven** 后端与 **Vue 3 + Vite + Element Plus + Axios + ECharts** 前端的前后端分离架构。

> 姓名：李松屿  
> Gitee 远程仓库：<https://gitee.com/li-songyu-1/lol-champion-manager>  
> 演示地址（本地）：前端 <http://localhost:5173>，后端 <http://localhost:8080>

## 1. 项目简介

本项目以“英雄联盟英雄图鉴”为主题，围绕英雄（Champion）主数据、用户账号和英雄攻略构建完整业务闭环：

> 注册 / 登录 → 浏览与组合检索英雄 → 查看英雄详情与技能 → 收藏英雄 → 投稿攻略 → 管理员审核 → 攻略发布到社区

项目不只是静态页面：英雄、用户、攻略、收藏数据全部持久化到 MySQL 8，前端通过 RESTful JSON 接口与后端交互，图片资源来自 Riot 官方 Data Dragon。

### 亮点功能

- **JWT + RBAC 鉴权**：注册、登录、密码 BCrypt 加密；`USER` / `ADMIN` 两种角色；后端接口方法级权限校验，非管理员无法新增、编辑、删除英雄或审核攻略。
- **多条件组合查询 + 后端分页**：英雄名称 / 称号 / CID 模糊查询，地区、定位、分路、难度区间组合筛选，Spring Data JPA 分页。
- **英雄完整 CRUD**：管理员新增、查询、编辑、删除英雄，英雄关联 5 个技能；删除时校验关联攻略，避免破坏外键。
- **攻略审核工作流**：`DRAFT（草稿）→ PENDING（待审核）→ APPROVED（已发布） / REJECTED（已驳回）`；作者可修改草稿或已驳回攻略并重新提交。
- **收藏与个人中心**：登录用户收藏 / 取消收藏英雄，在个人中心聚合展示收藏和近期投稿。
- **CSV 导入导出**：管理员可导出英雄数据、下载模板、批量导入；导入逐行校验，返回新增 / 更新数量和错误详情。
- **ECharts 数据看板**：地区英雄分布、定位占比、分路分布、攻略审核状态四类图表。
- **Docker Compose 一键部署**：MySQL 8 + 后端 + Nginx 前端。
- **自动化测试与工程过程文档**：后端集成测试覆盖认证、权限、CRUD、分页、CSV、攻略工作流、收藏；另有 `RULES.md`、`docs/prompt-log.md`、`docs/API.md` 等 Vibe Coding 过程材料。

## 2. 技术栈

| 类别 | 选型 |
|---|---|
| 后端语言 | Java 21 (LTS) |
| 后端框架 | Spring Boot 4.1.3（Web MVC / Data JPA / Validation / Security） |
| ORM | Spring Data JPA + Hibernate 7 |
| 数据库 | MySQL 8（utf8mb4）；测试/演示可用 H2 |
| 认证 | JWT（jjwt 0.12.6）+ BCrypt |
| 构建工具 | Maven 3.9+，含 Maven Wrapper |
| 前端 | Vue 3.5 + Vite 7 + Vue Router 4 + Element Plus 2 + Axios 1 + ECharts 6 |
| 包管理 | pnpm 11 |
| 部署 | Docker / Docker Compose / Nginx |
| 测试 | Spring Boot Test + MockMvc + H2 |

> **关于 Spring Boot 版本**：课程试卷中写的是 Spring Boot 4.1.11，但 Maven Central 目前没有发布 4.1.11（4.1 系列最新为 4.1.3）。为保证工程可真实构建、启动和演示，本项目使用 **4.1.3**，满足“Spring Boot 4.x”的技术要求。

## 3. 系统架构

```text
浏览器
  │  Vue 3 SPA（Element Plus / Axios / ECharts）
  │  Authorization: Bearer <JWT>
  ▼
Vite Dev Server（开发） / Nginx（生产）
  │  /api 反向代理
  ▼
Spring Boot 4.1.3 后端
  ├── controller   Auth / Meta / Champion / Guide / Favorite / Stats
  ├── service      Auth / Champion / Guide / Favorite / Stats / Meta
  ├── security     JwtAuthenticationFilter / SecurityConfig / CurrentUserService
  ├── repository   Spring Data JPA（Specification + 分页）
  ├── entity       User / Force / HeroRole / Lane / Champion / ChampionSpell / Guide / Favorite
  ├── dto          Request / Response / PageResponse
  ├── config       DataInitializer / SecurityConfig
  └── exception    ApiException / GlobalExceptionHandler
  │
  ▼
MySQL 8（lol_manager）
```

## 4. 目录结构

```text
lol-champion-manager/
├── backend/                                  # Spring Boot 后端
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd / .mvn/wrapper
│   ├── Dockerfile
│   └── src
│       ├── main/java/com/example/lol
│       │   ├── LolApplication.java
│       │   ├── config/       DataInitializer / SeedData / SecurityConfig
│       │   ├── controller/   Auth / Meta / Champion / Guide / Favorite / Stats
│       │   ├── entity/       User / Force / HeroRole / Lane / Champion / ChampionSpell / Guide / Favorite
│       │   ├── repository/   Spring Data JPA 接口
│       │   ├── service/      业务服务层
│       │   ├── dto/          请求 / 响应 DTO
│       │   ├── security/     JWT、认证过滤器、当前用户
│       │   └── exception/    全局异常处理
│       ├── main/resources/   application.yml / application-h2.yml
│       └── test/             后端集成测试
├── frontend/                                 # Vue 3 前端
│   ├── package.json / pnpm-lock.yaml / pnpm-workspace.yaml
│   ├── vite.config.js / index.html / Dockerfile / nginx.conf
│   └── src
│       ├── api/               Axios 与接口封装
│       ├── components/        AppHeader / HeroCard / HeroDetailDialog / HeroFormDialog 等
│       ├── router/            路由与登录守卫
│       ├── stores/            authStore
│       ├── styles/            LoL 暗金主题样式
│       ├── utils/             Data Dragon URL、状态与时间格式化
│       └── views/             首页 / 英雄库 / 地区 / 攻略 / 数据看板 / 个人中心 / 项目报告 / 登录
├── sql/
│   └── lol_manager.sql                       # MySQL 8 初始化脚本（建库建表 + 种子数据）
├── docs/
│   ├── API.md                                # 接口文档
│   ├── prompt-log.md                         # AI 协作提示词与调试记录
│   ├── VIBE_CODING.md                        # Vibe Coding 工程过程档案
│   ├── architecture.md                       # 架构与模块设计说明
│   ├── 答辩准备.md                            # 答辩问答准备
│   ├── 实验报告.md                            # 纸质实验报告正文（可打印）
│   ├── 实验报告.docx                          # Word 版实验报告
│   ├── 实验报告.pdf                           # PDF 预览版（封面 + 正文 5 页）
│   └── screenshots/                          # 运行截图、架构图、Git 日志截图
├── docker-compose.yml
├── RULES.md
├── .gitignore
└── README.md
```

## 5. 快速开始

### 5.1 环境要求

- JDK 21（验证环境：Microsoft OpenJDK 21.0.9）
- Maven 3.9+（项目已带 Maven Wrapper，可不再单独安装）
- MySQL 8.0+（验证环境：MySQL 8.0.46）
- Node.js 20+、pnpm 10+（验证环境：Node 24.22 / pnpm 11.28）
- 现代浏览器（Chrome / Edge）

### 5.2 初始化数据库

**方式 A：导入 SQL 脚本（推荐，一步完成建库、建表和种子数据）**

```bash
mysql -u root -p < sql/lol_manager.sql
```

脚本会创建 `lol_manager` 数据库、8 张表，并写入 6 个地区、6 个定位、5 个分路、36 位英雄、180 个技能、2 个默认账号、6 篇示例攻略和 3 条收藏。

**方式 B：只建空库，由后端自动建表并初始化种子数据**

```sql
CREATE DATABASE lol_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

后端首次启动时 `ddl-auto=update` 会自动建表，`DataInitializer` 在空库时写入种子数据。

### 5.3 启动后端

默认连接本机 `localhost:3306/lol_manager`，账号 `root`，密码 `123456`。若本机不同，可通过环境变量覆盖：

```bash
# Windows PowerShell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的密码"
$env:JWT_SECRET="至少32字节的随机字符串"

# macOS / Linux
export DB_USERNAME=root
export DB_PASSWORD=你的密码
export JWT_SECRET=至少32字节的随机字符串
```

启动：

```bash
cd backend

# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

后端启动在 <http://localhost:8080>。

> **没有 MySQL 时的临时演示**：项目也提供了 H2 内存库配置，可直接运行：
> `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2`（macOS/Linux 使用 `./mvnw`）。
> H2 模式仅用于本地演示，正式验收请使用 MySQL 8。

### 5.4 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

前端启动在 <http://localhost:5173>，Vite 会把 `/api` 代理到后端 8080 端口。

### 5.5 默认测试账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 英雄 CRUD、CSV 导入导出、攻略审核 |
| 普通用户 | `demo` | `demo123` | 浏览、收藏、投稿攻略 |

> 密码在数据库和接口中均使用 BCrypt 存储，不保存明文。

## 6. 功能与验收点

### 6.1 英雄库与筛选

- 公开接口 `GET /api/heroes` 支持：`keyword`、`forceId`、`roleId`、`laneId`、`minDifficulty`、`maxDifficulty`、`page`、`size`。
- 前端每页 12 条，筛选条件变化后回到第 1 页；分页由后端完成，不是前端假分页。
- 点击卡片打开详情弹窗：原画、称号、地区、定位、分路、简介、难度条、5 个技能及技能说明。

### 6.2 攻略审核状态机

```text
创建 ──► DRAFT ──提交──► PENDING ──通过──► APPROVED ──公开展示
              ▲              │
              │              └──驳回──► REJECTED
              └──────── 作者修改后重新提交 ◄──┘
```

- 作者只能编辑 / 提交自己的草稿或已驳回攻略。
- 管理员只能审核 `PENDING` 状态的攻略。
- 审核通过后公开接口才可见；未发布攻略仅作者本人和管理员可查看。

### 6.3 CSV 导入导出

导出文件为 UTF-8 with BOM，可在 Excel 中直接打开。表头固定为：

```csv
cid,name,title,force,role,lane,difficulty,description
Yasuo,亚索,疾风剑豪,艾欧尼亚,刺客,中单,7,艾欧尼亚的流浪剑客
```

- `cid` 可留空，后端自动生成 `CUSTOM_时间戳`。
- 同名 `cid` 会更新已有英雄；`name`、`force`、`role`、`lane`、`difficulty` 必须合法。
- 单行错误不会中断整个文件，接口会返回逐行错误列表。
- 导入文件上限 2MB，仅接受 `.csv`。

## 7. Docker Compose 一键部署

```bash
docker compose up -d --build
```

启动后：

- 前端：<http://localhost:8080>
- 后端 API：<http://localhost:8081>
- MySQL：`localhost:3307`，root 密码 `lol123456`

Compose 会依次启动 MySQL（自动执行 `sql/lol_manager.sql`）、Spring Boot 后端、Nginx 前端。停止：

```bash
docker compose down
```

清空数据卷：`docker compose down -v`。

## 8. 接口文档

完整接口说明见 [docs/API.md](docs/API.md)。核心接口：

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/auth/register` | 公开 | 注册并返回 JWT |
| POST | `/api/auth/login` | 公开 | 登录并返回 JWT |
| GET | `/api/auth/me` | 登录 | 当前用户 |
| GET | `/api/heroes` | 公开 | 英雄组合查询 + 后端分页 |
| GET | `/api/heroes/{id}` | 公开 | 英雄详情（含技能） |
| POST/PUT/DELETE | `/api/heroes`、`/api/heroes/{id}` | ADMIN | 英雄 CRUD |
| GET | `/api/heroes/export.csv` | ADMIN | 导出 CSV |
| POST | `/api/heroes/import` | ADMIN | 导入 CSV |
| GET | `/api/guides` | 公开 | 已发布攻略 |
| GET | `/api/guides/mine` | 登录 | 我的攻略 |
| POST | `/api/guides` | 登录 | 创建草稿 |
| POST | `/api/guides/{id}/submit` | 作者 | 提交审核 |
| POST | `/api/guides/{id}/review` | ADMIN | 通过 / 驳回 |
| GET/POST/DELETE | `/api/favorites/**` | 登录 | 收藏 |
| GET | `/api/stats/overview` | 公开 | 看板统计 |

统一错误响应：

```json
{
  "message": "参数校验失败",
  "errors": {
    "name": "英雄名称不能为空"
  },
  "timestamp": "2026-12-15T15:00:00"
}
```

## 9. 测试

后端集成测试位于 `backend/src/test/java/com/example/lol/BackendIntegrationTest.java`，使用 H2 + MockMvc，覆盖：

1. 公开接口、种子数据、组合查询、分页和详情；
2. 注册、登录、JWT 身份识别、普通用户越权访问管理员接口被拒绝；
3. 管理员英雄新增、更新、删除、CSV 导出、CSV 导入；
4. 攻略创建 → 提交 → 驳回 → 重新提交 → 通过 → 公开查询；
5. 收藏添加、查询、取消。

运行：

```bash
cd backend
mvnw.cmd test          # Windows
./mvnw test            # macOS / Linux
```

前端生产构建：

```bash
cd frontend
pnpm build
```

验证结果：后端 4 个集成测试全部通过，前端 `vite build` 成功，浏览器自动化覆盖首页、英雄库、详情、地区、攻略、看板、登录、个人中心和管理员操作；`sql/lol_manager.sql` 已在 MySQL 8.0.46 实际导入，后端连接 MySQL 启动、登录、英雄查询、攻略长文本写入均验证通过。

## 10. 运行截图

![首页](docs/screenshots/01-home.png)

![英雄库](docs/screenshots/02-heroes.png)

![英雄详情](docs/screenshots/03-detail.png)

![攻略社区](docs/screenshots/05-guides.png)

![数据看板](docs/screenshots/06-dashboard.png)

更多截图（地区档案、管理员界面、个人中心、架构图、Git 日志）见 [docs/screenshots](docs/screenshots)。

## 11. 进阶加分项对照

| 序号 | 加分方向 | 本项目实现 |
|---|---|---|
| 1 | RBAC 多角色权限与安全鉴权 | JWT + BCrypt + 路由守卫 + `@PreAuthorize` 接口级别校验 |
| 2 | 高级多条件搜索与后端分页 | 5 维条件 + 后端 `Specification` 分页 |
| 3 | 文件上传 / 数据导入导出 | 英雄 CSV 导入（含逐行错误）+ 导出 + 模板下载 |
| 4 | 数据可视化统计看板 | ECharts 四类图表 + 统计卡片 |
| 5 | 特色业务创新 | 攻略审核状态机、收藏、个人中心 |
| 6 | 容器化部署 | Dockerfile + docker-compose + Nginx |
| 7 | AI 工程过程档案 / 自动化测试 | `RULES.md`、`prompt-log.md`、`VIBE_CODING.md`、集成测试 |

## 12. 开发过程与 Git

项目使用 Git 分阶段提交，建议提交主题（远端 `main` 分支可见真实本地提交记录）：

1. `chore: 初始化前后端分离工程与基础文档`
2. `feat(backend): 建立数据模型与 MySQL 初始化脚本`
3. `feat(security): 实现 JWT 登录注册与 RBAC 权限控制`
4. `feat(hero): 实现英雄组合查询、分页、CRUD 与 CSV 导入导出`
5. `feat(guide): 实现攻略审核工作流、收藏与统计看板接口`
6. `feat(frontend): 搭建 Vue 3 主题布局与英雄图鉴页面`
7. `feat(frontend): 完成攻略社区、个人中心与 ECharts 看板`
8. `test: 补充后端集成测试与关键缺陷修复`
9. `docs: 完善部署、接口与 Vibe Coding 过程文档`

查看提交日志：

```bash
git log --oneline --decorate --graph
```

Git 日志截图见 `docs/screenshots/09-git-log.png`。

## 13. 开发与 AI 协作说明

本项目按照 Vibe Coding 方式开发：由本人主导需求、数据、界面与业务设计，AI 辅助生成代码、排查错误和编写测试，并保留设计规则与提示词记录。过程文档：

- [RULES.md](RULES.md)：AI 协作与工程约束；
- [docs/prompt-log.md](docs/prompt-log.md)：分阶段提示词、AI 输出和人工修正记录；
- [docs/VIBE_CODING.md](docs/VIBE_CODING.md)：架构决策、调试过程和验收证据；
- [docs/architecture.md](docs/architecture.md)：模块职责和核心流程；
- [docs/答辩准备.md](docs/答辩准备.md)：答辩常见问题与回答要点；
- [docs/实验报告.md](docs/实验报告.md) / [docs/实验报告.docx](docs/实验报告.docx) / [docs/实验报告.pdf](docs/实验报告.pdf)：纸质实验报告内容。

## 14. 注意事项

- 英雄资料、原画、头像与技能图标来自 Riot Games Data Dragon，仅用于课程学习，版权归 Riot Games 所有。
- 默认数据库密码、JWT 密钥仅为本地课程演示配置，实际部署请修改。
- 项目根目录已配置 `.gitignore`，排除 `target/`、`node_modules/`、`dist/`、IDE 文件、日志和 `.env`。
- Gitee 仓库若仍为私有，请在答辩前在仓库设置中向任课教师开放只读权限，或按平台要求转为公开仓库。
