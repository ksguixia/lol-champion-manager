<template>
  <div class="app-shell">
    <AppHeader />
    <main class="app-main">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    <footer class="app-footer">
      <span>英雄联盟 · 英雄图鉴</span>
      <span class="footer-dot">◆</span>
      <span>Spring Boot 4.1.3 + Java 21 + MySQL 8 + Vue 3</span>
      <span class="footer-dot">◆</span>
      <a href="https://gitee.com/li-songyu-1/lol-champion-manager" target="_blank" rel="noreferrer">Gitee 仓库</a>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import AppHeader from './components/AppHeader.vue'
import { authStore } from './stores/auth'

onMounted(() => {
  // 使用本地保存的 JWT 向后端确认身份，避免过期令牌造成页面状态不一致
  authStore.refresh()
})
</script>
