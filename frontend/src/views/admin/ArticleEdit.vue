<template>
  <div class="article-edit">
    <div class="page-header">
      <h2 class="page-title">{{ isEdit ? '编辑文章' : '新建文章' }}</h2>
      <router-link to="/admin/articles" class="btn btn-secondary">
        返回列表
      </router-link>
    </div>
    
    <div class="form-layout">
      <form @submit.prevent="submitForm" class="main-form">
        <div class="form-group">
          <label for="title">标题 *</label>
          <input
            type="text"
            id="title"
            v-model="form.title"
            class="form-control"
            placeholder="请输入文章标题"
            required
          />
        </div>
        
        <div class="form-group">
          <label for="summary">摘要</label>
          <textarea
            id="summary"
            v-model="form.summary"
            class="form-control"
            placeholder="请输入文章摘要（可选）"
            rows="2"
          ></textarea>
        </div>
        
        <div class="form-group">
          <label for="category">分类</label>
          <select id="category" v-model="form.categoryId" class="form-control">
            <option :value="null">无分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label>标签</label>
          <div class="tag-input-wrapper">
            <div class="selected-tags">
              <span v-for="tag in selectedTags" :key="tag" class="badge badge-info tag-item">
                {{ tag }}
                <button type="button" @click="removeTag(tag)" class="tag-remove">&times;</button>
              </span>
            </div>
            <input
              type="text"
              v-model="newTag"
              @keydown.enter.prevent="addTag"
              placeholder="输入标签后按回车添加"
              class="form-control tag-input"
            />
          </div>
          <div class="available-tags" v-if="availableTags.length > 0">
            <span class="hint">可用标签：</span>
            <span
              v-for="tag in availableTags"
              :key="tag.id"
              class="badge badge-secondary tag-suggest"
              @click="selectTag(tag.name)"
            >
              {{ tag.name }}
            </span>
          </div>
        </div>
        
        <div class="form-group">
          <label for="content">正文 * (支持 Markdown)</label>
          <div class="editor-layout">
            <textarea
              id="content"
              v-model="form.content"
              class="form-control textarea editor"
              placeholder="请输入文章正文（支持 Markdown 语法）"
              rows="15"
              required
            ></textarea>
            <div class="preview-panel">
              <div class="preview-header">预览</div>
              <div class="preview-content" v-html="renderedContent"></div>
            </div>
          </div>
        </div>
        
        <div class="form-group">
          <label class="checkbox-label">
            <input type="checkbox" v-model="form.published" />
            <span>发布文章</span>
          </label>
        </div>
        
        <div v-if="message" :class="['alert', success ? 'alert-success' : 'alert-danger']">
          {{ message }}
        </div>
        
        <div class="form-actions">
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '保存中...' : '保存文章' }}
          </button>
          <router-link to="/admin/articles" class="btn btn-secondary">
            取消
          </router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { marked } from 'marked'
import { articleApi, categoryApi, tagApi } from '@/api/services'

