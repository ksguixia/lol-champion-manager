# 接口文档

## 1. 约定

- 基础路径：`/api`
- 数据格式：`application/json`；CSV 导入使用 `multipart/form-data`
- 认证方式：请求头 `Authorization: Bearer <JWT>`
- JWT 有效期：默认 24 小时，可通过 `JWT_EXPIRATION_HOURS` 调整
- 角色：`USER`（普通用户）、`ADMIN`（管理员）
- 时间格式：ISO-8601 本地时间，例如 `2026-12-15T15:00:00`
- 分页参数从 0 开始：`page=0&size=12`
- 统一错误结构：

```json
{
  "message": "提示信息",
  "errors": {
    "字段名": "校验错误信息"
  },
  "timestamp": "2026-12-15T15:00:00"
}
```

常见状态码：

| 状态码 | 含义 |
|---|---|
| 200 | 成功 |
| 201 | 创建成功 |
| 204 | 删除成功，无响应体 |
| 400 | 参数错误 / 业务校验失败 |
| 401 | 未登录或登录过期 |
| 403 | 已登录但权限不足 |
| 404 | 资源不存在 |
| 409 | 唯一性冲突 / 状态冲突 / 关联数据阻止删除 |

## 2. 认证 `/api/auth`

### 2.1 注册

`POST /api/auth/register`

请求：

```json
{
  "username": "summoner01",
  "password": "test1234",
  "displayName": "峡谷召唤师",
  "email": "test@example.com"
}
```

字段约束：

- `username`：3-20 位字母、数字、下划线，后端统一转小写
- `password`：6-32 位
- `displayName`：必填，最多 30 个字符
- `email`：可选，格式合法

响应 `201`：

```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 3,
    "username": "summoner01",
    "displayName": "峡谷召唤师",
    "email": "test@example.com",
    "role": "USER",
    "enabled": true,
    "createdAt": "2026-12-15T15:00:00"
  }
}
```

### 2.2 登录

