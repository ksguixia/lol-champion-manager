<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>个人中心</h1>
        <p>查看账号信息、收藏的英雄与我的攻略投稿进度。</p>
      </div>
    </div>

    <div class="profile-grid" style="margin-top: 22px">
      <aside class="panel profile-card">
        <div class="avatar-large">{{ initial }}</div>
        <h2>{{ user?.displayName || '召唤师' }}</h2>
        <div class="profile-username">@{{ user?.username }}</div>
        <span class="role-pill" :class="{ admin: authStore.isAdmin }">
          {{ authStore.isAdmin ? '管理员' : '普通用户' }}
        </span>
        <div class="profile-info">
          <div>
            <span>邮箱</span>
            <strong>{{ user?.email || '未填写' }}</strong>
          </div>
          <div>
            <span>注册时间</span>
            <strong>{{ formatDateTime(user?.createdAt) }}</strong>
          </div>
        </div>
        <div class="profile-stats">
          <div>
            <strong>{{ favorites.length }}</strong>
            <span>收藏英雄</span>
          </div>
          <div>
            <strong>{{ guideTotal }}</strong>
            <span>我的攻略</span>
          </div>
        </div>
        <button class="btn sm ghost" style="width: 100%" @click="router.push('/guides?tab=mine')">
          管理我的攻略
        </button>
      </aside>

      <section>
        <div class="panel">
          <div class="home-panel-title">
            <h3>我的收藏</h3>
            <router-link to="/heroes">发现更多英雄 →</router-link>
          </div>
          <div v-if="favorites.length" class="grid" style="grid-template-columns: repeat(3, 1fr)">
            <HeroCard
              v-for="hero in favorites"
              :key="hero.id"
              :hero="hero"
              :favorited="true"
              @select="openDetail"
            />
          </div>
          <div v-else class="empty-state" style="padding: 38px 16px">
            <strong>还没有收藏英雄</strong>
            前往英雄库，点击英雄详情即可收藏。
          </div>
        </div>

        <div class="panel" style="margin-top: 18px">
          <div class="home-panel-title">
            <h3>最近投稿</h3>
            <router-link to="/guides?tab=mine">全部攻略 →</router-link>
          </div>
          <div v-if="guides.length">
            <div v-for="guide in guides" :key="guide.id" class="profile-guide-row">
              <div>
                <h4>{{ guide.title }}</h4>
                <span>{{ guide.championName }} · {{ formatDateTime(guide.createdAt) }}</span>
              </div>
              <span class="status-tag" :class="guide.status">{{ statusLabel(guide.status) }}</span>
            </div>
          </div>
          <div v-else class="empty-inline">还没有投稿记录，去攻略社区写一篇吧。</div>
        </div>
      </section>
    </div>

    <HeroDetailDialog
      v-model="detailVisible"
      :hero-id="detailHeroId"
      :favorited="favorites.some((hero) => Number(hero.id) === Number(detailHeroId))"
      :logged-in="true"
      :is-admin="false"
      @favorite="removeFavorite"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import HeroCard from '../components/HeroCard.vue'
import HeroDetailDialog from '../components/HeroDetailDialog.vue'
import { favoriteApi, guideApi } from '../api'
import { apiMessage } from '../api/http'
import { authStore } from '../stores/auth'
import { formatDateTime, statusLabel } from '../utils/ddragon'

const router = useRouter()
const loading = ref(true)
const favorites = ref([])
const guides = ref([])
const guideTotal = ref(0)
const detailVisible = ref(false)
const detailHeroId = ref(null)

const user = computed(() => authStore.state.user)
const initial = computed(() => (user.value?.displayName || user.value?.username || '?').slice(0, 1).toUpperCase())

onMounted(load)

async function load() {
  loading.value = true
  try {
    const [favoritesRes, guidesRes] = await Promise.all([
      favoriteApi.list(),
      guideApi.mine({ page: 0, size: 5 })
    ])
    favorites.value = favoritesRes.data || []
    guides.value = guidesRes.data?.content || []
    guideTotal.value = guidesRes.data?.totalElements || 0
  } catch (error) {
    ElMessage.error(apiMessage(error, '个人中心加载失败'))
  } finally {
    loading.value = false
  }
}

function openDetail(hero) {
  detailHeroId.value = hero.id
  detailVisible.value = true
}

async function removeFavorite(hero) {
  try {
    await favoriteApi.remove(hero.id)
    favorites.value = favorites.value.filter((item) => Number(item.id) !== Number(hero.id))
    ElMessage.success('已取消收藏')
  } catch (error) {
    ElMessage.error(apiMessage(error, '取消收藏失败'))
  }
}
</script>

<style scoped>
.profile-card {
  text-align: center;
  padding: 28px 22px;
}

.profile-card .avatar-large {
  margin: 0 auto 14px;
}

.profile-card h2 {
  color: var(--gold-2);
  letter-spacing: 2px;
  font-size: 20px;
  margin: 0 0 4px;
}

.profile-username {
  color: #7d8899;
  font-size: 12px;
  margin-bottom: 12px;
}

.profile-info {
  margin: 20px 0 16px;
  border-top: 1px solid var(--gold-dim);
  padding-top: 14px;
  text-align: left;
}

.profile-info div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 12px;
  padding: 5px 0;
}

.profile-info span {
  color: #7d8899;
}

.profile-info strong {
  color: var(--text-light);
  font-weight: 400;
  word-break: break-all;
  text-align: right;
}

.profile-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 18px;
}

.profile-stats div {
  border: 1px solid var(--gold-dim);
  padding: 10px 6px;
}

.profile-stats strong {
  display: block;
  color: var(--gold);
  font-size: 22px;
}

.profile-stats span {
  font-size: 11px;
  color: #7d8899;
}

.profile-guide-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-top: 1px solid var(--gold-dim);
}

.profile-guide-row:first-child {
  border-top: 0;
  padding-top: 0;
}

.profile-guide-row h4 {
  color: var(--gold-2);
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 4px;
}

.profile-guide-row span:not(.status-tag) {
  color: #7d8899;
  font-size: 12px;
}

.empty-inline {
  padding: 18px 2px;
  color: #7d8899;
  font-size: 13px;
}

@media (max-width: 760px) {
  .grid[style*="repeat(3"] {
    grid-template-columns: repeat(2, 1fr) !important;
  }
}
</style>
