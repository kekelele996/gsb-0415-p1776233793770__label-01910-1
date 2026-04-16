import request from './request'

// 睡眠记录
export function createRecord(data) {
  return request.post('/sleep/record', data)
}

export function getRecord(id) {
  return request.get(`/sleep/record/${id}`)
}

export function getTodayRecord() {
  return request.get('/sleep/record/today')
}

export function getRecordList(params) {
  return request.get('/sleep/record/list', { params })
}

export function deleteRecord(id) {
  return request.delete(`/sleep/record/${id}`)
}

export function syncDeviceData(data) {
  return request.post('/sleep/record/sync', data)
}

// 睡眠分析
export function getAnalysisReport(params) {
  return request.get('/analysis/report', { params })
}

export function getWeekTrend() {
  return request.get('/analysis/trend/week')
}

export function getMonthTrend() {
  return request.get('/analysis/trend/month')
}

export function getFactorAnalysis() {
  return request.get('/analysis/factors')
}

export function getCorrelationData() {
  return request.get('/analysis/correlation')
}

export function getWeekOverWeekComparison() {
  return request.get('/analysis/comparison/week')
}
