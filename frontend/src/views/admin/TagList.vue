<template>
  <div class="tag-list">
    <div class="page-header">
      <h2 class="page-title">标签管理</h2>
      <button @click="showCreateModal = true" class="btn btn-primary">
        + 新建标签
      </button>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="tags.length > 0" class="tags-grid">
      <div v-for="tag in tags" :key="tag.id" class="tag-card">
        <div class="tag-info">
          <h3 class="tag-name">{{ tag.name }}</h3>
          <p class="tag-count">{{ tag.articleCount || 0 }} 篇文章</p>
        </div>
        <div class="tag-actions">
          <button
            @click="deleteTag(tag)"
            class="btn btn-danger btn-sm"
            :disabled="tag.articleCount > 0"
            :title="tag.articleCount > 0 ? '该标签关联了文章，无法删除' : '删除标签'"
          >
            删除
          </button>
        </div>
      </div>
    </div>
    
    <div v-else class="empty-state">
      暂无标签，点击上方按钮创建
    </div>
    
    <div v-if="showCreateModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>新建标签</h3>
          <button @click="closeModal" class="close-btn">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label for="tagName">标签名称 *</label>
            <input
              type="text"
              id="tagName"
              v-model="tagForm.name"
              class="form-control"
              placeholder="请输入标签名称"
              required
            />
          </div>
          <div v-if="modalMessage" :class="['alert', modalSuccess ? 'alert-success' : 'alert-danger']">
            {{ modalMessage }}
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn btn-secondary">取消</button>
          <button @click="submitTag" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { tagApi } from '@/api/services'

export default {
  name: 'TagList',
  setup() {
    const tags = ref([])
    const loading = ref(true)
    const showCreateModal = ref(false)
    const submitting = ref(false)
    const modalMessage = ref('')
    const modalSuccess = ref(false)
    
    const tagForm = ref({
      name: ''
    })
    
    const fetchTags = async () => {
      loading.value = true
      try {
        const response = await tagApi.getTags()
        tags.value = response.data
      } catch (error) {
        console.error('Failed to fetch tags:', error)
      } finally {
        loading.value = false
      }
    }
    
    const closeModal = () => {
      showCreateModal.value = false
      tagForm.value = { name: '' }
      modalMessage.value = ''
    }
    
    const submitTag = async () => {
      if (!tagForm.value.name.trim()) {
        modalMessage.value = '请输入标签名称'
        modalSuccess.value = false
        return
      }
      
      submitting.value = true
      modalMessage.value = ''
      
      try {
        const response = await tagApi.createTag(tagForm.value)
        if (response.data.success) {
          modalMessage.value = '标签创建成功'
          modalSuccess.value = true
          
          setTimeout(() => {
            closeModal()
            fetchTags()
          }, 1000)
        }
      } catch (error) {
        modalMessage.value = error.response?.data?.message || '创建失败'
        modalSuccess.value = false
      } finally {
        submitting.value = false
      }
    }
    
    const deleteTag = async (tag) => {
      if (tag.articleCount > 0) {
        alert('该标签关联了文章，无法删除')
        return
      }
      
      if (!confirm(`确定要删除标签 "${tag.name}" 吗？`)) {
        return
      }
      
      try {
        await tagApi.deleteTag(tag.id)
        fetchTags()
      } catch (error) {
        alert(error.response?.data?.message || '删除失败')
      }
    }
    
    onMounted(() => {
      fetchTags()
    })
    
    return {
      tags,
      loading,
      showCreateModal,
      tagForm,
      submitting,
      modalMessage,
      modalSuccess,
      closeModal,
      submitTag,
      deleteTag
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

.tags-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1rem;
}

.tag-card {
  background: white;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: box-shadow 0.2s;
}

.tag-card:hover {
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.tag-name {
  margin: 0 0 0.25rem 0;
  font-size: 1.1rem;
  color: #333;
}

.tag-count {
  margin: 0;
  font-size: 0.85rem;
  color: #999;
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

.btn-sm:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 8px;
  width: 100%;
  max-width: 400px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 1.5rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding: 1.5rem;
  border-top: 1px solid #eee;
}
</style>
