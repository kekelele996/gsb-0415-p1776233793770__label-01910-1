<template>
  <div class="audio-page">
    <div class="page-header">
      <h2>音频管理</h2>
    </div>
    
    <div class="search-bar">
      <el-select v-model="categoryId" placeholder="选择分类" clearable style="width: 200px" @change="loadAudios">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
    </div>
    
    <el-card>
      <el-table :data="audios" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="categoryId" label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放次数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button 
              :type="currentPlayingId === row.id ? 'danger' : 'primary'" 
              size="small" 
              @click="togglePlay(row)"
            >
              {{ currentPlayingId === row.id ? '停止' : '试听' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadAudios"
        />
      </div>
    </el-card>
    
    <!-- 底部播放器 - 网易云风格 -->
    <transition name="slide-up">
      <div class="music-player" v-if="currentPlayingId">
        <div class="player-left">
          <div class="album-cover" :class="{ rotating: isPlaying }">
            <div class="cover-inner">
              <el-icon><Headset /></el-icon>
            </div>
          </div>
          <div class="song-info">
            <div class="song-name">{{ currentPlayingName }}</div>
            <div class="song-artist">助眠音频</div>
          </div>
        </div>
        
        <div class="player-center">
          <div class="progress-wrapper">
            <span class="time current">{{ formatTime(currentTime) }}</span>
            <el-slider 
              v-model="sliderTime" 
              :max="audioDuration || 100" 
              :show-tooltip="false"
              @input="onSliderInput"
              @change="seekAudio"
              class="progress-bar"
            />
            <span class="time duration">{{ formatTime(audioDuration) }}</span>
            <div class="control-buttons">
              <el-button class="ctrl-btn" circle :icon="isPlaying ? VideoPause : VideoPlay" @click="togglePause" />
              <el-button class="ctrl-btn stop-btn" circle :icon="Close" @click="stopPlay" />
            </div>
          </div>
        </div>
        
        <div class="player-right">
          <el-icon class="volume-icon"><Headset /></el-icon>
          <el-slider v-model="volume" :max="100" :show-tooltip="false" class="volume-bar" @input="changeVolume" />
        </div>
      </div>
    </transition>
    
    <!-- 隐藏的音频元素 -->
    <audio ref="audioRef" @timeupdate="updateTime" @ended="onEnded" @loadedmetadata="onLoaded" @play="onPlay" @pause="onPause" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getAudioCategories, getAudioList } from '@/api/admin'
import { Close, VideoPlay, VideoPause, Headset } from '@element-plus/icons-vue'

const categories = ref([])
const audios = ref([])
const loading = ref(false)
const categoryId = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)

// 播放器状态
const audioRef = ref(null)
const currentPlayingId = ref(null)
const currentPlayingName = ref('')
const currentTime = ref(0)
const sliderTime = ref(0)
const isDragging = ref(false)
const audioDuration = ref(0)
const isPlaying = ref(false)
const volume = ref(80)

// 音频文件名映射
const audioFileMap = {
  '白噪音': '白噪音.mp3',
  '粉噪音': '粉噪音.mp3',
  '棕噪音': '棕噪音.mp3',
  '海浪': '海浪.mp3',
  '雨声': '雨声.mp3',
  '森林': '森林.mp3',
  '溪流': '溪流.mp3',
  '轻柔钢琴': '轻柔钢琴.mp3',
  '古典吉他': '古典吉他.mp3',
  '深度放松': '深度放松.mp3',
  '呼吸练习': '呼吸练习.mp3'
}

function getCategoryName(id) {
  return categories.value.find(c => c.id === id)?.name || '-'
}

