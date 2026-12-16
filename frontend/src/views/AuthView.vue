<template>
  <div class="auth-wrap">
    <div class="auth-card">
      <div class="eyebrow">Summoner's Rift</div>
      <h1>{{ isRegister ? '加入召唤师峡谷' : '欢迎回来' }}</h1>
      <p>{{ isRegister ? '注册一个账号，收藏英雄并投稿你的专属攻略。' : '登录后可以收藏英雄、投稿攻略；管理员可管理英雄数据。' }}</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item v-if="isRegister" label="昵称" prop="displayName">
          <el-input v-model="form.displayName" maxlength="30" placeholder="如何称呼你" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" maxlength="20" placeholder="3-20 位字母、数字或下划线" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            maxlength="32"
            placeholder="至少 6 位"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-form-item v-if="isRegister" label="邮箱（选填）" prop="email">
          <el-input v-model="form.email" maxlength="100" placeholder="用于展示个人资料" />
        </el-form-item>
      </el-form>

      <button class="btn primary auth-submit" :disabled="submitting" @click="submit">
        {{ submitting ? '处理中…' : isRegister ? '注册并登录' : '登录' }}
      </button>

      <div class="auth-switch">
        <template v-if="isRegister">
          已有账号？<router-link :to="{ name: 'login', query: route.query }">去登录</router-link>
        </template>
        <template v-else>
          还没有账号？<router-link :to="{ name: 'register', query: route.query }">立即注册</router-link>
        </template>
      </div>

      <div class="demo-accounts">
        <div>演示账号（点击可快速填入）：</div>
        <div>
          <code>admin / admin123</code> 管理员
          <button class="link-btn" @click="fillAccount('admin', 'admin123')">填入</button>
        </div>
        <div>
          <code>demo / demo123</code> 普通用户
          <button class="link-btn" @click="fillAccount('demo', 'demo123')">填入</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authStore } from '../stores/auth'
import { apiMessage } from '../api/http'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const form = reactive({
  username: '',
  password: '',
  displayName: '',
  email: ''
})

const isRegister = computed(() => route.name === 'register')

const rules = computed(() => {
  const base = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      {
        pattern: /^[A-Za-z0-9_]{3,20}$/,
        message: '用户名需为 3-20 位字母、数字或下划线',
        trigger: 'blur'
      }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
    ]
  }
  if (!isRegister.value) {
    return base
  }
  return {
    ...base,
    displayName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
  }
})

watch(
  () => route.name,
  () => {
    formRef.value?.clearValidate()
  }
)

function fillAccount(username, password) {
  form.username = username
  form.password = password
  if (username === 'admin') {
    form.displayName = '系统管理员'
  } else {
    form.displayName = '峡谷召唤师'
  }
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }
  submitting.value = true
  try {
    if (isRegister.value) {
      await authStore.register({
        username: form.username.trim(),
        password: form.password,
        displayName: form.displayName.trim(),
        email: form.email.trim() || null
      })
      ElMessage.success('注册成功，已自动登录')
    } else {
      await authStore.login({
        username: form.username.trim(),
        password: form.password
      })
      ElMessage.success('登录成功')
    }
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect.startsWith('/') ? redirect : '/')
  } catch (error) {
    ElMessage.error(apiMessage(error, isRegister.value ? '注册失败' : '登录失败'))
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.auth-submit {
  width: 100%;
  padding: 11px 18px;
  font-size: 14px;
  margin-top: 4px;
}

.link-btn {
  background: transparent;
  border: 0;
  color: var(--gold);
  cursor: pointer;
  font-size: 12px;
  text-decoration: underline;
  padding: 0 4px;
}

.link-btn:hover {
  color: var(--gold-2);
}
</style>
