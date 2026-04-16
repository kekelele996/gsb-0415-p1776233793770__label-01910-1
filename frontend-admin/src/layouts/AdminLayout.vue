<template>
  <el-container class="admin-layout">
    <!-- 移动端遮罩层 -->
    <div v-if="sidebarVisible" class="sidebar-overlay" @click="sidebarVisible = false"></div>
    
    <el-aside :width="sidebarWidth" :class="['sidebar', { 'sidebar-mobile': isMobile, 'sidebar-visible': sidebarVisible }]">
      <div class="logo">
        <el-icon><Moon /></el-icon>
        <span v-if="!isCollapsed">睡眠管理后台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#1a237e"
        text-color="#b0bec5"
        active-text-color="#ffffff"
        :collapse="isCollapsed && !isMobile"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/">
          <el-icon><DataBoard /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/audio">
          <el-icon><Headset /></el-icon>
          <span>音频管理</span>
        </el-menu-item>
        <el-menu-item index="/knowledge">
          <el-icon><Reading /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/plans">
          <el-icon><Calendar /></el-icon>
          <span>计划管理</span>
        </el-menu-item>
        <el-menu-item index="/logs">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="menu-toggle" @click="toggleSidebar"><Fold v-if="!isCollapsed && !isMobile" /><Expand v-else /></el-icon>
        </div>
        <div class="header-right">
          <span class="username">{{ userStore.userInfo.nickname }}</span>
          <el-dropdown @command="handleCommand">
            <el-avatar :size="36">{{ userStore.userInfo.nickname?.charAt(0) }}</el-avatar>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const windowWidth = ref(window.innerWidth)
const isCollapsed = ref(false)
const sidebarVisible = ref(false)

const isMobile = computed(() => windowWidth.value < 768)
const isTablet = computed(() => windowWidth.value >= 768 && windowWidth.value < 1024)
const sidebarWidth = computed(() => {
  if (isMobile.value) return '220px'
  if (isCollapsed.value) return '64px'
  return '220px'
})

function handleResize() {
  windowWidth.value = window.innerWidth
  if (isMobile.value) {
    sidebarVisible.value = false
  }
}

function toggleSidebar() {
  if (isMobile.value) {
    sidebarVisible.value = !sidebarVisible.value
  } else {
    isCollapsed.value = !isCollapsed.value
  }
}

function handleMenuSelect() {
  if (isMobile.value) {
    sidebarVisible.value = false
  }
}

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.admin-layout {
  height: 100vh;
}

.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 998;
}

.sidebar {
  background: #1a237e;
  transition: width 0.3s ease;
  overflow: hidden;
  
  &.sidebar-mobile {
    position: fixed;
    top: 0;
    left: 0;
    height: 100vh;
    z-index: 999;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
    
    &.sidebar-visible {
      transform: translateX(0);
    }
  }
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: white;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    white-space: nowrap;
    overflow: hidden;
    
    .el-icon {
      font-size: 24px;
      color: #7c4dff;
      flex-shrink: 0;
    }
  }
  
  .el-menu {
    border-right: none;
    
    &:not(.el-menu--collapse) {
      width: 220px;
    }
  }
}

.header {
  background: white;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .menu-toggle {
      font-size: 20px;
      cursor: pointer;
      color: #606266;
      
      &:hover {
        color: #7c4dff;
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .username {
      color: #606266;
      
      @media (max-width: 576px) {
        display: none;
      }
    }
  }
}

.main-content {
  background: #f5f7fa;
  padding: 24px;
  
  @media (max-width: 768px) {
    padding: 16px;
  }
  
  @media (max-width: 576px) {
    padding: 12px;
  }
}
</style>