function formatDuration(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

function formatTime(seconds) {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

async function loadCategories() {
  try {
    const res = await getAudioCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadAudios() {
  loading.value = true
  try {
    const res = await getAudioList({ page: page.value, size: size.value, categoryId: categoryId.value })
    audios.value = res.data.records || []
    total.value = res.data.total
  } catch (error) {
    console.error('加载音频失败:', error)
  } finally {
    loading.value = false
  }
}

function togglePlay(row) {
  if (currentPlayingId.value === row.id) {
    stopPlay()
  } else {
    playAudio(row)
  }
}

function playAudio(row) {
  const fileName = audioFileMap[row.name]
  if (!fileName) {
    console.error('未找到对应的音频文件:', row.name)
    return
  }
  
  // 直接访问后端静态资源
  const audioUrl = `http://localhost:8080/audio/${encodeURIComponent(fileName)}`
  audioRef.value.src = audioUrl
  audioRef.value.volume = volume.value / 100
  audioRef.value.play()
  currentPlayingId.value = row.id
  currentPlayingName.value = row.name
}

function togglePause() {
  if (isPlaying.value) {
    audioRef.value.pause()
  } else {
    audioRef.value.play()
  }
}

function stopPlay() {
  audioRef.value.pause()
  audioRef.value.currentTime = 0
  currentPlayingId.value = null
  currentPlayingName.value = ''
  currentTime.value = 0
  sliderTime.value = 0
  audioDuration.value = 0
  isPlaying.value = false
}

function updateTime() {
  currentTime.value = audioRef.value.currentTime
  // 只有不在拖动时才更新滑块位置
  if (!isDragging.value) {
    sliderTime.value = audioRef.value.currentTime
  }
}

function onLoaded() {
  audioDuration.value = audioRef.value.duration
}

function onPlay() {
  isPlaying.value = true
}

function onPause() {
  isPlaying.value = false
}

function onEnded() {
  currentPlayingId.value = null
  currentPlayingName.value = ''
  currentTime.value = 0
  sliderTime.value = 0
  isPlaying.value = false
}

function onSliderInput() {
  isDragging.value = true
}

function seekAudio(val) {
  audioRef.value.currentTime = val
  currentTime.value = val
  isDragging.value = false
}

function changeVolume(val) {
  if (audioRef.value) {
    audioRef.value.volume = val / 100
  }
}

onMounted(() => {
  loadCategories()
  loadAudios()
})

onUnmounted(() => {
  if (audioRef.value) {
    audioRef.value.pause()
  }
})
</script>

<style scoped>
/* 网易云风格播放器 */
.music-player {
  position: fixed;
  bottom: 16px;
  left: 216px;
  right: 16px;
  height: 72px;
  background: linear-gradient(180deg, #fff 0%, #fafafa 100%);
  border: 1px solid #e8e8e8;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  z-index: 1000;
}

.player-left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 200px;
}

.album-cover {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  position: relative;
  overflow: hidden;
}

.album-cover::before {
  content: '';
  position: absolute;
  width: 16px;
  height: 16px;
  background: #fff;
  border-radius: 50%;
  z-index: 1;
}

.album-cover.rotating {
  animation: rotate 8s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.cover-inner {
  position: absolute;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-inner .el-icon {
  font-size: 22px;
  color: rgba(255, 255, 255, 0.9);
  z-index: 0;
}

.song-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.song-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  max-width: 140px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.song-artist {
  font-size: 12px;
  color: #999;
}

.player-center {
  flex: 1;
  max-width: 600px;
  display: flex;
  align-items: center;
  padding: 0 40px;
}

.control-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 16px;
  flex-shrink: 0;
}

.ctrl-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  transition: all 0.3s ease;
}

.ctrl-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.5);
}

.ctrl-btn.stop-btn {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
}

.ctrl-btn.stop-btn:hover {
  box-shadow: 0 4px 15px rgba(255, 107, 107, 0.5);
}

.progress-wrapper {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
}

.time {
  font-size: 11px;
  color: #999;
  min-width: 36px;
  text-align: center;
}

.progress-bar {
  flex: 1;
}

.progress-bar :deep(.el-slider__runway) {
  height: 4px;
  background: #e8e8e8;
  border-radius: 2px;
}

.progress-bar :deep(.el-slider__bar) {
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.progress-bar :deep(.el-slider__button-wrapper) {
  top: -14px;
}

.progress-bar :deep(.el-slider__button) {
  width: 12px;
  height: 12px;
  border: 2px solid #667eea;
  background: #fff;
  transition: all 0.2s ease;
}

.progress-bar :deep(.el-slider__button):hover {
  transform: scale(1.2);
}

.player-right {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 140px;
}

.volume-icon {
  font-size: 18px;
  color: #666;
}

.volume-bar {
  width: 90px;
}

.volume-bar :deep(.el-slider__runway) {
  height: 4px;
  background: #e8e8e8;
  border-radius: 2px;
}

.volume-bar :deep(.el-slider__bar) {
  height: 4px;
  background: #667eea;
  border-radius: 2px;
}

.volume-bar :deep(.el-slider__button) {
  width: 10px;
  height: 10px;
  border: 2px solid #667eea;
  background: #fff;
}

/* 动画 */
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
