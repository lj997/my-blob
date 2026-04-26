<template>
  <div class="category-list">
    <div class="page-header">
      <h2 class="page-title">分类管理</h2>
      <button @click="showCreateModal = true" class="btn btn-primary">
        + 新建分类
      </button>
    </div>
    
    <div v-if="loading" class="loading">加载中...</div>
    
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>名称</th>
          <th>描述</th>
          <th>文章数量</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="category in categories" :key="category.id">
          <td>{{ category.id }}</td>
          <td>{{ category.name }}</td>
          <td>{{ category.description || '无' }}</td>
          <td>{{ category.articleCount || 0 }}</td>
          <td>{{ formatDate(category.createdAt) }}</td>
          <td class="actions">
            <button @click="editCategory(category)" class="btn btn-secondary btn-sm">
              编辑
            </button>
            <button @click="deleteCategory(category)" class="btn btn-danger btn-sm">
              删除
            </button>
          </td>
        </tr>
      </tbody>
    </table>
    
    <div v-if="categories.length === 0 && !loading" class="empty-state">
      暂无分类，点击上方按钮创建
    </div>
    
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ showCreateModal ? '新建分类' : '编辑分类' }}</h3>
          <button @click="closeModal" class="close-btn">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label for="categoryName">名称 *</label>
            <input
              type="text"
              id="categoryName"
              v-model="categoryForm.name"
              class="form-control"
              placeholder="请输入分类名称"
              required
            />
          </div>
          <div class="form-group">
            <label for="categoryDesc">描述</label>
            <textarea
              id="categoryDesc"
              v-model="categoryForm.description"
              class="form-control"
              placeholder="请输入分类描述（可选）"
              rows="3"
            ></textarea>
          </div>
          <div v-if="modalMessage" :class="['alert', modalSuccess ? 'alert-success' : 'alert-danger']">
            {{ modalMessage }}
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn btn-secondary">取消</button>
          <button @click="submitCategory" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { categoryApi } from '@/api/services'

export default {
  name: 'CategoryList',
  setup() {
    const categories = ref([])
    const loading = ref(true)
    const showCreateModal = ref(false)
    const showEditModal = ref(false)
    const editingId = ref(null)
    const submitting = ref(false)
    const modalMessage = ref('')
    const modalSuccess = ref(false)
    
    const categoryForm = ref({
      name: '',
      description: ''
    })
    
    const fetchCategories = async () => {
      loading.value = true
      try {
        const response = await categoryApi.getCategories()
        categories.value = response.data
      } catch (error) {
        console.error('Failed to fetch categories:', error)
      } finally {
        loading.value = false
      }
    }
    
    const editCategory = (category) => {
      editingId.value = category.id
      categoryForm.value = {
        name: category.name,
        description: category.description || ''
      }
      showEditModal.value = true
      modalMessage.value = ''
    }
    
    const closeModal = () => {
      showCreateModal.value = false
      showEditModal.value = false
      editingId.value = null
      categoryForm.value = { name: '', description: '' }
      modalMessage.value = ''
    }
    
    const submitCategory = async () => {
      if (!categoryForm.value.name.trim()) {
        modalMessage.value = '请输入分类名称'
        modalSuccess.value = false
        return
      }
      
      submitting.value = true
      modalMessage.value = ''
      
      try {
        let response
        if (showCreateModal.value) {
          response = await categoryApi.createCategory(categoryForm.value)
        } else {
          response = await categoryApi.updateCategory(editingId.value, categoryForm.value)
        }
        
        if (response.data.success) {
          modalMessage.value = showCreateModal.value ? '分类创建成功' : '分类更新成功'
          modalSuccess.value = true
          
          setTimeout(() => {
            closeModal()
            fetchCategories()
          }, 1000)
        }
      } catch (error) {
        modalMessage.value = error.response?.data?.message || '操作失败'
        modalSuccess.value = false
      } finally {
        submitting.value = false
      }
    }
    
    const deleteCategory = async (category) => {
      if (category.articleCount > 0) {
        alert('该分类下存在文章，无法删除')
        return
      }
      
      if (!confirm(`确定要删除分类 "${category.name}" 吗？`)) {
        return
      }
      
      try {
        await categoryApi.deleteCategory(category.id)
        fetchCategories()
      } catch (error) {
        alert(error.response?.data?.message || '删除失败')
      }
    }
    
    const formatDate = (dateStr) => {
      return new Date(dateStr).toLocaleDateString('zh-CN')
    }
    
    onMounted(() => {
      fetchCategories()
    })
    
    return {
      categories,
      loading,
      showCreateModal,
      showEditModal,
      categoryForm,
      submitting,
      modalMessage,
      modalSuccess,
      editCategory,
      closeModal,
      submitCategory,
      deleteCategory,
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
  max-width: 500px;
  max-height: 90vh;
  overflow: auto;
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
