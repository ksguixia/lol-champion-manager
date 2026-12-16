<template>
  <el-dialog
    :model-value="modelValue"
    :title="editing ? '编辑英雄' : '新增英雄'"
    width="620px"
    class="lol-dialog"
    append-to-body
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <div class="form-grid">
        <el-form-item label="英雄名称" prop="name">
          <el-input v-model="form.name" maxlength="50" placeholder="如：亚索" />
        </el-form-item>
        <el-form-item label="英雄称号" prop="title">
          <el-input v-model="form.title" maxlength="80" placeholder="如：疾风剑豪" />
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="所属地区" prop="forceId">
          <el-select v-model="form.forceId" placeholder="请选择地区" style="width: 100%">
            <el-option v-for="item in meta.forces" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主要定位" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择定位" style="width: 100%">
            <el-option v-for="item in meta.roles" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="推荐分路" prop="laneId">
          <el-select v-model="form.laneId" placeholder="请选择分路" style="width: 100%">
            <el-option v-for="item in meta.lanes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item :label="`操作难度：${form.difficulty} / 10`" prop="difficulty">
          <el-slider v-model="form.difficulty" :min="1" :max="10" :step="1" show-stops />
        </el-form-item>
      </div>
      <el-form-item label="图片标识（Data Dragon CID，可选）" prop="cid">
        <el-input v-model="form.cid" maxlength="50" placeholder="如：Yasuo；留空会自动生成" />
        <div class="form-hint">用于加载英雄原画与头像，需与 Riot Data Dragon 中的英文标识一致。</div>
      </el-form-item>
      <el-form-item label="英雄简介" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="1000"
          show-word-limit
          placeholder="简单描述该英雄的特点与玩法…"
        />
      </el-form-item>
    </el-form>
    <div class="dialog-actions">
      <button class="btn ghost" @click="$emit('update:modelValue', false)">取消</button>
      <button class="btn primary" :disabled="saving" @click="submit">
        {{ saving ? '保存中…' : '保存英雄' }}
      </button>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { heroApi } from '../api'
import { apiMessage } from '../api/http'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  hero: { type: Object, default: null },
  meta: { type: Object, required: true }
})

const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const editing = ref(false)

const form = reactive({
  cid: '',
  name: '',
  title: '',
  forceId: null,
  roleId: null,
  laneId: null,
  difficulty: 4,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入英雄名称', trigger: 'blur' }],
  forceId: [{ required: true, message: '请选择所属地区', trigger: 'change' }],
  roleId: [{ required: true, message: '请选择英雄定位', trigger: 'change' }],
  laneId: [{ required: true, message: '请选择推荐分路', trigger: 'change' }],
  cid: [
    {
      pattern: /^[A-Za-z0-9_]*$/,
      message: '图片标识只能包含字母、数字和下划线',
      trigger: 'blur'
    }
  ]
}

watch(
  () => [props.modelValue, props.hero],
  ([visible]) => {
    if (!visible) {
      return
    }
    editing.value = Boolean(props.hero?.id)
    form.cid = props.hero?.cid || ''
    form.name = props.hero?.name || ''
    form.title = props.hero?.title || ''
    form.forceId = props.hero?.forceId ?? props.meta.forces?.[0]?.id ?? null
    form.roleId = props.hero?.roleId ?? props.meta.roles?.[0]?.id ?? null
    form.laneId = props.hero?.laneId ?? props.meta.lanes?.[0]?.id ?? null
    form.difficulty = props.hero?.difficulty ?? 4
    form.description = props.hero?.description || ''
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
    cid: form.cid.trim() || null,
    name: form.name.trim(),
    title: form.title.trim() || null,
    forceId: form.forceId,
    roleId: form.roleId,
    laneId: form.laneId,
    difficulty: form.difficulty,
    description: form.description.trim() || null
  }
  try {
    const { data } = editing.value
      ? await heroApi.update(props.hero.id, payload)
      : await heroApi.create(payload)
    ElMessage.success(editing.value ? '英雄信息已更新' : '英雄已创建')
    emit('saved', data)
    emit('update:modelValue', false)
  } catch (error) {
    ElMessage.error(apiMessage(error, '保存英雄失败'))
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.form-hint {
  font-size: 11px;
  color: #6b7789;
  line-height: 1.5;
  margin-top: 4px;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 6px;
}

@media (max-width: 600px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
