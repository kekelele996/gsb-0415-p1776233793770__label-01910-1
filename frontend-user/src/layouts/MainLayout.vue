<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon><Moon /></el-icon>
          <span>睡眠管理</span>
        </div>
        <div class="user-info" @click="$router.push('/profile')">
          <el-avatar :size="32" :src="userStore.userInfo.avatar">
            {{ userStore.userInfo.nickname?.charAt(0) || 'U' }}
          </el-avatar>
        </div>
      </div>
    </header>
    
    <main class="main-content" :class="{ 'has-player': audioStore.currentAudio }">
      <router-view v-slot="{ Component }">
        <transition name="slide" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    
    <!-- 全局音频播放器 -->
    <transition name="slide-up">
      <div class="global-player-wrapper" v-if="audioStore.currentAudio">
        <div class="global-player">
          <div class="player-info">
            <img :src="getAudioCover(audioStore.currentAudio.name)" :alt="audioStore.currentAudio.name" />
            <div class="info-text">
              <h5>{{ audioStore.currentAudio.name }}</h5>
              <span>{{ formatTime(audioStore.currentTime) }} / {{ formatTime(audioStore.duration) }}</span>
            </div>
          </div>
          
          <div class="player-progress">
            <el-slider 
              :model-value="audioStore.progress" 
              :min="0" 
              :max="100"
              :show-tooltip="false"
              @change="handleSeek"
            />
          </div>
          
          <div class="player-controls">
            <el-button :icon="audioStore.isPlaying ? VideoPause : VideoPlay" circle @click="audioStore.togglePlay()" />
          </div>
          
          <div class="player-actions">
            <el-dropdown trigger="click" @command="handleSetTimer">
              <el-button circle size="small">
                <el-icon><Timer /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="0" :disabled="audioStore.timerMinutes === 0">
                    {{ audioStore.timerMinutes > 0 ? `${audioStore.timerMinutes}分钟后关闭` : '不定时' }}
                  </el-dropdown-item>
                  <el-dropdown-item :command="5">5分钟</el-dropdown-item>
                  <el-dropdown-item :command="15">15分钟</el-dropdown-item>
                  <el-dropdown-item :command="30">30分钟</el-dropdown-item>
                  <el-dropdown-item :command="60">60分钟</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            
            <el-popover placement="top" :width="150" trigger="click">
              <template #reference>
                <el-button circle size="small">
                  <el-icon><Headset /></el-icon>
                </el-button>
              </template>
              <div class="volume-popover">
                <el-slider v-model="volumeValue" :min="0" :max="100" @input="handleVolumeChange" />
              </div>
            </el-popover>
            
            <el-button circle size="small" @click="audioStore.stop()">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </transition>
    
    <nav class="bottom-nav">
      <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </router-link>
      <router-link to="/record" class="nav-item" :class="{ active: $route.path === '/record' }">
        <el-icon><EditPen /></el-icon>
        <span>记录</span>
      </router-link>
      <router-link to="/analysis" class="nav-item" :class="{ active: $route.path === '/analysis' }">
        <el-icon><DataAnalysis /></el-icon>
        <span>分析</span>
      </router-link>
      <router-link to="/audio" class="nav-item" :class="{ active: $route.path === '/audio' }">
        <el-icon><Headset /></el-icon>
        <span>助眠</span>
      </router-link>
      <router-link to="/plan" class="nav-item" :class="{ active: $route.path.startsWith('/plan') }">
        <el-icon><Calendar /></el-icon>
        <span>计划</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { useAudioStore } from '@/stores/audio'
