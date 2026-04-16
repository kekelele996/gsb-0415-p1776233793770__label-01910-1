import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('admin_userInfo') || '{}'))

  async function login(username, password) {
    const res = await request.post('/auth/login', { username, password })
    if (res.data.user.role !== 1) {
      throw new Error('无管理员权限')
    }
    token.value = res.data.token
    userInfo.value = res.data.user
    localStorage.setItem('admin_token', res.data.token)
    localStorage.setItem('admin_userInfo', JSON.stringify(res.data.user))
    return res
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_userInfo')
  }

  return { token, userInfo, login, logout }
})