`POST /api/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

响应结构与注册相同。密码错误返回 `401`。

### 2.3 当前用户

`GET /api/auth/me`（需登录）

返回 `UserView`。

## 3. 字典 `/api/meta`

所有接口公开，只读。

### 3.1 地区列表

`GET /api/meta/forces`

```json
[
  {
    "id": 1,
    "name": "德玛西亚",
    "bannerCid": "Garen",
    "lore": "德玛西亚是一个法理至上的强大王国……",
    "heroCount": 6,
    "heroes": [
      { "id": 1, "cid": "Garen", "name": "盖伦" }
    ]
  }
]
```

### 3.2 定位 / 分路

- `GET /api/meta/roles` → `[{ "id": 1, "name": "法师" }, ...]`
- `GET /api/meta/lanes` → `[{ "id": 1, "name": "上单" }, ...]`

## 4. 英雄 `/api/heroes`

### 4.1 组合查询 + 分页

`GET /api/heroes`

Query 参数：

| 参数 | 类型 | 说明 |
|---|---|---|
| `keyword` | string | 模糊匹配英雄名称、称号、CID |
| `forceId` | long | 地区 ID |
| `roleId` | long | 定位 ID |
| `laneId` | long | 分路 ID |
| `minDifficulty` | int | 最小难度（1-10） |
| `maxDifficulty` | int | 最大难度（1-10） |
| `page` | int | 页码，默认 0 |
| `size` | int | 每页条数，默认 12，最大 100 |

响应：

```json
{
  "content": [
    {
      "id": 7,
      "cid": "Yasuo",
      "name": "亚索",
      "title": "疾风剑豪",
      "forceId": 2,
      "forceName": "艾欧尼亚",
      "roleId": 2,
      "roleName": "刺客",
      "laneId": 3,
      "laneName": "中单",
      "difficulty": 7,
      "description": "艾欧尼亚的流浪剑客……"
    }
  ],
  "page": 0,
  "size": 12,
  "totalElements": 36,
  "totalPages": 3,
  "first": true,
  "last": false
}
```

### 4.2 首页精选

`GET /api/heroes/featured?limit=4`

返回 `ChampionSummary` 数组。

### 4.3 英雄详情

`GET /api/heroes/{id}`

返回 `ChampionDetail`，额外包含 `spells` 数组、`createdAt`、`updatedAt`。

```json
{
  "id": 7,
  "cid": "Yasuo",
  "name": "亚索",
  "title": "疾风剑豪",
  "forceId": 2,
  "forceName": "艾欧尼亚",
  "roleId": 2,
  "roleName": "刺客",
  "laneId": 3,
  "laneName": "中单",
  "difficulty": 7,
  "description": "艾欧尼亚的流浪剑客……",
  "spells": [
    {
      "id": 31,
      "key": "被动",
      "name": "浪客之道",
      "file": "Yasuo_Passive",
      "tip": "暴击几率翻倍，移动积攒剑意护盾。"
    }
  ],
  "createdAt": "2026-12-15T15:00:00",
  "updatedAt": "2026-12-15T15:00:00"
}
```

### 4.4 新增英雄

`POST /api/heroes`（ADMIN）

```json
{
  "cid": "Yasuo",
  "name": "亚索",
  "title": "疾风剑豪",
  "forceId": 2,
  "roleId": 2,
  "laneId": 3,
  "difficulty": 7,
  "description": "艾欧尼亚的流浪剑客。"
}
```

- `cid` 可选；留空自动生成 `CUSTOM_时间戳`；只能包含字母、数字、下划线
- `spells` 可选；不传时新英雄自动生成 5 个占位技能
- 返回 `201` + 详情

### 4.5 更新英雄

`PUT /api/heroes/{id}`（ADMIN）

请求体同新增。`spells` 为 null 时保留原技能，传入非空数组时整体替换技能。

### 4.6 删除英雄

`DELETE /api/heroes/{id}`（ADMIN）

- 成功返回 `204`
- 若存在关联攻略，返回 `409` 并提示先处理攻略
- 删除英雄时同步删除其收藏记录

### 4.7 导出 CSV

`GET /api/heroes/export.csv`（ADMIN）

支持与列表一致的筛选参数（不含分页）。响应头：

```text
Content-Type: text/csv;charset=UTF-8
Content-Disposition: attachment; filename*=UTF-8''champions.csv
```

文件带 UTF-8 BOM，表头为 `cid,name,title,force,role,lane,difficulty,description`。

### 4.8 导入 CSV

`POST /api/heroes/import`（ADMIN）

`multipart/form-data`，字段名 `file`，文件扩展名 `.csv`，上限 2MB。

```bash
curl -X POST http://localhost:8080/api/heroes/import \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -F "file=@champions.csv"
```

响应：

```json
{
  "imported": 2,
  "updated": 1,
  "errors": [
    "第 4 行：难度必须为 1-10 的整数"
  ]
}
```

## 5. 攻略 `/api/guides`

### 5.1 攻略列表

`GET /api/guides`

Query：`keyword`、`status`、`championId`、`page`、`size`。

权限与过滤规则：

- 匿名 / 普通用户：只返回 `APPROVED`，传入的 `status` 会被忽略；
- 管理员：传入 `status` 时按状态过滤，不传时返回全部状态；
- `keyword` 匹配标题、关联英雄名称。

### 5.2 我的攻略

`GET /api/guides/mine`（登录）

Query：`keyword`、`status`、`championId`、`page`、`size`。只返回当前登录用户自己的攻略。

### 5.3 攻略详情

`GET /api/guides/{id}`

- 已发布攻略：公开可读；
- 草稿 / 待审核 / 已驳回：仅作者和管理员可读；
- 未登录读未发布攻略返回 `401`，其他用户返回 `403`。

### 5.4 创建攻略草稿

`POST /api/guides`（登录）

```json
{
  "championId": 1,
  "title": "上单盖伦对线细节",
  "content": "对线期优先用 Q 接近后接 E 消耗……"
}
```

响应 `201`，状态为 `DRAFT`。

### 5.5 编辑攻略

`PUT /api/guides/{id}`（作者本人或 ADMIN）

仅 `DRAFT` / `REJECTED` 状态可编辑，否则返回 `409`。

### 5.6 提交审核

`POST /api/guides/{id}/submit`（作者本人）

`DRAFT` / `REJECTED` → `PENDING`，清空驳回原因、审核人和审核时间。

### 5.7 审核

`POST /api/guides/{id}/review`（ADMIN）

通过：

```json
{ "approved": true }
```

驳回：

```json
{ "approved": false, "reason": "内容需要补充技能连招细节" }
```

- 只有 `PENDING` 状态可以审核
- 驳回必须填写 `reason`
- 响应返回最新攻略数据

### 5.8 删除攻略

`DELETE /api/guides/{id}`

- 作者只能删除 `DRAFT` / `REJECTED` 状态
- 管理员可以删除任意状态
- 成功返回 `204`

## 6. 收藏 `/api/favorites`（均需登录）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/favorites` | 收藏的英雄摘要列表 |
| GET | `/api/favorites/ids` | 收藏的英雄 ID 数组 |
| POST | `/api/favorites/{championId}` | 添加收藏（幂等） |
| DELETE | `/api/favorites/{championId}` | 取消收藏 |

## 7. 统计 `/api/stats`

`GET /api/stats/overview`

```json
{
  "totalChampions": 36,
  "forceCount": 6,
  "roleCount": 6,
  "laneCount": 5,
  "avgDifficulty": 5.0,
  "totalUsers": 2,
  "totalGuides": 6,
  "approvedGuides": 4,
  "pendingGuides": 1,
  "heroesByForce": [
    { "name": "德玛西亚", "count": 6 }
  ],
  "heroesByRole": [
    { "name": "战士", "count": 12 }
  ],
  "heroesByLane": [
    { "name": "上单", "count": 11 }
  ],
  "guideStatus": [
    { "name": "DRAFT", "count": 1 },
    { "name": "PENDING", "count": 1 },
    { "name": "APPROVED", "count": 4 },
    { "name": "REJECTED", "count": 0 }
  ]
}
```
