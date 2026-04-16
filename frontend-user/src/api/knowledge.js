import request from './request'

export function getCategories() {
  return request.get('/knowledge/categories')
}

export function getArticleList(params) {
  return request.get('/knowledge/list', { params })
}

export function getArticle(id) {
  return request.get(`/knowledge/${id}`)
}

export function getRecommendArticles() {
  return request.get('/knowledge/recommend')
}
