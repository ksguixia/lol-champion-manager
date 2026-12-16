import { createRouter, createWebHistory } from 'vue-router'
import { authStore } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { title: '首页' } },
  { path: '/heroes', name: 'heroes', component: () => import('../views/HeroesView.vue'), meta: { title: '英雄库' } },
  { path: '/regions', name: 'regions', component: () => import('../views/RegionsView.vue'), meta: { title: '地区档案' } },
  { path: '/guides', name: 'guides', component: () => import('../views/GuidesView.vue'), meta: { title: '攻略社区' } },
  { path: '/dashboard', name: 'dashboard', component: () => import('../views/DashboardView.vue'), meta: { title: '数据看板' } },
  { path: '/report', name: 'report', component: () => import('../views/ReportView.vue'), meta: { title: '项目报告' } },
  { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { title: '个人中心', requiresAuth: true } },
  { path: '/login', name: 'login', component: () => import('../views/AuthView.vue'), meta: { title: '登录', guestOnly: true } },
  { path: '/register', name: 'register', component: () => import('../views/AuthView.vue'), meta: { title: '注册', guestOnly: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0, behavior: 'smooth' }
  }
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && authStore.isLoggedIn) {
    return { name: 'home' }
  }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '英雄图鉴'} · 英雄联盟英雄图鉴`
})

export default router
