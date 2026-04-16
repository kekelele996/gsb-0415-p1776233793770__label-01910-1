import request from './request'

export function getCategories() {
  return request.get('/audio/categories')
}

export function getAudioList(params) {
  return request.get('/audio/list', { params })
}

export function getAudio(id) {
  return request.get(`/audio/${id}`)
}

export function addFavorite(id) {
  return request.post(`/audio/favorite/${id}`)
}

export function removeFavorite(id) {
  return request.delete(`/audio/favorite/${id}`)
}

export function getFavorites() {
  return request.get('/audio/favorites')
}

export function recordPlay(id) {
  return request.post(`/audio/play/${id}`)
}
