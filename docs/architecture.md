# 架构与模块设计

## 1. 分层架构

```mermaid
flowchart LR
    B[Browser / Vue 3 SPA] -->|Axios JSON + JWT| N[Vite Proxy / Nginx]
    N -->|/api| C[Spring Boot Controllers]
    C --> S[Services / Transactions / Authorization]
    S --> R[Spring Data JPA Repositories]
    R --> DB[(MySQL 8)]
    C --> SEC[JWT Filter + SecurityConfig]
    S --> DTO[DTO Mapping]
```

### Controller

- 只负责解析请求参数、触发校验、调用 Service、返回统一结构。
- 公开接口：认证、字典、英雄只读、已发布攻略、统计。
- 写接口：通过 `@PreAuthorize` 或登录状态限制。

### Service

- `AuthService`：注册、登录、当前用户、BCrypt、JWT 签发；
- `ChampionService`：英雄查询 / CRUD / CSV / 关联校验；
- `GuideService`：攻略状态机和访问控制；
- `FavoriteService`：用户收藏；
- `StatsService`：看板聚合；
- `MetaService`：地区、定位、分路字典。

### Repository

- `ChampionRepository` 继承 `JpaRepository` + `JpaSpecificationExecutor`；
- `GuideRepository` 继承 `JpaRepository` + `JpaSpecificationExecutor`；
- 其余为常规 JPA Repository。

### Entity

```mermaid
erDiagram
    USERS ||--o{ GUIDES : writes
    USERS ||--o{ FAVORITES : owns
    USERS ||--o{ GUIDES : reviews
    FORCES ||--o{ CHAMPIONS : contains
    HERO_ROLES ||--o{ CHAMPIONS : classifies
    LANES ||--o{ CHAMPIONS : recommends
    CHAMPIONS ||--o{ CHAMPION_SPELLS : has
    CHAMPIONS ||--o{ GUIDES : tagged
    CHAMPIONS ||--o{ FAVORITES : collected
```

## 2. 认证流程

```mermaid
sequenceDiagram
    participant U as User/Browser
    participant F as Vue Axios
    participant A as AuthController/Service
    participant D as UserRepository
    participant J as JwtService
    U->>F: 输入用户名密码
    F->>A: POST /api/auth/login
    A->>D: findByUsernameIgnoreCase
    A->>A: BCrypt matches
    A->>J: generateToken(username, role)
    A-->>F: token + user
    F->>F: localStorage 保存 token
    F->>A: 后续请求 Authorization: Bearer token
    A->>A: JwtFilter 解析并写入 SecurityContext
```

## 3. 攻略审核状态机

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 用户创建
    DRAFT --> PENDING: 作者提交
    PENDING --> APPROVED: 管理员通过
    PENDING --> REJECTED: 管理员驳回
    REJECTED --> PENDING: 作者修改后提交
    DRAFT --> DRAFT: 作者编辑
    REJECTED --> REJECTED: 作者编辑
    APPROVED --> [*]
```

权限规则：

| 操作 | 作者 | 其他登录用户 | 管理员 | 匿名 |
|---|---|---|---|---|
| 创建草稿 | ✓ | ✓ | ✓ | ✗ |
| 编辑自己的草稿/驳回 | ✓ | ✗ | ✓ | ✗ |
| 提交自己的攻略 | ✓ | ✗ | ✗ | ✗ |
| 查看未发布攻略 | ✓ | ✗ | ✓ | ✗ |
| 审核 | ✗ | ✗ | ✓ | ✗ |
| 查看已发布攻略 | ✓ | ✓ | ✓ | ✓ |

## 4. 英雄组合查询

`GET /api/heroes` 的查询条件全部由 `Specification<Champion>` 动态拼接：

```text
keyword → name / title / cid LIKE
forceId → force.id =
roleId  → role.id =
laneId  → lane.id =
minDifficulty / maxDifficulty → difficulty >= / <=
```

排序固定为 `id ASC`，分页由 `PageRequest.of(page, size)` 完成。前端只展示接口返回的当前页数据，避免“假分页”。

## 5. CSV 导入导出

- 导出：按当前筛选条件查询，输出 UTF-8 BOM CSV；
- 导入：使用 `MultipartFile` 接收 `.csv`，逐行解析，支持双引号转义；
- 每行先校验名称、地区、定位、分路、难度，再执行新增或更新；
- 单行业务错误收集到 `errors`，不中断后续行；
- 扩展名、大小、空文件均有错误提示。

## 6. 前端路由与状态

| 路径 | 页面 | 访问要求 |
|---|---|---|
| `/` | 首页 | 公开 |
| `/heroes` | 英雄库 | 公开；管理员显示管理按钮 |
| `/regions` | 地区档案 | 公开 |
| `/guides` | 攻略社区 | 公开；登录后出现"我的攻略"；管理员出现"审核管理" |
| `/dashboard` | 数据看板 | 公开 |
| `/report` | 项目报告 | 公开 |
| `/profile` | 个人中心 | 登录 |
| `/login`、`/register` | 登录 / 注册 | 未登录；已登录会被守卫重定向 |

`authStore` 维护 `token` 和 `user`，Axios 拦截器自动携带 Token；收到 401 时清理本地登录态并跳转登录页。
