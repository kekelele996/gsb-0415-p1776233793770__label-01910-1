<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-header">
        <div class="logo">
          <el-icon><Moon /></el-icon>
        </div>
        <h1>睡眠管理系统</h1>
        <p>科学管理睡眠，享受健康生活</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <div v-if="errorMsg" class="error-msg">
          <el-icon><WarningFilled /></el-icon>
          <span>{{ errorMsg }}</span>
        </div>
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
            @focus="errorMsg = ''"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @focus="errorMsg = ''"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
    </div>
    
    <div class="decoration">
      <div class="star" v-for="i in 20" :key="i" :style="getStarStyle()"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { WarningFilled } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const errorMsg = ref('')

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  errorMsg.value = ''
  try {
    const encodedPassword = btoa(form.password)
    await userStore.login(form.username, encodedPassword)
    router.push('/')
  } catch (error) {
    console.error('登录失败:', error)
    errorMsg.value = error.message || '用户名或密码错误'
  } finally {
    loading.value = false
  }
}

function getStarStyle() {
  return {
    left: Math.random() * 100 + '%',
    top: Math.random() * 100 + '%',
    animationDelay: Math.random() * 3 + 's',
    animationDuration: (2 + Math.random() * 3) + 's'
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $bg-primary 0%, $primary-dark 100%);
  position: relative;
  overflow: hidden;
}

.login-container {
  width: 100%;
  max-width: 400px;
  padding: $spacing-xl;
  position: relative;
  z-index: 1;
}

.login-header {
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

.login-form {
  background: rgba($bg-card, 0.8);
  backdrop-filter: blur(10px);
  padding: $spacing-lg;
  border-radius: $radius-xl;
  border: 1px solid $border-color;
}

.login-btn {
  width: 100%;
  height: 40px;
  font-size: $font-size-sm;
  border-radius: 8px;
}

.error-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
  background: rgba(245, 108, 108, 0.15);
  border: 1px solid rgba(245, 108, 108, 0.3);
  border-radius: 8px;
  color: #f56c6c;
  font-size: 14px;
  
  .el-icon {
    font-size: 16px;
  }
}

.login-footer {
  text-align: center;
  margin-top: $spacing-lg;
  color: $text-muted;
  font-size: $font-size-sm;
  
  a {
    color: $relaxing-color;
    margin-left: $spacing-xs;
  }
}

.decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.star {
  position: absolute;
  width: 4px;
  height: 4px;
  background: white;
  border-radius: $radius-round;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% {
    opacity: 0.2;
    transform: scale(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.5);
  }
}
</style>
