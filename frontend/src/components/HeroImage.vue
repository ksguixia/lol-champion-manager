<template>
  <div class="hero-image" v-bind="$attrs">
    <img v-if="!failed" :src="current" :alt="alt" loading="lazy" @error="onError" />
    <div v-else class="hero-fallback">
      <span>{{ fallbackText || '?' }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { imageChain } from '../utils/ddragon'

defineOptions({ inheritAttrs: false })

const props = defineProps({
  cid: { type: String, default: '' },
  type: { type: String, default: 'splash' },
  alt: { type: String, default: '' },
  fallbackText: { type: String, default: '?' }
})

const failed = ref(!props.cid)
const index = ref(0)
const chain = computed(() => imageChain(props.cid, props.type))
const current = computed(() => chain.value[Math.min(index.value, chain.value.length - 1)] || '')

watch(
  () => [props.cid, props.type],
  () => {
    index.value = 0
    failed.value = !props.cid
  }
)

function onError() {
  if (index.value < chain.value.length - 1) {
    index.value += 1
  } else {
    failed.value = true
  }
}
</script>
