<template>
  <div class="login-container">
    <div class="card login-card">
      <h2 class="page-title">管理员登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            class="form-control"
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input
            type="password"
            id="password"
            v-model="form.password"
            class="form-control"
            placeholder="请输入密码"
            required
          />
        </div>
        <div v-if="error" class="alert alert-danger">{{ error }}</div>
        <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <p class="hint">默认账号: admin / admin123</p>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useStore } from 'vuex'
import { useRouter, useRoute } from 'vue-router'
import { authApi } from '@/api/services'

export default {
  name: 'Login',
  setup() {
    const store = useStore()
    const router = useRouter()
    const route = useRoute()
    
    const form = ref({
      username: '',
      password: ''
    })
    const error = ref('')
    const loading = ref(false)
    
    const handleLogin = async () => {
      error.value = ''
      loading.value = true
      
      try {
        const response = await authApi.login(form.value)
        if (response.data.success) {
          store.dispatch('login', response.data.nickname)
          const redirect = route.query.redirect || '/admin/articles'
          router.push(redirect)
        }
      } catch (err) {
        error.value = err.response?.data?.message || '登录失败'
      } finally {
        loading.value = false
      }
    }
    
    return {
      form,
      error,
      loading,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

.login-card {
  width: 100%;
  max-width: 400px;
}

.page-title {
  text-align: center;
  margin-bottom: 1.5rem;
}

.btn-block {
  width: 100%;
}

.hint {
  text-align: center;
  margin-top: 1rem;
  color: #999;
  font-size: 0.85rem;
}
</style>
