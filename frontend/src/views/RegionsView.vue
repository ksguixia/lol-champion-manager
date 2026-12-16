<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>地区档案</h1>
        <p>六大地区的历史背景与代表英雄，来自后端地区字典表，英雄标签可直接打开详情。</p>
      </div>
      <span class="count">{{ forces.length }} 个地区</span>
    </div>

    <div class="region-grid" style="margin-top: 22px">
      <article v-for="force in forces" :key="force.id" class="region-card">
        <div class="r-banner">
          <HeroImage
            :cid="force.bannerCid"
            type="splash"
            :alt="force.name"
            :fallback-text="force.name?.slice(0, 1)"
          />
          <h3>{{ force.name }}</h3>
        </div>
        <div class="r-body">
          <p>{{ force.lore }}</p>
          <div class="r-meta">
            <span>英雄：<strong>{{ force.heroCount }}</strong> 位</span>
            <span>代表英雄：<strong>{{ topHeroes(force).join('、') }}</strong></span>
          </div>
          <div class="r-heroes">
            <span
              v-for="hero in force.heroes"
              :key="hero.id"
              class="tag clickable"
              @click="openDetail(hero)"
            >
              {{ hero.name }}
            </span>
          </div>
        </div>
      </article>
    </div>

    <HeroDetailDialog
      v-model="detailVisible"
      :hero-id="detailHeroId"
      :favorited="favorites.has(Number(detailHeroId))"
      :logged-in="authStore.isLoggedIn"
      :is-admin="false"
      @favorite="toggleFavorite"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import HeroImage from '../components/HeroImage.vue'
import HeroDetailDialog from '../components/HeroDetailDialog.vue'
import { favoriteApi, metaApi } from '../api'
import { apiMessage } from '../api/http'
import { authStore } from '../stores/auth'

const router = useRouter()
const loading = ref(true)
const forces = ref([])
const favorites = ref(new Set())
const detailVisible = ref(false)
const detailHeroId = ref(null)

onMounted(async () => {
  try {
    const [forcesRes, favoritesRes] = await Promise.all([
      metaApi.forces(),
      authStore.isLoggedIn ? favoriteApi.ids() : Promise.resolve({ data: [] })
    ])
    forces.value = forcesRes.data || []
    if (authStore.isLoggedIn) {
      favorites.value = new Set(favoritesRes.data || [])
    }
  } catch (error) {
    ElMessage.error(apiMessage(error, '地区档案加载失败'))
  } finally {
    loading.value = false
  }
})

function topHeroes(force) {
  return (force.heroes || []).slice(0, 3).map((hero) => hero.name)
}

function openDetail(hero) {
  detailHeroId.value = hero.id
  detailVisible.value = true
}

async function toggleFavorite(hero) {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/regions' } })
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
</script>