import { VideoPlay, VideoPause, Timer, Headset, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const audioStore = useAudioStore()

const API_BASE = 'http://localhost:8080'

const volumeValue = ref(audioStore.volume)

function getAudioCover(name) {
  const coverMap = {
    '雨声': `${API_BASE}/images/雨声.jfif`,
    '海浪': `${API_BASE}/images/海浪.jfif`,
    '森林': `${API_BASE}/images/森林.jfif`,
    '溪流': `${API_BASE}/images/溪流.jfif`,
    '白噪音': `${API_BASE}/images/白噪音.jfif`,
    '粉噪音': `${API_BASE}/images/粉噪音.jfif`,
    '棕色噪音': `${API_BASE}/images/棕色噪音.jfif`,
    '棕噪音': `${API_BASE}/images/棕色噪音.jfif`,
    '轻柔钢琴': `${API_BASE}/images/轻柔钢琴.jfif`,
    '古典吉他': `${API_BASE}/images/古典吉他.jfif`,
    '深度放松': `${API_BASE}/images/深度放松.jfif`,
    '呼吸练习': `${API_BASE}/images/呼吸练习jfif.jfif`
  }
  return coverMap[name] || '/placeholder.jpg'
}

function formatTime(seconds) {
  if (!seconds || isNaN(seconds)) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

function handleSeek(val) {
  const time = (val / 100) * audioStore.duration
  audioStore.seek(time)
}

function handleSetTimer(minutes) {
  audioStore.setTimer(minutes)
  if (minutes > 0) {
    ElMessage.success(`将在${minutes}分钟后停止播放`)
  }
}

function handleVolumeChange(val) {
  audioStore.setVolume(val)
}
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: rgba($bg-secondary, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid $border-color;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  padding: 0 $spacing-md;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-primary;
  
  .el-icon {
    font-size: 24px;
    color: $relaxing-color;
  }
}

.user-info {
  cursor: pointer;
  transition: transform $transition-fast;
  
  &:hover {
    transform: scale(1.05);
  }
}

.main-content {
  flex: 1;
  margin-top: 56px;
  margin-bottom: 60px;
  
  &.has-player {
    margin-bottom: 130px;
  }
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: rgba($bg-secondary, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid $border-color;
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 100;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: $text-muted;
  font-size: $font-size-xs;
  text-decoration: none;
  padding: $spacing-sm $spacing-md;
  border-radius: $radius-md;
  transition: all $transition-fast;
  
  .el-icon {
    font-size: 22px;
  }
  
  &:hover {
    color: $text-secondary;
  }
  
  &.active {
    color: $primary-light;
    
    .el-icon {
      color: $relaxing-color;
    }
  }
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
}

.slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

@media (min-width: $breakpoint-lg) {
  .bottom-nav {
    max-width: 600px;
    left: 50%;
    transform: translateX(-50%);
    border-radius: $radius-xl $radius-xl 0 0;
    border-left: 1px solid $border-color;
    border-right: 1px solid $border-color;
  }
}

.global-player-wrapper {
  position: fixed;
  bottom: 60px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  z-index: 99;
  padding: 0 $spacing-md;
}

.global-player {
  width: 100%;
  max-width: 500px;
  background: rgba($bg-card, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid $border-color;
  border-radius: $radius-xl;
  padding: $spacing-sm $spacing-md;
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  box-shadow: $shadow-lg;
  
  .player-info {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    min-width: 0;
    flex-shrink: 0;
    
    img {
      width: 40px;
      height: 40px;
      border-radius: $radius-md;
      object-fit: cover;
    }
    
    .info-text {
      min-width: 0;
      
      h5 {
        font-size: $font-size-sm;
        color: $text-primary;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        margin: 0;
        max-width: 80px;
      }
      
      span {
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }
  
  .player-progress {
    flex: 1;
    min-width: 80px;
    
    :deep(.el-slider__runway) {
      height: 4px;
      background: $border-color;
      border-radius: 2px;
    }
    
    :deep(.el-slider__bar) {
      height: 4px;
      background: linear-gradient(90deg, $primary-light, $relaxing-color);
      border-radius: 2px;
    }
    
    :deep(.el-slider__button-wrapper) {
      top: -15px;
    }
    
    :deep(.el-slider__button) {
      width: 12px;
      height: 12px;
      border: 2px solid $primary-light;
      background: white;
    }
  }
  
  .player-controls {
    flex-shrink: 0;
    
    .el-button {
      width: 40px;
      height: 40px;
      
      .el-icon {
        font-size: 20px;
      }
    }
  }
  
  .player-actions {
    display: flex;
    align-items: center;
    gap: 4px;
    flex-shrink: 0;
    
    .el-button {
      width: 32px;
      height: 32px;
    }
  }
}

.volume-popover {
  padding: 0 $spacing-sm;
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  transform: translateY(100%);
  opacity: 0;
}
</style>
