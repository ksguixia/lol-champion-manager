<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>攻略社区</h1>
        <p>普通用户投稿攻略，管理员审核后发布到社区，完整演示“创建 → 提交 → 审核 → 发布”的业务闭环。</p>
      </div>
      <div>
        <button v-if="authStore.isLoggedIn" class="btn primary" @click="openCreate">＋ 撰写攻略</button>
        <button v-else class="btn primary" @click="goLogin">登录后投稿</button>
      </div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="已发布攻略" name="published" />
      <el-tab-pane v-if="authStore.isLoggedIn" label="我的攻略" name="mine" />
      <el-tab-pane v-if="authStore.isAdmin" label="审核管理" name="review" />
    </el-tabs>

    <div class="toolbar-panel">
      <el-input
        v-model="keyword"
        clearable
        placeholder="搜索攻略标题 / 关联英雄"
        style="width: 280px"
        @input="onKeywordInput"
        @keyup.enter="applySearch"
        @clear="applySearch"
      />
      <span class="spacer"></span>
      <span class="count">{{ total }} 篇攻略</span>
    </div>

    <div v-if="guides.length" class="guide-list">
      <article v-for="guide in guides" :key="guide.id" class="guide-card">
        <div class="guide-card-head">
          <div style="display: flex; align-items: center; gap: 10px; flex-wrap: wrap">
            <HeroImage
              class="guide-icon"
              :cid="guide.championCid"
              type="icon"
              :alt="guide.championName"
              :fallback-text="guide.championName?.slice(0, 1)"
            />
            <div>
              <h3 class="guide-title" @click="openDetail(guide)">{{ guide.title }}</h3>
              <div class="guide-title-sub">
                {{ guide.championName }} · {{ guide.authorName }}
              </div>
            </div>
          </div>
          <span class="status-tag" :class="guide.status">{{ statusLabel(guide.status) }}</span>
        </div>

        <p class="excerpt">{{ excerpt(guide.content) }}</p>

        <div v-if="guide.rejectReason" class="reject-reason">
          驳回原因：{{ guide.rejectReason }}
        </div>

        <div class="guide-meta">
          <span>创建：{{ formatDateTime(guide.createdAt) }}</span>
          <span v-if="guide.submittedAt">提交：{{ formatDateTime(guide.submittedAt) }}</span>
          <span v-if="guide.reviewerName">审核人：<strong>{{ guide.reviewerName }}</strong></span>
        </div>

        <div class="guide-actions">
          <button class="btn sm ghost" @click="openDetail(guide)">阅读全文</button>
          <template v-if="activeTab === 'mine'">
            <button
              v-if="['DRAFT', 'REJECTED'].includes(guide.status)"
              class="btn sm"
              @click="openEdit(guide)"
            >
              编辑
            </button>
            <button
              v-if="['DRAFT', 'REJECTED'].includes(guide.status)"
              class="btn sm primary"
              @click="submitGuide(guide)"
            >
              提交审核
            </button>
            <button
              v-if="authStore.isAdmin || ['DRAFT', 'REJECTED'].includes(guide.status)"
              class="btn sm danger"
              @click="deleteGuide(guide)"
            >
              删除
            </button>
          </template>
          <template v-if="activeTab === 'review'">
            <button class="btn sm primary" @click="approveGuide(guide)">通过审核</button>
            <button class="btn sm danger" @click="rejectGuide(guide)">驳回</button>
          </template>
        </div>
      </article>
    </div>
    <div v-else-if="!loading" class="empty-state">
      <strong>{{ emptyTitle }}</strong>
      {{ emptyDescription }}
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

    <GuideFormDialog v-model="formVisible" :guide="editingGuide" :heroes="heroes" @saved="onSaved" />
    <GuideDetailDialog v-model="detailVisible" :guide="selectedGuide" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import HeroImage from '../components/HeroImage.vue'
import GuideFormDialog from '../components/GuideFormDialog.vue'
import GuideDetailDialog from '../components/GuideDetailDialog.vue'
import { guideApi, heroApi } from '../api'
import { apiMessage } from '../api/http'
import { authStore } from '../stores/auth'
import { formatDateTime, statusLabel } from '../utils/ddragon'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const guides = ref([])
const heroes = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const keyword = ref('')
const activeTab = ref('published')
const formVisible = ref(false)
const editingGuide = ref(null)
const detailVisible = ref(false)
const selectedGuide = ref(null)
let keywordTimer = null

const emptyTitle = computed(() => {
  if (activeTab.value === 'mine') {
    return '还没有投稿记录'
  }
  if (activeTab.value === 'review') {
    return '当前没有待审核攻略'
  }
  return '暂无已发布攻略'
})

const emptyDescription = computed(() => {
  if (activeTab.value === 'mine') {
    return '点击“撰写攻略”创建你的第一篇英雄攻略。'
  }
  if (activeTab.value === 'review') {
    return '用户提交攻略后会出现在这里。'
  }
  return '登录后可以投稿，审核通过后将在这里展示。'
})

