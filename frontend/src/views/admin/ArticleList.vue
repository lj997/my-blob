<template>
  <div class="article-list">
    <div class="page-header">
      <h2 class="page-title">文章管理</h2>
      <router-link to="/admin/articles/new" class="btn btn-primary">
        + 新建文章
      </router-link>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>标题</th>
          <th>分类</th>
          <th>阅读量</th>
          <th>状态</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="article in articles" :key="article.id">
          <td>{{ article.title }}</td>
          <td>{{ article.category?.name || '未分类' }}</td>
          <td>{{ article.viewCount }}</td>
          <td>
            <span :class="['badge', article.published ? 'badge-success' : 'badge-warning']">
              {{ article.published ? '已发布' : '草稿' }}
            </span>
          </td>
          <td>{{ formatDate(article.createdAt) }}</td>
          <td class="actions">
            <router-link :to="`/admin/articles/edit/${article.id}`" class="btn btn-secondary btn-sm">
              编辑
            </router-link>
            <button @click="deleteArticle(article)" class="btn btn-danger btn-sm">
              删除
            </button>
          </td>
        </tr>
      </tbody>
    </table>
    
    <div v-if="articles.length === 0 && !loading" class="empty-state">
      暂无文章，<router-link to="/admin/articles/new">点击创建</router-link>
    </div>
    
    <div v-if="totalPages > 1" class="pagination">
      <button @click="changePage(page - 1)" :disabled="page === 0">上一页</button>
      <button
        v-for="p in totalPages"
        :key="p"
        @click="changePage(p - 1)"
        :class="{ active: page === p - 1 }"
      >
        {{ p }}
      </button>
      <button @click="changePage(page + 1)" :disabled="page >= totalPages - 1">下一页</button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { articleApi } from '@/api/services'

export default {
  name: 'ArticleList',
  setup() {
    const router = useRouter()
    
    const articles = ref([])
    const loading = ref(true)
    const page = ref(0)
    const size = ref(10)
    const totalPages = ref(0)
    
    const fetchArticles = async () => {
      loading.value = true
      try {
        const response = await articleApi.getAllArticles({
          page: page.value,
          size: size.value
        })
        articles.value = response.data.content
        totalPages.value = response.data.totalPages
      } catch (error) {
        console.error('Failed to fetch articles:', error)
      } finally {
        loading.value = false
      }
    }
    
    const deleteArticle = async (article) => {
      if (!confirm(`确定要删除文章 "${article.title}" 吗？`)) {
        return
      }
      
      try {
        await articleApi.deleteArticle(article.id)
        fetchArticles()
      } catch (error) {
        alert(error.response?.data?.message || '删除失败')
      }
    }
    
    const changePage = (newPage) => {
      if (newPage >= 0 && newPage < totalPages.value) {
        page.value = newPage
        fetchArticles()
      }
    }
    
    const formatDate = (dateStr) => {
      return new Date(dateStr).toLocaleDateString('zh-CN')
    }
    
    onMounted(() => {
      fetchArticles()
    })
    
    return {
      articles,
      loading,
      page,
      totalPages,
      fetchArticles,
      deleteArticle,
      changePage,
      formatDate
    }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.page-title {
  margin: 0;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: #999;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1rem;
}

.data-table th,
.data-table td {
  padding: 1rem;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #495057;
}

.data-table tr:hover {
  background: #f8f9fa;
}

.actions {
  display: flex;
  gap: 0.5rem;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #999;
}

.btn-sm {
  padding: 0.25rem 0.75rem;
  font-size: 0.85rem;
}
</style>
