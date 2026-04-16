<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-header">
        <div class="logo">
          <el-icon><Moon /></el-icon>
        </div>
        <h1>创建账号</h1>
        <p>开启您的睡眠健康之旅</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名（4-20个字符）"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="nickname">
          <el-input 
            v-model="form.nickname" 
            placeholder="请输入昵称（选填）"
            prefix-icon="UserFilled"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码（6-20个字符）"
            prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="请确认密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="register-btn"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度4-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await register({
      username: form.username,
      nickname: form.nickname || form.username,
      password: btoa(form.password)
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $bg-primary 0%, $primary-dark 100%);
  padding: $spacing-md;
}

.register-container {
  width: 100%;
  max-width: 400px;
}

.register-header {
  text-align: center;
  margin-bottom: $spacing-xl;
  
  .logo {
    width: 80px;
    height: 80px;
    margin: 0 auto $spacing-md;
    background: linear-gradient(135deg, $primary-light, $relaxing-color);
    border-radius: $radius-round;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: $shadow-glow;
    
    .el-icon {
      font-size: 40px;
      color: white;
    }
  }
  
  h1 {
    font-size: $font-size-xxl;
    color: $text-primary;
    margin-bottom: $spacing-sm;
  }
  
  p {
    color: $text-muted;
    font-size: $font-size-sm;
  }
}

.register-form {
  background: rgba($bg-card, 0.8);
  backdrop-filter: blur(10px);
  padding: $spacing-lg;
  border-radius: $radius-xl;
  border: 1px solid $border-color;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: $font-size-base;
}

.register-footer {
  text-align: center;
  margin-top: $spacing-lg;
  color: $text-muted;
  font-size: $font-size-sm;
  
  a {
    color: $relaxing-color;
    margin-left: $spacing-xs;
  }
}
</style>
