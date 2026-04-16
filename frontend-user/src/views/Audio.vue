<template>
  <div class="page-container audio-page">
    <h2 class="page-title">助眠音乐</h2>
    
    <!-- 分类导航 -->
    <div class="category-tabs">
      <div 
        class="category-tab" 
        :class="{ active: activeCategory === null }"
        @click="activeCategory = null; loadAudios()"
      >
        全部
      </div>
      <div 
        class="category-tab" 
        v-for="cat in categories" 
        :key="cat.id"
        :class="{ active: activeCategory === cat.id }"
        @click="activeCategory = cat.id; loadAudios()"
      >
        {{ cat.name }}
      </div>
      <div 
        class="category-tab" 
        :class="{ active: showFavorites }"
        @click="showFavorites = !showFavorites; showFavorites ? loadFavorites() : loadAudios()"
      >
        <el-icon><Star /></el-icon>
        收藏
      </div>
    </div>
    
    <!-- 音频列表 -->
    <div class="audio-list" v-loading="loading">
      <div 
        class="audio-item card" 
        v-for="audio in audioList" 
        :key="audio.id"
        :class="{ playing: audioStore.currentAudio?.id === audio.id && audioStore.isPlaying }"
        @click="handlePlay(audio)"
      >
        <div class="audio-cover">
          <img :src="getAudioCover(audio.name)" :alt="audio.name" />
          <div class="play-overlay">
            <el-icon v-if="audioStore.currentAudio?.id === audio.id && audioStore.isPlaying"><VideoPause /></el-icon>
            <el-icon v-else><VideoPlay /></el-icon>
          </div>
        </div>
        <div class="audio-info">
          <h4>{{ audio.name }}</h4>
          <p>{{ audio.description }}</p>
          <div class="audio-meta">
            <span><el-icon><Headset /></el-icon>{{ audio.playCount }}次播放</span>
          </div>
        </div>
        <el-button 
          :icon="audio.favorited ? StarFilled : Star" 
          circle 
          :type="audio.favorited ? 'warning' : 'default'"
          @click.stop="toggleFavorite(audio)"
        />
      </div>
    </div>
    
    <div class="empty-state" v-if="!loading && audioList.length === 0">
      <el-icon><Headset /></el-icon>
      <p>{{ showFavorites ? '暂无收藏的音频' : '暂无音频' }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategories, getAudioList, getFavorites, addFavorite, removeFavorite, recordPlay } from '@/api/audio'
import { useAudioStore } from '@/stores/audio'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, VideoPlay, VideoPause } from '@element-plus/icons-vue'

const API_BASE = 'http://localhost:8080'

const audioStore = useAudioStore()

const categories = ref([])
const audioList = ref([])
const activeCategory = ref(null)
const showFavorites = ref(false)
const loading = ref(false)

// 音频封面图片映射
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

async function loadCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadAudios() {
  showFavorites.value = false
  loading.value = true
  try {
    const res = await getAudioList({ 
      page: 1, 
      size: 50,
      categoryId: activeCategory.value 
    })
    audioList.value = res.data.records || []
  } catch (error) {
    console.error('加载音频失败:', error)
  } finally {
    loading.value = false
  }
}

async function loadFavorites() {
  loading.value = true
  try {
    const res = await getFavorites()
    audioList.value = res.data || []
  } catch (error) {
    console.error('加载收藏失败:', error)
  } finally {
    loading.value = false
  }
}

async function toggleFavorite(audio) {
  try {
    if (audio.favorited) {
      await removeFavorite(audio.id)
      audio.favorited = false
      ElMessage.success('已取消收藏')
      if (showFavorites.value) {
        audioList.value = audioList.value.filter(a => a.id !== audio.id)
      }
    } else {
      await addFavorite(audio.id)
      audio.favorited = true
      ElMessage.success('已收藏')
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

function handlePlay(audio) {
  audioStore.play(audio)
  recordPlay(audio.id)
}

onMounted(() => {
  audioStore.initAudio()
  loadCategories()
  loadAudios()
})
</script>

<style lang="scss" scoped>
.audio-page {
  padding-bottom: 80px;
  
  .page-title {
    font-size: $font-size-xl;
    color: $text-primary;
    margin-bottom: $spacing-lg;
  }
}

.category-tabs {
  display: flex;
  gap: $spacing-sm;
  overflow-x: auto;
  padding-bottom: $spacing-sm;
  margin-bottom: $spacing-lg;
  
  &::-webkit-scrollbar {
    display: none;
  }
}

.category-tab {
  padding: $spacing-sm $spacing-md;
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  color: $text-secondary;
  font-size: $font-size-sm;
  white-space: nowrap;
  cursor: pointer;
  transition: all $transition-fast;
  display: flex;
  align-items: center;
  gap: $spacing-xs;
  
  &:hover {
    border-color: $primary-light;
  }
  
  &.active {
    background: $primary-light;
    border-color: $primary-light;
    color: white;
  }
}

.audio-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.audio-item {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  cursor: pointer;
  
  &.playing {
    border-color: $relaxing-color;
    box-shadow: $shadow-glow;
  }
}

.audio-cover {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: $radius-md;
  overflow: hidden;
  flex-shrink: 0;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .play-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity $transition-fast;
    
    .el-icon {
      font-size: 32px;
      color: white;
    }
  }
  
  &:hover .play-overlay {
    opacity: 1;
  }
}

.audio-item.playing .play-overlay {
  opacity: 1;
}

.audio-info {
  flex: 1;
  min-width: 0;
  
  h4 {
    font-size: $font-size-base;
    color: $text-primary;
    margin-bottom: $spacing-xs;
  }
  
  p {
    font-size: $font-size-sm;
    color: $text-muted;
    margin-bottom: $spacing-xs;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .audio-meta {
    display: flex;
    gap: $spacing-md;
    font-size: $font-size-xs;
    color: $text-muted;
    
    span {
      display: flex;
      align-items: center;
      gap: 2px;
    }
  }
}
</style>
