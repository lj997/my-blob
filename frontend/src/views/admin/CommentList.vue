<template>
  <div class="comment-list">
    <div class="page-header">
      <h2 class="page-title">评论管理</h2>
      <div class="filter-tabs">
        <button
          @click="filterBy = 'all'"
          :class="['tab-btn', { active: filterBy === 'all' }]"
        >
          全部
        </button>
        <button
          @click="filterBy = 'pending'"
          :class="['tab-btn', { active: filterBy === 'pending' }]"
        >
          待审核
          <span v-if="pendingCount > 0" class="badge badge-danger">{{ pendingCount }}</span>
        </button>
      </div>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>文章</th>
          <th>昵称</th>
          <th>内容</th>
          <th>状态</th>
          <th>时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="comment in comments" :key="comment.id">
          <td class="article-title">{{ comment.articleTitle }}</td>
          <td>{{ comment.nickname || '匿名用户' }}</td>
          <td class="comment-content">{{ truncate(comment.content, 50) }}</td>
          <td>
            <span :class="['badge', comment.approved ? 'badge-success' : 'badge-warning']">
              {{ comment.approved ? '已通过' : '待审核' }}
            </span>
          </td>
          <td>{{ formatDate(comment.createdAt) }}</td>
          <td class="actions">
            <button
              v-if="!comment.approved"
              @click="approveComment(comment)"
              class="btn btn-success btn-sm"
            >
              通过
            </button>
            <button @click="deleteComment(comment)" class="btn btn-danger btn-sm">
              删除
            </button>
          </td>
        </tr>
      </tbody>
    </table>
    
    <div v-if="comments.length === 0 && !loading" class="empty-state">
      {{ filterBy === 'pending' ? '暂无待审核评论' : '暂无评论' }}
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
import { ref, computed, watch, onMounted } from 'vue'
import { useStore } from 'vuex'
import { commentApi } from '@/api/services'

export default {
  name: 'CommentList',
  setup() {
    const store = useStore()
    
    const comments = ref([])
    const loading = ref(true)
    const page = ref(0)
    const size = ref(10)
    const totalPages = ref(0)
    const filterBy = ref('all')
    
    const pendingCount = computed(() => store.getters.pendingComments)
    
    const fetchComments = async () => {
      loading.value = true
      try {
        const params = {
          page: page.value,
          size: size.value
        }
        if (filterBy.value === 'pending') {
          params.pending = true
        }
        
        const response = await commentApi.getAdminComments(params)
        comments.value = response.data.content
        totalPages.value = response.data.totalPages
      } catch (error) {
        console.error('Failed to fetch comments:', error)
      } finally {
        loading.value = false
      }
    }
    
    const fetchPendingCount = async () => {
      try {
        const response = await commentApi.getAdminComments({ page: 0, size: 1, pending: true })
        store.dispatch('updatePendingComments', response.data.totalElements || 0)
      } catch (error) {
        console.error('Failed to fetch pending count:', error)
      }
    }
    
    const approveComment = async (comment) => {
      if (!confirm(`确定要通过该评论吗？`)) {
        return
      }
      
      try {
        await commentApi.approveComment(comment.id)
        fetchComments()
        fetchPendingCount()
      } catch (error) {
        alert(error.response?.data?.message || '操作失败')
      }
    }
    
    const deleteComment = async (comment) => {
      if (!confirm(`确定要删除该评论吗？`)) {
        return
      }
      
      try {
        await commentApi.deleteComment(comment.id)
        fetchComments()
        if (!comment.approved) {
          fetchPendingCount()
        }
      } catch (error) {
        alert(error.response?.data?.message || '删除失败')
      }
    }
    
    const changePage = (newPage) => {
      if (newPage >= 0 && newPage < totalPages.value) {
        page.value = newPage
        fetchComments()
      }
    }
    
    const truncate = (text, length) => {
      if (!text) return ''
      return text.length > length ? text.substring(0, length) + '...' : text
    }
    
    const formatDate = (dateStr) => {
      return new Date(dateStr).toLocaleString('zh-CN')
    }
    
    watch(filterBy, () => {
      page.value = 0
      fetchComments()
    })
    
    onMounted(() => {
      fetchComments()
      fetchPendingCount()
    })
    
    return {
      comments,
      loading,
      page,
      totalPages,
      filterBy,
      pendingCount,
      approveComment,
      deleteComment,
      changePage,
      truncate,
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

.filter-tabs {
  display: flex;
  gap: 0.5rem;
}

.tab-btn {
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  background: white;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.tab-btn:hover {
  background: #f0f0f0;
}

.tab-btn.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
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

.article-title {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.comment-content {
  max-width: 300px;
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
