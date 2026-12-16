<template>
  <article class="hero-card" @click="$emit('select', hero)">
    <HeroImage
      class="art"
      :cid="hero.cid"
      type="splash"
      :alt="hero.name"
      :fallback-text="hero.name?.slice(0, 1)"
    />
    <div class="shade"></div>
    <HeroImage
      class="badge-icon"
      :cid="hero.cid"
      type="icon"
      :alt="hero.name"
      :fallback-text="hero.name?.slice(0, 1)"
    />
    <div class="hint">查看详情</div>
    <div class="info">
      <h3>{{ hero.name }}</h3>
      <div class="title">{{ hero.title || '英雄图鉴' }}</div>
      <div class="tags">
        <span class="tag">{{ hero.forceName }}</span>
        <span class="tag">{{ hero.roleName }}</span>
        <span class="tag">{{ hero.laneName }}</span>
      </div>
    </div>
    <span v-if="favorited" class="favorite-mark" title="已收藏">★</span>
  </article>
</template>

<script setup>
import HeroImage from './HeroImage.vue'

defineProps({
  hero: { type: Object, required: true },
  favorited: { type: Boolean, default: false }
})

defineEmits(['select'])
</script>
