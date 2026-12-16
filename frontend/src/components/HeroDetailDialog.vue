<template>
  <el-dialog
    :model-value="modelValue"
    width="720px"
    class="lol-dialog detail-dialog"
    :show-close="false"
    append-to-body
    destroy-on-close
    @update:model-value="handleVisible"
  >
    <div v-if="loading" class="detail-loading">
      <span class="loading-mark"></span>
      正在读取英雄档案…
    </div>
    <template v-else-if="hero">
      <div class="detail-hero">
        <HeroImage
          class="art"
          :cid="hero.cid"
          type="splash"
          :alt="hero.name"
          :fallback-text="hero.name?.slice(0, 1)"
        />
        <div class="shade"></div>
        <button class="detail-close" aria-label="关闭" @click="close">×</button>
        <div class="head">
          <h2>{{ hero.name }}</h2>
          <div class="sub">{{ hero.title || '英雄图鉴' }}</div>
        </div>
      </div>
      <div class="detail-body">
        <div class="tags" style="margin-top: 0">
          <span class="tag">{{ hero.forceName }}</span>
          <span class="tag">{{ hero.roleName }}</span>
          <span class="tag">{{ hero.laneName }}</span>
        </div>

        <p class="detail-desc">{{ hero.description || '暂无英雄简介。' }}</p>

        <div class="diff">
          <i v-for="n in 10" :key="n" :class="{ on: n <= hero.difficulty }"></i>
          <span class="txt">操作难度 {{ hero.difficulty }} / 10</span>
        </div>

        <div class="spell-section">
          <div class="spell-row">
            <div
              v-for="(spell, index) in hero.spells"
              :key="spell.id || index"
              class="spell-slot"
              :class="{ active: activeSpell === index }"
              @mouseenter="activeSpell = index"
              @click="activeSpell = index"
            >
              <div class="spell-hex">
                <span class="bg"></span>
                <img
                  v-if="spell.file && !failedSpells.has(index)"
                  :src="spellUrl(spell.file)"
                  :alt="spell.name"
                  @error="markSpellFailed(index)"
                />
                <span v-else class="spell-fallback">{{ spell.key }}</span>
              </div>
              <span class="spell-key">{{ spell.key }}</span>
              <span class="spell-name">{{ spell.name }}</span>
            </div>
          </div>
          <div class="spell-detail">
            <template v-if="currentSpell">
              <h4>{{ currentSpell.key }} · {{ currentSpell.name }}</h4>
              <p>{{ currentSpell.tip || '技能说明待补充。' }}</p>
            </template>
            <p v-else>暂无技能信息。</p>
          </div>
        </div>

        <div class="detail-actions">
          <button v-if="loggedIn" class="btn sm" :class="{ primary: favorited }" @click="$emit('favorite', hero)">
            {{ favorited ? '★ 已收藏' : '☆ 收藏英雄' }}
          </button>
          <span class="spacer"></span>
          <template v-if="isAdmin">
            <button class="btn sm" @click="$emit('edit', hero)">编辑英雄</button>
            <button class="btn sm danger" @click="$emit('delete', hero)">删除英雄</button>
          </template>
          <button class="btn sm ghost" @click="close">关闭</button>
        </div>
      </div>
    </template>
    <div v-else class="detail-loading">
      <strong>未找到英雄数据</strong>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import HeroImage from './HeroImage.vue'
import { heroApi } from '../api'
import { apiMessage } from '../api/http'
import { spellUrl } from '../utils/ddragon'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  heroId: { type: [Number, String], default: null },
  favorited: { type: Boolean, default: false },
  loggedIn: { type: Boolean, default: false },
  isAdmin: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'favorite', 'edit', 'delete'])

const hero = ref(null)
const loading = ref(false)
const activeSpell = ref(0)
const failedSpells = ref(new Set())

const currentSpell = computed(() => hero.value?.spells?.[activeSpell.value] || null)

watch(
  () => [props.modelValue, props.heroId],
  async ([visible, id]) => {
    if (visible && id) {
      await loadDetail(id)
    } else if (!visible) {
      hero.value = null
    }
  },
  { immediate: true }
)

async function loadDetail(id) {
  loading.value = true
  activeSpell.value = 0
  failedSpells.value = new Set()
  try {
    const { data } = await heroApi.detail(id)
    hero.value = data
  } catch (error) {
    hero.value = null
    ElMessage.error(apiMessage(error, '读取英雄详情失败'))
  } finally {
    loading.value = false
  }
}

function handleVisible(value) {
  emit('update:modelValue', value)
}

function close() {
  emit('update:modelValue', false)
}

function markSpellFailed(index) {
  const next = new Set(failedSpells.value)
  next.add(index)
  failedSpells.value = next
}
</script>

<style scoped>
.detail-loading {
  min-height: 260px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: var(--text);
  font-size: 14px;
  letter-spacing: 1px;
}

.detail-loading strong {
  color: var(--gold);
  letter-spacing: 2px;
}

.loading-mark {
  width: 30px;
  height: 30px;
  border: 2px solid var(--gold-dim);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
