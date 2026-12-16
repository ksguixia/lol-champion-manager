<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>英雄图鉴</h1>
        <p>按名称、地区、定位、分路与难度组合筛选，分页数据由后端数据库实时查询。</p>
      </div>
      <div v-if="authStore.isAdmin" class="admin-actions">
        <button class="btn sm" @click="downloadTemplate">下载导入模板</button>
        <button class="btn sm" @click="triggerImport">导入 CSV</button>
        <button class="btn sm" @click="exportCsv">导出 CSV</button>
        <button class="btn sm primary" @click="openCreate">＋ 新增英雄</button>
        <input
          ref="fileInput"
          type="file"
          accept=".csv,text/csv"
          class="hidden-file"
          @change="importCsv"
        />
      </div>
    </div>

    <div class="toolbar-panel">
      <el-input
        v-model="filters.keyword"
        class="field"
        clearable
        placeholder="搜索英雄名称 / 称号 / 图片标识"
        style="width: 250px"
        @input="onKeywordInput"
        @keyup.enter="applyFilters"
        @clear="applyFilters"
      />
      <el-select v-model="filters.forceId" class="field" placeholder="全部地区" clearable @change="applyFilters">
        <el-option v-for="item in meta.forces" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="filters.roleId" class="field" placeholder="全部定位" clearable @change="applyFilters">
        <el-option v-for="item in meta.roles" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="filters.laneId" class="field" placeholder="全部分路" clearable @change="applyFilters">
        <el-option v-for="item in meta.lanes" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="filters.difficulty" class="field" placeholder="全部难度" @change="applyFilters">
        <el-option label="全部难度" value="" />
        <el-option label="入门 1-3" value="1-3" />
        <el-option label="进阶 4-6" value="4-6" />
        <el-option label="高手 7-10" value="7-10" />
      </el-select>
      <button class="btn sm ghost" @click="resetFilters">重置</button>
      <span class="spacer"></span>
      <span class="count">共 {{ total }} 位英雄</span>
    </div>

    <div class="grid">
      <HeroCard
        v-for="hero in heroes"
        :key="hero.id"
        :hero="hero"
        :favorited="favorites.has(Number(hero.id))"
        @select="openDetail"
      />
    </div>
    <div v-if="!loading && heroes.length === 0" class="empty-state">
      <strong>没有符合条件的英雄</strong>
      换个关键词或筛选条件再试试。
    </div>

    <div v-if="total > size" class="pager-wrap">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="onPageChange"
      />
    </div>

    <HeroDetailDialog
      v-model="detailVisible"
      :hero-id="detailHeroId"
      :favorited="favorites.has(Number(detailHeroId))"
      :logged-in="authStore.isLoggedIn"
      :is-admin="authStore.isAdmin"
      @favorite="toggleFavorite"
      @edit="openEdit"
      @delete="confirmDelete"
    />

    <HeroFormDialog
      v-model="formVisible"
      :hero="editingHero"
      :meta="meta"
      @saved="onSaved"
    />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import HeroCard from '../components/HeroCard.vue'
import HeroDetailDialog from '../components/HeroDetailDialog.vue'
import HeroFormDialog from '../components/HeroFormDialog.vue'
import { favoriteApi, heroApi, metaApi } from '../api'
import { apiMessage } from '../api/http'
import { authStore } from '../stores/auth'

const router = useRouter()
const loading = ref(true)
const heroes = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const meta = reactive({ forces: [], roles: [], lanes: [] })
const filters = reactive({
  keyword: '',
  forceId: '',
  roleId: '',
  laneId: '',
  difficulty: ''
})
const favorites = ref(new Set())
const detailVisible = ref(false)
const detailHeroId = ref(null)
const formVisible = ref(false)
const editingHero = ref(null)
const fileInput = ref()
let keywordTimer = null

onMounted(async () => {
  await Promise.all([loadMeta(), loadFavorites()])
  await loadHeroes()
})

async function loadMeta() {
  try {
    const [forcesRes, rolesRes, lanesRes] = await Promise.all([
      metaApi.forces(),
      metaApi.roles(),
      metaApi.lanes()
    ])
    meta.forces = forcesRes.data || []
    meta.roles = rolesRes.data || []
    meta.lanes = lanesRes.data || []
  } catch (error) {
    ElMessage.error(apiMessage(error, '筛选项加载失败'))
  }
}

