<template>
  <div class="home-container">
    <div class="sidebar">
      <div class="card">
        <h3 class="sidebar-title">分类</h3>
        <ul class="sidebar-list">
          <li>
            <a @click="filterByCategory(null)" :class="{ active: !currentCategoryId }">全部文章</a>
          </li>
          <li v-for="category in categories" :key="category.id">
            <a @click="filterByCategory(category.id)" :class="{ active: currentCategoryId === category.id }">
              {{ category.name }} ({{ category.articleCount }})
            </a>
          </li>
        </ul>
      </div>
      <div class="card">
        <h3 class="sidebar-title">标签</h3>
        <div class="tag-cloud">
          <span
            v-for="tag in tags"
            :key="tag.id"
            class="badge badge-info tag-item"
            :class="{ active: currentTagId === tag.id }"
            @click="filterByTag(tag.id)"
          >
            {{ tag.name }} ({{ tag.articleCount }})
          </span>
        </div>
        <button v-if="currentTagId" @click="clearTagFilter" class="btn btn-secondary btn-sm mt-2">
          清除标签筛选
        </button>
      </div>
    </div>
    
    <div class="main-content">
      <h2 class="page-title">
        {{ currentCategoryName ? currentCategoryName : (currentTagId ? `标签: ${currentTagName}` : '最新文章') }}
      </h2>
      
      <div v-if="articles.length === 0" class="card">
        <p>暂无文章</p>
      </div>
      
      <div v-for="article in articles" :key="article.id" class="card article-card">
        <h3 class="article-title" @click="goToArticle(article.id)">{{ article.title }}</h3>
        <div class="article-meta">
          <span>发布于: {{ formatDate(article.createdAt) }}</span>
          <span>阅读: {{ article.viewCount }}</span>
          <span v-if="article.category">分类: {{ article.category.name }}</span>
        </div>
        <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
        <div class="article-tags" v-if="article.tags && article.tags.length > 0">
          <span
            v-for="tag in article.tags"
            :key="tag.id"
            class="badge badge-info"
          >
            {{ tag.name }}
          </span>
        </div>
        <button class="btn btn-primary mt-2" @click="goToArticle(article.id)">
          阅读全文
        </button>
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
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { articleApi, categoryApi, tagApi } from '@/api/services'

export default {
  name: 'Home',
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const articles = ref([])
    const categories = ref([])
    const tags = ref([])
    const page = ref(0)
    const size = ref(10)
    const totalPages = ref(0)
    const currentCategoryId = ref(null)
    const currentTagId = ref(null)
    
    const currentCategoryName = computed(() => {
      if (!currentCategoryId.value) return ''
      const category = categories.value.find(c => c.id === currentCategoryId.value)
      return category ? category.name : ''
    })
    
    const currentTagName = computed(() => {
      if (!currentTagId.value) return ''
      const tag = tags.value.find(t => t.id === currentTagId.value)
      return tag ? tag.name : ''
    })
    
    const fetchArticles = async () => {
      try {
        const params = { page: page.value, size: size.value }
        if (currentCategoryId.value) {
          params.categoryId = currentCategoryId.value
        } else if (currentTagId.value) {
          params.tagId = currentTagId.value
        }
        
        const response = await articleApi.getPublishedArticles(params)
        articles.value = response.data.content
        totalPages.value = response.data.totalPages
      } catch (error) {
        console.error('Failed to fetch articles:', error)
      }
    }
    
    const fetchCategories = async () => {
      try {
        const response = await categoryApi.getCategories()
        categories.value = response.data
      } catch (error) {
        console.error('Failed to fetch categories:', error)
      }
    }
    
    const fetchTags = async () => {
      try {
        const response = await tagApi.getTags()
        tags.value = response.data
      } catch (error) {
        console.error('Failed to fetch tags:', error)
      }
    }
    
    const filterByCategory = (categoryId) => {
      currentCategoryId.value = categoryId
      currentTagId.value = null
      page.value = 0
      fetchArticles()
    }
    
    const filterByTag = (tagId) => {
      currentTagId.value = tagId
      currentCategoryId.value = null
      page.value = 0
      fetchArticles()
    }
    
    const clearTagFilter = () => {
      currentTagId.value = null
      page.value = 0
      fetchArticles()
    }
    
    const changePage = (newPage) => {
      if (newPage >= 0 && newPage < totalPages.value) {
        page.value = newPage
        fetchArticles()
      }
    }
    
    const goToArticle = (id) => {
      router.push(`/article/${id}`)
    }
    
    const formatDate = (dateStr) => {
      return new Date(dateStr).toLocaleDateString('zh-CN')
    }
    
    onMounted(() => {
      fetchCategories()
      fetchTags()
      fetchArticles()
    })
    
    watch(() => route.query, () => {
      if (route.query.categoryId) {
        currentCategoryId.value = parseInt(route.query.categoryId)
        currentTagId.value = null
      } else if (route.query.tagId) {
        currentTagId.value = parseInt(route.query.tagId)
        currentCategoryId.value = null
      }
      fetchArticles()
    }, { immediate: true })
    
    return {
      articles,
      categories,
      tags,
      page,
      totalPages,
      currentCategoryId,
      currentTagId,
      currentCategoryName,
      currentTagName,
      filterByCategory,
      filterByTag,
      clearTagFilter,
      changePage,
      goToArticle,
      formatDate
    }
  }
}
</script>

<style scoped>
.home-container {
  display: flex;
  gap: 2rem;
}

.sidebar {
  width: 280px;
  flex-shrink: 0;
}

.main-content {
  flex: 1;
}

.sidebar-title {
  font-size: 1.1rem;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #667eea;
}

.sidebar-list {
  list-style: none;
}

.sidebar-list li {
  margin-bottom: 0.5rem;
}

.sidebar-list a {
  display: block;
  padding: 0.5rem;
  color: #666;
  text-decoration: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.sidebar-list a:hover,
.sidebar-list a.active {
  background: #f0f2ff;
  color: #667eea;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  cursor: pointer;
  transition: transform 0.2s;
}

.tag-item:hover {
  transform: scale(1.05);
}

.tag-item.active {
  background: #764ba2;
}

.article-card {
  transition: transform 0.2s, box-shadow 0.2s;
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.article-title {
  font-size: 1.3rem;
  margin-bottom: 0.75rem;
  color: #333;
  cursor: pointer;
}

.article-title:hover {
  color: #667eea;
}

.article-meta {
  font-size: 0.85rem;
  color: #999;
  margin-bottom: 0.75rem;
  display: flex;
  gap: 1rem;
}

.article-summary {
  color: #666;
  margin-bottom: 1rem;
  line-height: 1.8;
}

.article-tags {
  margin-bottom: 1rem;
}

.btn-sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.8rem;
}
</style>
