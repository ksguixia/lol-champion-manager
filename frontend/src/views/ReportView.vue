<template>
  <div class="report">
    <div class="card">
      <h2>一、项目概述</h2>
      <p>
        本项目以“英雄联盟英雄图鉴与攻略管理”为主题，采用前后端分离架构。后端使用 Spring Boot
        4.1.3 + Java 21 + Maven + MySQL 8 + Spring Data JPA + Spring Security + JWT，前端使用
        Vue 3 + Vite + Element Plus + Axios + ECharts。
      </p>
      <p>
        核心业务围绕英雄（Champion）数据管理、用户登录注册、英雄收藏和攻略投稿审核展开，形成
        “注册登录 → 浏览检索英雄 → 收藏/投稿攻略 → 管理员审核 → 攻略公开展示”的完整业务闭环。
      </p>
      <div class="note">
        说明：课程试卷中要求的 Spring Boot 4.1.11 目前在 Maven Central 尚无发布版本，4.1 系列可用的最新版本为
        4.1.3，因此本项目基于 Spring Boot 4.1.3 构建，仍满足 Spring Boot 4.x 的技术要求。
      </div>
    </div>

    <div class="card">
      <h2>二、技术栈与环境</h2>
      <table>
        <tr><th>层次</th><th>选型</th></tr>
        <tr><td>后端语言</td><td>Java 21 (LTS)</td></tr>
        <tr><td>后端框架</td><td>Spring Boot 4.1.3（Spring Web MVC / Spring Security / Spring Data JPA）</td></tr>
        <tr><td>数据库</td><td>MySQL 8（utf8mb4）；测试与演示可使用 H2</td></tr>
        <tr><td>构建工具</td><td>Maven 3.9+，含 Maven Wrapper</td></tr>
        <tr><td>认证鉴权</td><td>JWT（jjwt 0.12.6） + BCrypt + RBAC（ADMIN / USER）</td></tr>
        <tr><td>前端</td><td>Vue 3.5 + Vite 7 + Vue Router 4 + Element Plus 2 + Axios + ECharts 6</td></tr>
        <tr><td>部署</td><td>Docker Compose（MySQL + 后端 + Nginx 前端）</td></tr>
      </table>
    </div>

    <div class="card">
      <h2>三、系统架构</h2>
      <pre><code>浏览器
  │  Vue 3 SPA（Element Plus / Axios / ECharts）
  │  JWT 放于 Authorization: Bearer ...
  ▼
Nginx（生产：静态资源 + /api 反向代理）
  │
  ▼
Spring Boot 4.1.3 后端
  ├── Controller   Auth / Meta / Champion / Guide / Favorite / Stats
  ├── Service      Auth / Champion / Guide / Favorite / Stats / Meta
  ├── Security     JwtAuthenticationFilter + SecurityConfig + CurrentUserService
  ├── Repository   Spring Data JPA（Specification 动态查询、分页）
  └── Entity       User / Force / HeroRole / Lane / Champion / Spell / Guide / Favorite
  │
  ▼
MySQL 8（lol_manager）</code></pre>
      <p>
        前端通过 Vite 开发代理或 Nginx 反向代理访问 <code>/api</code>，后端统一返回 JSON；
        除登录注册与只读接口外，其余接口都需要 JWT，写操作还会在方法级校验管理员角色。
      </p>
    </div>

    <div class="card">
      <h2>四、核心功能</h2>
      <table>
        <tr><th>模块</th><th>说明</th></tr>
        <tr><td>用户体系</td><td>注册、登录、JWT 认证、个人中心、BCrypt 密码加密</td></tr>
        <tr><td>英雄图鉴</td><td>36 位英雄、6 个地区、6 种定位、5 个分路；关键字 + 地区 + 定位 + 分路 + 难度组合筛选</td></tr>
        <tr><td>英雄管理</td><td>管理员新增、编辑、删除英雄；后端分页；CSV 导入导出</td></tr>
        <tr><td>地区档案</td><td>展示地区历史背景、横幅原画、该地区英雄标签</td></tr>
        <tr><td>收藏</td><td>登录用户收藏/取消收藏英雄，个人中心聚合展示</td></tr>
        <tr><td>攻略工作流</td><td>草稿 DRAFT → 待审核 PENDING → 通过 APPROVED / 驳回 REJECTED；作者可修改草稿或已驳回攻略并重新提交</td></tr>
        <tr><td>数据可视化</td><td>ECharts 展示地区分布、定位占比、分路分布、攻略审核状态</td></tr>
        <tr><td>权限控制</td><td>普通用户不能新增/编辑/删除英雄，不能审核攻略；管理员权限由后端接口校验，不是仅隐藏按钮</td></tr>
      </table>
    </div>

    <div class="card">
      <h2>五、数据库表概览</h2>
      <table>
        <tr><th>表名</th><th>作用</th><th>关键关系</th></tr>
        <tr><td>users</td><td>系统用户</td><td>role = ADMIN / USER</td></tr>
        <tr><td>forces</td><td>地区字典</td><td>被 champions 引用</td></tr>
        <tr><td>hero_roles</td><td>英雄定位字典</td><td>被 champions 引用</td></tr>
        <tr><td>lanes</td><td>分路字典</td><td>被 champions 引用</td></tr>
        <tr><td>champions</td><td>英雄主数据</td><td>force_id / role_id / lane_id</td></tr>
        <tr><td>champion_spells</td><td>英雄技能</td><td>champion_id，一对多</td></tr>
        <tr><td>guides</td><td>攻略投稿</td><td>champion_id / author_id / reviewer_id</td></tr>
        <tr><td>favorites</td><td>用户收藏</td><td>user_id + champion_id 唯一</td></tr>
      </table>
    </div>

    <div class="card">
      <h2>六、进阶加分项完成情况</h2>
      <ol>
        <li>RBAC 多角色权限与 JWT 鉴权：登录注册、路由守卫、接口角色校验、防越权。</li>
        <li>高级多条件搜索与后端分页：关键字模糊查询 + 地区/定位/分路/难度组合筛选 + Spring Data 分页。</li>
        <li>CSV 数据导入导出：管理员可导出英雄数据、下载模板、批量导入并返回逐行错误提示。</li>
        <li>ECharts 数据看板：地区、定位、分路、攻略状态四类图表。</li>
        <li>特色业务创新：攻略投稿审核状态机与用户收藏。</li>
        <li>容器化部署：Dockerfile、docker-compose.yml、Nginx 反向代理。</li>
        <li>AI 工程过程档案与自动化测试：RULES.md、prompt-log.md、接口文档、后端集成测试。</li>
      </ol>
    </div>

    <div class="card">
      <h2>七、远程仓库与演示账号</h2>
      <p>
        Gitee 仓库：
        <a class="repo-link" href="https://gitee.com/li-songyu-1/lol-champion-manager" target="_blank" rel="noreferrer">
          https://gitee.com/li-songyu-1/lol-champion-manager
        </a>
      </p>
      <p>管理员：<code>admin / admin123</code>　｜　普通用户：<code>demo / demo123</code></p>
      <p>详细启动步骤、接口说明和开发过程记录见仓库根目录 README.md 与 docs/ 目录。</p>
    </div>
  </div>
</template>

<style scoped>
.repo-link {
  color: var(--gold);
  text-decoration: underline;
}
</style>
