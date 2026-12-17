<template>
  <el-dialog
    :model-value="modelValue"
    :title="editing ? '编辑攻略' : '撰写攻略'"
    width="680px"
    class="lol-dialog"
    append-to-body
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="关联英雄" prop="championId">
        <el-select v-model="form.championId" filterable placeholder="搜索并选择英雄" style="width: 100%">
          <el-option
            v-for="hero in heroes"
            :key="hero.id"
            :label="`${hero.name} · ${hero.title || '英雄图鉴'}`"
            :value="hero.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="攻略标题" prop="title">
        <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="用一句话概括这篇攻略" />
      </el-form-item>
      <el-form-item label="攻略正文" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="10"
          maxlength="5000"
          show-word-limit
          placeholder="写下对线思路、技能连招、出装符文或团战站位…"
        />
      </el-form-item>
      <div class="form-tip">
        保存后为草稿状态，可在“我的攻略”中提交审核；管理员审核通过后会展示在攻略社区。
      </div>
    </el-form>
    <div class="dialog-actions">
      <button class="btn ghost" @click="$emit('update:modelValue', false)">取消</button>
      <button class="btn primary" :disabled="saving" @click="submit">
        {{ saving ? '保存中…' : editing ? '保存修改' : '保存草稿' }}
      </button>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { guideApi } from '../api'
import { apiMessage } from '../api/http'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  guide: { type: Object, default: null },
  heroes: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const editing = ref(false)
const form = reactive({
  championId: null,
  title: '',
  content: ''
})

const rules = {
  championId: [{ required: true, message: '请选择关联英雄', trigger: 'change' }],
  title: [{ required: true, message: '请输入攻略标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入攻略正文', trigger: 'blur' }]
}

watch(
  () => [props.modelValue, props.guide],
  ([visible]) => {
    if (!visible) {
      return
    }
    editing.value = Boolean(props.guide?.id)
    form.championId = props.guide?.championId ?? null
    form.title = props.guide?.title || ''
    form.content = props.guide?.content || ''
    if (formRef.value) {
      formRef.value.clearValidate()
    }
  },
  { immediate: true }
)

async function submit() {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }
  saving.value = true
  const payload = {
    championId: form.championId,
    title: form.title.trim(),
    content: form.content.trim()
  }
  try {
    const { data } = editing.value
      ? await guideApi.update(props.guide.id, payload)
      : await guideApi.create(payload)
    ElMessage.success(editing.value ? '攻略已更新' : '攻略草稿已保存')
    emit('saved', data)
    emit('update:modelValue', false)
  } catch (error) {
    ElMessage.error(apiMessage(error, '保存攻略失败'))
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 6px;
}

.form-tip {
  font-size: 12px;
  color: #7d8899;
  border-left: 3px solid var(--gold-dim);
  padding-left: 10px;
  line-height: 1.7;
}
</style>