onMounted(async () => {
  const tab = route.query.tab
  if (tab === 'mine' && authStore.isLoggedIn) {
    activeTab.value = 'mine'
  } else if (tab === 'review' && authStore.isAdmin) {
    activeTab.value = 'review'
  }
  await Promise.all([loadHeroes(), loadGuides()])
  if (route.query.new === '1' && authStore.isLoggedIn) {
    openCreate()
  }
})

async function loadHeroes() {
  try {
    const { data } = await heroApi.list({ page: 0, size: 100 })
    heroes.value = data.content || []
  } catch (error) {
    ElMessage.error(apiMessage(error, '英雄列表加载失败'))
  }
}

async function loadGuides() {
  loading.value = true
  try {
    const params = { page: page.value - 1, size }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    let response
    if (activeTab.value === 'mine') {
      response = await guideApi.mine(params)
    } else if (activeTab.value === 'review') {
      response = await guideApi.list({ ...params, status: 'PENDING' })
    } else {
      response = await guideApi.list({ ...params, status: 'APPROVED' })
    }
    const data = response.data
    guides.value = data.content || []
    total.value = data.totalElements || 0
  } catch (error) {
    ElMessage.error(apiMessage(error, '攻略列表加载失败'))
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  page.value = 1
  loadGuides()
}

function applySearch() {
  page.value = 1
  loadGuides()
}

function onKeywordInput() {
  clearTimeout(keywordTimer)
  keywordTimer = setTimeout(applySearch, 350)
}

function onPageChange(nextPage) {
  page.value = nextPage
  loadGuides()
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: '/guides' } })
}

function openCreate() {
  if (!authStore.isLoggedIn) {
    goLogin()
    return
  }
  editingGuide.value = null
  formVisible.value = true
}

function openEdit(guide) {
  editingGuide.value = guide
  formVisible.value = true
}

function openDetail(guide) {
  selectedGuide.value = guide
  detailVisible.value = true
}

async function onSaved(guide) {
  if (!editingGuide.value && activeTab.value === 'published') {
    activeTab.value = 'mine'
  }
  page.value = 1
  await loadGuides()
  if (guide) {
    ElMessage.success('可以在“我的攻略”中提交审核')
  }
}

async function submitGuide(guide) {
  try {
    await ElMessageBox.confirm(
      `确定要提交《${guide.title}》进入审核吗？提交后暂不可编辑。`,
      '提交审核',
      { confirmButtonText: '提交审核', cancelButtonText: '取消' }
    )
  } catch (error) {
    return
  }
  try {
    await guideApi.submit(guide.id)
    ElMessage.success('已提交审核')
    await loadGuides()
  } catch (error) {
    ElMessage.error(apiMessage(error, '提交审核失败'))
  }
}

async function approveGuide(guide) {
  try {
    await ElMessageBox.confirm(`确定通过《${guide.title}》的审核并发布吗？`, '通过审核', {
      confirmButtonText: '通过',
      cancelButtonText: '取消'
    })
  } catch (error) {
    return
  }
  try {
    await guideApi.review(guide.id, { approved: true })
    ElMessage.success('攻略已通过审核')
    await loadGuides()
  } catch (error) {
    ElMessage.error(apiMessage(error, '审核操作失败'))
  }
}

async function rejectGuide(guide) {
  let reason
  try {
    const result = await ElMessageBox.prompt('请输入驳回原因，作者修改后可重新提交。', '驳回攻略', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：内容需要补充技能连招细节',
      inputValidator: (value) => {
        if (!value || !value.trim()) {
          return '驳回原因不能为空'
        }
        if (value.trim().length > 500) {
          return '驳回原因最多 500 个字符'
        }
        return true
      }
    })
    reason = result.value
  } catch (error) {
    return
  }
  try {
    await guideApi.review(guide.id, { approved: false, reason: reason.trim() })
    ElMessage.success('已驳回该攻略')
    await loadGuides()
  } catch (error) {
    ElMessage.error(apiMessage(error, '驳回操作失败'))
  }
}

async function deleteGuide(guide) {
  try {
    await ElMessageBox.confirm(`确定要删除《${guide.title}》吗？`, '删除攻略', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (error) {
    return
  }
  try {
    await guideApi.remove(guide.id)
    ElMessage.success('攻略已删除')
    await loadGuides()
  } catch (error) {
    ElMessage.error(apiMessage(error, '删除攻略失败'))
  }
}

function excerpt(content) {
  const text = String(content || '')
  return text.length > 150 ? `${text.slice(0, 150)}…` : text
}
</script>

<style scoped>
.guide-icon {
  width: 42px;
  height: 42px;
  flex: none;
  border: 1px solid var(--gold-dim);
  font-size: 14px;
}

.guide-title {
  cursor: pointer;
}

.guide-title:hover {
  color: var(--gold);
}

.guide-title-sub {
  color: #7d8899;
  font-size: 12px;
  margin-top: 2px;
}
</style>