export default {
  name: 'ArticleEdit',
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const isEdit = computed(() => !!route.params.id)
    
    const form = ref({
      title: '',
      summary: '',
      content: '',
      categoryId: null,
      published: true
    })
    const categories = ref([])
    const availableTags = ref([])
    const selectedTags = ref([])
    const newTag = ref('')
    const loading = ref(false)
    const submitting = ref(false)
    const message = ref('')
    const success = ref(false)
    
    const renderedContent = computed(() => {
      if (!form.value.content) return ''
      return marked.parse(form.value.content)
    })
    
    const fetchCategories = async () => {
      try {
        const response = await categoryApi.getAdminCategories()
        categories.value = response.data
      } catch (error) {
        console.error('Failed to fetch categories:', error)
      }
    }
    
    const fetchTags = async () => {
      try {
        const response = await tagApi.getAdminTags()
        availableTags.value = response.data
      } catch (error) {
        console.error('Failed to fetch tags:', error)
      }
    }
    
    const fetchArticle = async () => {
      if (!isEdit.value) return
      
      loading.value = true
      try {
        const response = await articleApi.getArticle(parseInt(route.params.id))
        const article = response.data
        form.value = {
          title: article.title,
          summary: article.summary || '',
          content: article.content,
          categoryId: article.category?.id || null,
          published: article.published
        }
        selectedTags.value = article.tags ? article.tags.map(t => t.name) : []
      } catch (error) {
        message.value = '加载文章失败'
        success.value = false
      } finally {
        loading.value = false
      }
    }
    
    const addTag = () => {
      const tag = newTag.value.trim()
      if (tag && !selectedTags.value.includes(tag)) {
        selectedTags.value.push(tag)
      }
      newTag.value = ''
    }
    
    const removeTag = (tag) => {
      selectedTags.value = selectedTags.value.filter(t => t !== tag)
    }
    
    const selectTag = (tagName) => {
      if (!selectedTags.value.includes(tagName)) {
        selectedTags.value.push(tagName)
      }
    }
    
    const submitForm = async () => {
      if (!form.value.title.trim() || !form.value.content.trim()) {
        message.value = '标题和正文不能为空'
        success.value = false
        return
      }
      
      submitting.value = true
      message.value = ''
      
      try {
        const data = {
          title: form.value.title,
          summary: form.value.summary,
          content: form.value.content,
          categoryId: form.value.categoryId,
          tagNames: selectedTags.value,
          published: form.value.published
        }
        
        let response
        if (isEdit.value) {
          response = await articleApi.updateArticle(parseInt(route.params.id), data)
        } else {
          response = await articleApi.createArticle(data)
        }
        
        if (response.data.success) {
          message.value = isEdit.value ? '文章更新成功' : '文章创建成功'
          success.value = true
          
          setTimeout(() => {
            router.push('/admin/articles')
          }, 1000)
        }
      } catch (error) {
        message.value = error.response?.data?.message || '保存失败'
        success.value = false
      } finally {
        submitting.value = false
      }
    }
    
    onMounted(() => {
      fetchCategories()
      fetchTags()
      fetchArticle()
    })
    
    return {
      isEdit,
      form,
      categories,
      availableTags,
      selectedTags,
      newTag,
      loading,
      submitting,
      message,
      success,
      renderedContent,
      addTag,
      removeTag,
      selectTag,
      submitForm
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

.form-layout {
  max-width: 100%;
}

.editor-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.editor {
  font-family: 'Courier New', monospace;
  min-height: 400px;
  resize: none;
}

.preview-panel {
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.preview-header {
  background: #f8f9fa;
  padding: 0.75rem;
  border-bottom: 1px solid #ddd;
  font-weight: 600;
  color: #666;
}

.preview-content {
  flex: 1;
  padding: 1rem;
  overflow-y: auto;
  max-height: 400px;
  line-height: 1.8;
}

.preview-content :deep(h1),
.preview-content :deep(h2),
.preview-content :deep(h3) {
  margin-top: 1rem;
  margin-bottom: 0.5rem;
}

.preview-content :deep(p) {
  margin-bottom: 0.75rem;
}

.preview-content :deep(code) {
  background: #f5f5f5;
  padding: 0.1rem 0.3rem;
  border-radius: 3px;
  font-size: 0.9em;
}

.preview-content :deep(pre) {
  background: #282c34;
  color: #abb2bf;
  padding: 0.75rem;
  border-radius: 4px;
  overflow-x: auto;
  margin-bottom: 0.75rem;
}

.preview-content :deep(pre code) {
  background: none;
  padding: 0;
  color: inherit;
}

.tag-input-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  min-height: 42px;
}

.tag-input-wrapper:focus-within {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.tag-remove {
  background: none;
  border: none;
  color: white;
  cursor: pointer;
  font-size: 1rem;
  padding: 0;
  line-height: 1;
}

.tag-remove:hover {
  opacity: 0.7;
}

.tag-input {
  flex: 1;
  min-width: 150px;
  border: none;
  outline: none;
  padding: 0.25rem 0;
}

.tag-input::placeholder {
  color: #999;
}

.available-tags {
  margin-top: 0.5rem;
}

.available-tags .hint {
  color: #999;
  font-size: 0.85rem;
  margin-right: 0.5rem;
}

.tag-suggest {
  cursor: pointer;
  margin-right: 0.25rem;
  transition: background 0.2s;
}

.tag-suggest:hover {
  background: #667eea;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1.5rem;
}
</style>
