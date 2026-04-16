import request from './request'

// 统计
export function getStatistics() {
  return request.get('/admin/statistics')
}

// 用户管理
export function getUserList(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/user/${id}/status`, null, { params: { status } })
}

// 音频管理
export function getAudioCategories() {
  return request.get('/audio/categories')
}

export function getAudioList(params) {
  return request.get('/admin/audio', { params })
}

export function addAudio(data) {
  return request.post('/admin/audio', data)
}

export function updateAudio(id, data) {
  return request.put(`/admin/audio/${id}`, data)
}

export function deleteAudio(id) {
  return request.delete(`/admin/audio/${id}`)
}

// 文章管理
export function getKnowledgeCategories() {
  return request.get('/knowledge/categories')
}

export function getArticleList(params) {
  return request.get('/admin/knowledge', { params })
}

export function addArticle(data) {
  return request.post('/admin/knowledge', data)
}

export function updateArticle(id, data) {
  return request.put(`/admin/knowledge/${id}`, data)
}

export function deleteArticle(id) {
  return request.delete(`/admin/knowledge/${id}`)
}

// 计划管理
export function getPlanList(params) {
  return request.get('/admin/plans', { params })
}

export function getPlanDetail(id) {
  return request.get(`/admin/plan/${id}`)
}

export function addPlan(data) {
  return request.post('/admin/plan', data)
}

export function updatePlan(id, data) {
  return request.put(`/admin/plan/${id}`, data)
}

export function deletePlan(id) {
  return request.delete(`/admin/plan/${id}`)
}

// 操作日志
export function getLogList(params) {
  return request.get('/admin/logs', { params })
}
