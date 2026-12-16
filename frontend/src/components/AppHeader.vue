<template>
  <header class="topbar">
    <div class="topbar-inner">
      <router-link to="/" class="logo">
        <span class="mark">L</span>
        <span>英雄联盟 · 英雄图鉴</span>
      </router-link>
      <nav class="nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          :class="{ active: isActive(item.path) }"
        >
          {{ item.label }}
        </router-link>
      </nav>
      <div class="topbar-right">
        <template v-if="authStore.isLoggedIn">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-chip">
              <span class="user-avatar">{{ initial }}</span>
              <span>{{ authStore.state.user?.displayName || authStore.state.user?.username }}</span>
              <span class="role-pill" :class="{ admin: authStore.isAdmin }">
                {{ authStore.isAdmin ? '管理员' : '召唤师' }}
              </span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="my-guides">我的攻略</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <button class="btn sm ghost" @click="router.push('/login')">登录</button>
          <button class="btn sm primary" @click="router.push('/register')">注册</button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()

const navItems = [
  { path: '/', label: '首页' },
  { path: '/heroes', label: '英雄库' },
  { path: '/regions', label: '地区档案' },
  { path: '/guides', label: '攻略社区' },
  { path: '/dashboard', label: '数据看板' },
  { path: '/report', label: '项目报告' }
]

const initial = computed(() => {
  const name = authStore.state.user?.displayName || authStore.state.user?.username || '?'
  return name.slice(0, 1).toUpperCase()
})

function isActive(path) {
  return path === '/' ? route.path === '/' : route.path.startsWith(path)
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'my-guides') {
    router.push({ path: '/guides', query: { tab: 'mine' } })
  } else if (command === 'logout') {
    authStore.logout()
    ElMessage.success('已退出登录')
    if (route.meta.requiresAuth) {
      router.push('/')
    }
  }
}
</script>
