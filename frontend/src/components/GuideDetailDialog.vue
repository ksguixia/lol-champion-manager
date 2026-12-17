<template>
  <el-dialog
    :model-value="modelValue"
    width="680px"
    class="lol-dialog"
    title="攻略详情"
    append-to-body
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <template v-if="guide">
      <div class="guide-detail-head">
        <div class="tags" style="margin-top: 0">
          <span class="tag">{{ guide.championName }}</span>
          <span class="status-tag" :class="guide.status">{{ statusLabel(guide.status) }}</span>
        </div>
        <h2>{{ guide.title }}</h2>
        <div class="guide-meta" style="border-top: 0; padding-top: 0; margin-top: 8px">
          <span>作者：<strong>{{ guide.authorName }}</strong></span>
          <span>创建：{{ formatDateTime(guide.createdAt) }}</span>
          <span v-if="guide.submittedAt">提交：{{ formatDateTime(guide.submittedAt) }}</span>
          <span v-if="guide.reviewerName">审核人：{{ guide.reviewerName }}</span>
        </div>
      </div>
      <div v-if="guide.rejectReason" class="reject-reason">
        驳回原因：{{ guide.rejectReason }}
      </div>
      <div class="guide-content">{{ guide.content }}</div>
    </template>
  </el-dialog>
</template>

<script setup>
import { formatDateTime, statusLabel } from '../utils/ddragon'

defineProps({
  modelValue: { type: Boolean, default: false },
  guide: { type: Object, default: null }
})

defineEmits(['update:modelValue'])
</script>

<style scoped>
.guide-detail-head h2 {
  color: var(--gold-2);
  font-size: 22px;
  letter-spacing: 2px;
  margin: 12px 0 0;
}

.guide-content {
  padding-top: 16px;
  border-top: 1px solid var(--gold-dim);
  margin-top: 16px;
}
</style>