async function loadFavorites() {
  if (!authStore.isLoggedIn) {
    favorites.value = new Set()
    return
  }
  try {
    const { data } = await favoriteApi.ids()
    favorites.value = new Set(data)
  } catch (error) {
    favorites.value = new Set()
  }
}

function buildParams(includePaging = true) {
  const params = {}
  if (filters.keyword.trim()) {
    params.keyword = filters.keyword.trim()
  }
  if (filters.forceId) {
    params.forceId = filters.forceId
  }
  if (filters.roleId) {
    params.roleId = filters.roleId
  }
  if (filters.laneId) {
    params.laneId = filters.laneId
  }
  if (filters.difficulty) {
    const [min, max] = filters.difficulty.split('-')
    params.minDifficulty = Number(min)
    params.maxDifficulty = Number(max)
  }
  if (includePaging) {
    params.page = page.value - 1
    params.size = size
  }
  return params
}

async function loadHeroes() {
  loading.value = true
  try {
    const { data } = await heroApi.list(buildParams())
    heroes.value = data.content || []
    total.value = data.totalElements || 0
  } catch (error) {
    ElMessage.error(apiMessage(error, '英雄列表加载失败'))
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  page.value = 1
  loadHeroes()
}

function resetFilters() {
  filters.keyword = ''
  filters.forceId = ''
  filters.roleId = ''
  filters.laneId = ''
  filters.difficulty = ''
  applyFilters()
}

function onKeywordInput() {
  clearTimeout(keywordTimer)
  keywordTimer = setTimeout(applyFilters, 350)
}

function onPageChange(nextPage) {
  page.value = nextPage
  loadHeroes()
  window.scrollTo({ top: 180, behavior: 'smooth' })
}

function openDetail(hero) {
  detailHeroId.value = hero.id
  detailVisible.value = true
}

async function toggleFavorite(hero) {
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: '/heroes' } })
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

function openCreate() {
  editingHero.value = null
  formVisible.value = true
}

function openEdit(hero) {
  detailVisible.value = false
  editingHero.value = hero
  formVisible.value = true
}

async function confirmDelete(hero) {
  try {
    await ElMessageBox.confirm(
      `确定要删除英雄「${hero.name}」吗？若该英雄存在关联攻略将无法删除。`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch (error) {
    return
  }
  try {
    await heroApi.remove(hero.id)
    detailVisible.value = false
    ElMessage.success('英雄已删除')
    await loadHeroes()
  } catch (error) {
    ElMessage.error(apiMessage(error, '删除英雄失败'))
  }
}

async function onSaved() {
  await loadHeroes()
}

function triggerImport() {
  fileInput.value?.click()
}

async function importCsv(event) {
  const file = event.target.files?.[0]
  if (!file) {
    return
  }
  try {
    const { data } = await heroApi.importCsv(file)
    const lines = [`新增 ${data.imported} 条，更新 ${data.updated} 条。`]
    if (data.errors?.length) {
      lines.push(`以下行未导入：`, ...data.errors.slice(0, 8))
      if (data.errors.length > 8) {
        lines.push(`……其余 ${data.errors.length - 8} 条错误请检查文件内容。`)
      }
    }
    await ElMessageBox.alert(lines.join('\n'), 'CSV 导入结果', {
      confirmButtonText: '知道了',
      customClass: 'import-result-box'
    })
    await loadHeroes()
  } catch (error) {
    ElMessage.error(apiMessage(error, 'CSV 导入失败'))
  } finally {
    event.target.value = ''
  }
}

async function exportCsv() {
  try {
    const response = await heroApi.exportCsv(buildParams(false))
    const blob = new Blob([response.data], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `champions-${new Date().toISOString().slice(0, 10)}.csv`
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
    ElMessage.success('CSV 已导出')
  } catch (error) {
    ElMessage.error(apiMessage(error, 'CSV 导出失败'))
  }
}

function downloadTemplate() {
  const content = [
    'cid,name,title,force,role,lane,difficulty,description',
    ',示例英雄,示例称号,德玛西亚,战士,上单,5,这是一个用于演示导入格式的示例行'
  ].join('\n')
  const blob = new Blob([`\uFEFF${content}\n`], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'champions-template.csv'
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}
</script>

<style scoped>
.admin-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.hidden-file {
  display: none;
}

:deep(.toolbar-panel .el-select) {
  width: 145px;
}
</style>
