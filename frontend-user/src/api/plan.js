import request from './request'

export function getSystemPlans() {
  return request.get('/plan/system')
}

export function getMyPlans() {
  return request.get('/plan/my')
}

export function createPlan(data) {
  return request.post('/plan', data)
}

export function joinPlan(id) {
  return request.post(`/plan/${id}/join`)
}

export function checkin(data) {
  return request.post('/plan/checkin', data)
}

export function getProgress(id) {
  return request.get(`/plan/${id}/progress`)
}

export function getTasks(id) {
  return request.get(`/plan/${id}/tasks`)
}
