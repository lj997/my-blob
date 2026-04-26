<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2>管理后台</h2>
        <p class="user-info">欢迎，{{ nickname }}</p>
      </div>
      <nav class="sidebar-nav">
        <router-link to="/admin/articles" class="nav-item" active-class="active">
          <span>文章管理</span>
        </router-link>
        <router-link to="/admin/categories" class="nav-item" active-class="active">
          <span>分类管理</span>
        </router-link>
        <router-link to="/admin/tags" class="nav-item" active-class="active">
          <span>标签管理</span>
        </router-link>
        <router-link to="/admin/comments" class="nav-item" active-class="active">
          <span>评论管理</span>
          <span v-if="pendingComments > 0" class="badge badge-danger">{{ pendingComments }}</span>
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <router-link to="/" class="nav-item">
          <span>返回前台</span>
        </router-link>
      </div>
    </aside>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { authApi } from '@/api/services'

export default {
  name: 'AdminLayout',
  setup() {
    const store = useStore()
    
    const nickname = computed(() => store.getters.userNickname)
    const pendingComments = computed(() => store.getters.pendingComments)
    
    const fetchStats = async () => {
      try {
        const response = await authApi.getStats()
        store.dispatch('updatePendingComments', response.data.pendingComments)
      } catch (error) {
        console.error('Failed to fetch stats:', error)
      }
    }
    
    onMounted(() => {
      fetchStats()
    })
    
    return {
      nickname,
      pendingComments
    }
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: calc(100vh - 130px);
}

.sidebar {
  width: 250px;
  background: #2c3e50;
  color: white;
  display: flex;
  flex-direction: column;
  border-radius: 8px;
  margin-right: 1rem;
}

.sidebar-header {
  padding: 1.5rem;
  border-bottom: 1px solid #34495e;
}

.sidebar-header h2 {
  margin: 0 0 0.5rem 0;
  font-size: 1.2rem;
}

.user-info {
  font-size: 0.9rem;
  color: #95a5a6;
  margin: 0;
}

.sidebar-nav {
  flex: 1;
  padding: 1rem 0;
}

.nav-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1rem 1.5rem;
  color: #bdc3c7;
  text-decoration: none;
  transition: background 0.3s, color 0.3s;
}

.nav-item:hover,
.nav-item.active {
  background: #34495e;
  color: white;
}

.sidebar-footer {
  padding: 1rem 0;
  border-top: 1px solid #34495e;
}

.main-content {
  flex: 1;
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
}
</style>
