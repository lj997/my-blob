import api from './index'

export const articleApi = {
  getPublishedArticles(params = {}) {
    return api.get('/articles', { params })
  },
  getPublishedArticle(id) {
    return api.get(`/articles/${id}`)
  },
  getAllArticles(params = {}) {
    return api.get('/admin/articles', { params })
  },
  getArticle(id) {
    return api.get(`/admin/articles/${id}`)
  },
  createArticle(data) {
    return api.post('/admin/articles', data)
  },
  updateArticle(id, data) {
    return api.put(`/admin/articles/${id}`, data)
  },
  deleteArticle(id) {
    return api.delete(`/admin/articles/${id}`)
  }
}

export const categoryApi = {
  getCategories() {
    return api.get('/categories')
  },
  getAdminCategories() {
    return api.get('/admin/categories')
  },
  getCategory(id) {
    return api.get(`/admin/categories/${id}`)
  },
  createCategory(data) {
    return api.post('/admin/categories', data)
  },
  updateCategory(id, data) {
    return api.put(`/admin/categories/${id}`, data)
  },
  deleteCategory(id) {
    return api.delete(`/admin/categories/${id}`)
  }
}

export const tagApi = {
  getTags() {
    return api.get('/tags')
  },
  getAdminTags() {
    return api.get('/admin/tags')
  },
  createTag(data) {
    return api.post('/admin/tags', data)
  },
  deleteTag(id) {
    return api.delete(`/admin/tags/${id}`)
  }
}

export const commentApi = {
  getComments(articleId) {
    return api.get(`/articles/${articleId}/comments`)
  },
  createComment(articleId, data) {
    return api.post(`/articles/${articleId}/comments`, data)
  },
  getAdminComments(params = {}) {
    return api.get('/admin/comments', { params })
  },
  approveComment(id) {
    return api.post(`/admin/comments/${id}/approve`)
  },
  deleteComment(id) {
    return api.delete(`/admin/comments/${id}`)
  }
}

export const authApi = {
  login(data) {
    const formData = new FormData()
    formData.append('username', data.username)
    formData.append('password', data.password)
    return api.post('/login', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  logout() {
    return api.post('/logout')
  },
  getStats() {
    return api.get('/stats')
  }
}
