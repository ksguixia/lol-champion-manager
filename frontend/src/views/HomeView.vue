<template>
  <div v-loading="loading">
    <section class="hero-banner">
      <div class="eyebrow">League of Legends · Champion Archive</div>
      <h1>英雄联盟英雄图鉴</h1>
      <p>
        收录德玛西亚、艾欧尼亚、诺克萨斯、祖安、巨神峰、恕瑞玛六大地区的 {{ stats.totalChampions || 36 }} 位英雄。
        支持按名称、地区、定位、分路与难度组合检索，查看原画、技能与地区背景，并可以收藏英雄、投稿攻略。
      </p>
      <div class="actions">
        <button class="btn primary" @click="router.push('/heroes')">进入英雄库</button>
        <button class="btn ghost" @click="router.push('/regions')">浏览地区档案</button>
        <button class="btn ghost" @click="router.push('/guides')">攻略社区</button>
      </div>
    </section>

    <div class="stats">
      <div class="stat">
        <div class="num">{{ stats.totalChampions ?? 0 }}</div>
        <div class="label">英雄总数</div>
      </div>
      <div class="stat">
        <div class="num">{{ stats.forceCount ?? 0 }}</div>
        <div class="label">覆盖地区</div>
      </div>
      <div class="stat">
        <div class="num">{{ stats.roleCount ?? 0 }}</div>
        <div class="label">英雄定位</div>
      </div>
      <div class="stat">
        <div class="num">{{ Number(stats.avgDifficulty ?? 0).toFixed(1) }}</div>
        <div class="label">平均难度</div>
      </div>
    </div>

    <h2 class="section-title">
      精选英雄
      <span class="sub">共 {{ stats.totalChampions ?? 0 }} 位英雄 · 点击卡片查看完整档案</span>
    </h2>
    <div class="grid">
      <HeroCard
        v-for="hero in featured"
        :key="hero.id"
        :hero="hero"
        :favorited="favorites.has(Number(hero.id))"
        @select="openDetail"
      />
    </div>
    <div v-if="!loading && featured.length === 0" class="empty-state">
      <strong>暂无英雄数据</strong>
      请先初始化数据库或登录管理员新增英雄。
    </div>

    <h2 class="section-title">
      地区与攻略
      <span class="sub">六大地区档案 · 最新审核通过攻略</span>
    </h2>
    <div class="home-split">
      <div class="panel">
        <div class="home-panel-title">
          <h3>地区档案</h3>
          <router-link to="/regions">查看全部 →</router-link>
        </div>
        <div class="region-rows">
          <div
            v-for="force in forces"
            :key="force.id"
            class="region-row"
            @click="router.push('/regions')"
          >
            <HeroImage
              class="region-thumb"
              :cid="force.bannerCid"
              type="splash"
              :alt="force.name"
              :fallback-text="force.name?.slice(0, 1)"
            />
            <div class="region-row-info">
              <h4>{{ force.name }}</h4>
              <span>{{ force.heroCount }} 位英雄</span>
            </div>
            <span class="region-arrow">→</span>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="home-panel-title">
          <h3>最新攻略</h3>
          <router-link to="/guides">进入社区 →</router-link>
        </div>
        <div v-if="guides.length">
          <div
            v-for="guide in guides"
            :key="guide.id"
            class="featured-guide"
            @click="openGuide(guide)"
          >
            <h4>{{ guide.title }}</h4>
            <p>{{ excerpt(guide.content) }}</p>
            <div class="featured-guide-meta">
              <span>{{ guide.championName }}</span>
              <span>{{ guide.authorName }}</span>
              <span>{{ formatDateTime(guide.updatedAt) }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-inline">
          暂无已发布攻略。登录后可以成为第一位投稿的召唤师。
        </div>
      </div>
    </div>

    <HeroDetailDialog
      v-model="detailVisible"
      :hero-id="detailHeroId"
      :favorited="favorites.has(Number(detailHeroId))"
      :logged-in="authStore.isLoggedIn"
      :is-admin="authStore.isAdmin"
      @favorite="toggleFavorite"
      @edit="goAdmin"
      @delete="goAdmin"
    />
    <GuideDetailDialog v-model="guideVisible" :guide="selectedGuide" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import HeroCard from '../components/HeroCard.vue'
import HeroImage from '../components/HeroImage.vue'
import HeroDetailDialog from '../components/HeroDetailDialog.vue'
import GuideDetailDialog from '../components/GuideDetailDialog.vue'
import { favoriteApi, guideApi, heroApi, metaApi, statsApi } from '../api'
import { apiMessage } from '../api/http'
import { authStore } from '../stores/auth'
import { formatDateTime } from '../utils/ddragon'

const router = useRouter()
const loading = ref(true)
const stats = ref({})
const featured = ref([])
const forces = ref([])
const guides = ref([])
const favorites = ref(new Set())
const detailVisible = ref(false)
const detailHeroId = ref(null)
const guideVisible = ref(false)
const selectedGuide = ref(null)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const [statsRes, featuredRes, forcesRes, guidesRes] = await Promise.all([
      statsApi.overview(),
      heroApi.featured(4),
      metaApi.forces(),
      guideApi.list({ page: 0, size: 4 })
    ])
    stats.value = statsRes.data || {}
    featured.value = featuredRes.data || []
    forces.value = forcesRes.data || []
    guides.value = guidesRes.data?.content || []
    if (authStore.isLoggedIn) {
      const { data } = await favoriteApi.ids()
      favorites.value = new Set(data)
    }
  } catch (error) {
    ElMessage.error(apiMessage(error, '首页数据加载失败'))
  } finally {
    loading.value = false
  }
}

function openDetail(hero) {
  detailHeroId.value = hero.id
  detailVisible.value = true
}

function goAdmin() {
  detailVisible.value = false
  router.push('/heroes')
}

async function toggleFavorite(hero) {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  const id = Number(hero.id)
  const next = new Set(favorites.value)
  try {
    if (next.has(id)) {
      await favoriteApi.remove(id)
      next.delete(id)
      ElMessage.success('已取消收藏')
    } else {
      await favoriteApi.add(id)
      next.add(id)
      ElMessage.success('收藏成功')
    }
    favorites.value = next
  } catch (error) {
    ElMessage.error(apiMessage(error, '收藏操作失败'))
  }
}

function excerpt(content) {
  const text = String(content || '')
  return text.length > 90 ? `${text.slice(0, 90)}…` : text
}

function openGuide(guide) {
  selectedGuide.value = guide
  guideVisible.value = true
}
</script>

<style scoped>
.region-rows {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.region-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  border: 1px solid transparent;
  cursor: pointer;
  transition: 0.2s;
}

.region-row:hover {
  border-color: var(--gold-dim);
  background: rgba(200, 170, 110, 0.06);
}

.region-thumb {
  width: 86px;
  height: 46px;
  flex: none;
  border: 1px solid var(--gold-dim);
}

.region-row-info {
  flex: 1;
  min-width: 0;
}

.region-row-info h4 {
  color: var(--gold-2);
  font-size: 14px;
  letter-spacing: 2px;
  margin: 0 0 2px;
}

.region-row-info span {
  color: #7d8899;
  font-size: 12px;
}

.region-arrow {
  color: var(--gold);
  opacity: 0.5;
}

.featured-guide-meta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  color: #6b7789;
  font-size: 11px;
  margin-top: 6px;
}

.empty-inline {
  padding: 26px 4px;
  color: #7d8899;
  font-size: 13px;
  line-height: 1.8;
}
</style>
