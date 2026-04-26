<template>
  <div class="article-detail">
    <button @click="goBack" class="btn btn-secondary mb-3">
      ← 返回列表
    </button>
    
    <div v-if="loading" class="card">
      <p>加载中...</p>
    </div>
    
    <div v-else-if="article" class="card">
      <h1 class="article-title">{{ article.title }}</h1>
      <div class="article-meta">
        <span>发布于: {{ formatDate(article.createdAt) }}</span>
        <span>阅读: {{ article.viewCount }}</span>
        <span v-if="article.category">分类: {{ article.category.name }}</span>
      </div>
      <div class="article-tags" v-if="article.tags && article.tags.length > 0">
        <span
          v-for="tag in article.tags"
          :key="tag.id"
          class="badge badge-info"
        >
          {{ tag.name }}
        </span>
      </div>
      <hr />
      <div class="article-content" v-html="renderedContent"></div>
    </div>
    
    <div v-else class="card">
      <p>文章不存在</p>
    </div>
    
    <div v-if="article" class="comments-section card mt-4">
      <h3>评论 ({{ comments.length }})</h3>
      
      <div v-if="comments.length === 0" class="no-comments">
        暂无评论，快来发表第一条评论吧！
      </div>
      
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-header">
          <span class="comment-nickname">{{ comment.nickname || '匿名用户' }}</span>
          <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
        </div>
        <div class="comment-content">{{ comment.content }}</div>
      </div>
      
      <hr />
      
      <div class="comment-form">
        <h4>发表评论</h4>
        <form @submit.prevent="submitComment">
          <div class="form-group">
            <label for="nickname">昵称 (可选，匿名用户)</label>
            <input
              type="text"
              id="nickname"
              v-model="commentForm.nickname"
              class="form-control"
              placeholder="请输入昵称"
            />
          </div>
          <div class="form-group">
            <label for="content">评论内容 *</label>
            <textarea
              id="content"
              v-model="commentForm.content"
              class="form-control textarea"
              placeholder="请输入评论内容"
              rows="3"
              required
            ></textarea>
          </div>
          <div v-if="submitMessage" :class="['alert', submitSuccess ? 'alert-success' : 'alert-danger']">
            {{ submitMessage }}
          </div>
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中...' : '提交评论' }}
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { marked } from 'marked'
import { articleApi, commentApi } from '@/api/services'

export default {
  name: 'ArticleDetail',
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const article = ref(null)
    const comments = ref([])
    const loading = ref(true)
    const submitting = ref(false)
    const submitMessage = ref('')
    const submitSuccess = ref(false)
    
    const commentForm = ref({
      nickname: '',
      content: ''
    })
    
    const renderedContent = computed(() => {
      if (!article.value || !article.value.content) return ''
      return marked.parse(article.value.content)
    })
    
    const fetchArticle = async () => {
      const id = parseInt(route.params.id)
      if (!id) return
      
      loading.value = true
      try {
        const response = await articleApi.getPublishedArticle(id)
        article.value = response.data
        
        const commentsResponse = await commentApi.getComments(id)
        comments.value = commentsResponse.data
      } catch (error) {
        console.error('Failed to fetch article:', error)
      } finally {
        loading.value = false
      }
    }
    
    const submitComment = async () => {
      if (!commentForm.value.content.trim()) return
      
      submitting.value = true
      submitMessage.value = ''
      
      try {
        const response = await commentApi.createComment(article.value.id, commentForm.value)
        if (response.data.success) {
          submitSuccess.value = true
          submitMessage.value = '评论提交成功，等待审核通过后将显示'
          commentForm.value = { nickname: '', content: '' }
          
          setTimeout(() => {
            submitMessage.value = ''
          }, 3000)
        }
      } catch (error) {
        submitSuccess.value = false
        submitMessage.value = error.response?.data?.message || '提交失败'
      } finally {
        submitting.value = false
      }
    }
    
    const goBack = () => {
      router.push('/')
    }
    
    const formatDate = (dateStr) => {
      return new Date(dateStr).toLocaleString('zh-CN')
    }
    
    onMounted(() => {
      fetchArticle()
    })
    
    return {
      article,
      comments,
      loading,
      submitting,
      submitMessage,
      submitSuccess,
      commentForm,
      renderedContent,
      fetchArticle,
      submitComment,
      goBack,
      formatDate
    }
  }
}
</script>

<style scoped>
.article-detail {
  max-width: 900px;
  margin: 0 auto;
}

.article-title {
  font-size: 1.8rem;
  margin-bottom: 1rem;
  color: #333;
}

.article-meta {
  font-size: 0.9rem;
  color: #999;
  margin-bottom: 1rem;
  display: flex;
  gap: 1.5rem;
}

.article-tags {
  margin-bottom: 1rem;
}

.article-content {
  line-height: 1.8;
  font-size: 1rem;
}

.article-content :deep(h1),
.article-content :deep(h2),
.article-content :deep(h3),
.article-content :deep(h4),
.article-content :deep(h5),
.article-content :deep(h6) {
  margin-top: 1.5rem;
  margin-bottom: 1rem;
  font-weight: bold;
}

.article-content :deep(h1) { font-size: 1.5rem; }
.article-content :deep(h2) { font-size: 1.3rem; }
.article-content :deep(h3) { font-size: 1.2rem; }

.article-content :deep(p) {
  margin-bottom: 1rem;
}

.article-content :deep(code) {
  background: #f5f5f5;
  padding: 0.2rem 0.4rem;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
}

.article-content :deep(pre) {
  background: #282c34;
  color: #abb2bf;
  padding: 1rem;
  border-radius: 8px;
  overflow-x: auto;
  margin-bottom: 1rem;
}

.article-content :deep(pre code) {
  background: none;
  padding: 0;
  color: inherit;
}

.article-content :deep(blockquote) {
  border-left: 4px solid #667eea;
  padding-left: 1rem;
  margin: 1rem 0;
  color: #666;
}

.article-content :deep(ul),
.article-content :deep(ol) {
  margin-bottom: 1rem;
  padding-left: 2rem;
}

.article-content :deep(li) {
  margin-bottom: 0.5rem;
}

.article-content :deep(a) {
  color: #667eea;
  text-decoration: none;
}

.article-content :deep(a:hover) {
  text-decoration: underline;
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: 4px;
}

.article-content :deep(hr) {
  border: none;
  border-top: 1px solid #ddd;
  margin: 1.5rem 0;
}

.article-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1rem;
}

.article-content :deep(th),
.article-content :deep(td) {
  border: 1px solid #ddd;
  padding: 0.5rem;
  text-align: left;
}

.article-content :deep(th) {
  background: #f5f5f5;
  font-weight: bold;
}

.comments-section {
  margin-top: 2rem;
}

.comments-section h3 {
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #667eea;
}

.no-comments {
  text-align: center;
  color: #999;
  padding: 2rem;
}

.comment-item {
  padding: 1rem;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  margin-bottom: 0.5rem;
}

.comment-nickname {
  font-weight: bold;
  color: #667eea;
}

.comment-date {
  font-size: 0.85rem;
  color: #999;
  margin-left: 1rem;
}

.comment-content {
  color: #555;
  line-height: 1.6;
}

.comment-form {
  margin-top: 1rem;
}

.comment-form h4 {
  margin-bottom: 1rem;
}
</style>
