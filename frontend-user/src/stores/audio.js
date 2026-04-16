import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAudioStore = defineStore('audio', () => {
  const audioElement = ref(null)
  const currentAudio = ref(null)
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const volume = ref(80)
  const timerMinutes = ref(0)
  let timerInterval = null

  const progress = computed(() => {
    if (!duration.value) return 0
    return (currentTime.value / duration.value) * 100
  })

  // 初始化音频元素
  function initAudio() {
    if (!audioElement.value) {
      audioElement.value = new Audio()
      audioElement.value.volume = volume.value / 100
      
      audioElement.value.addEventListener('timeupdate', () => {
        currentTime.value = audioElement.value.currentTime
      })
      
      audioElement.value.addEventListener('loadedmetadata', () => {
        duration.value = audioElement.value.duration
      })
      
      audioElement.value.addEventListener('ended', () => {
        isPlaying.value = false
        currentTime.value = 0
      })
      
      audioElement.value.addEventListener('play', () => {
        isPlaying.value = true
      })
      
      audioElement.value.addEventListener('pause', () => {
        isPlaying.value = false
      })
    }
    return audioElement.value
  }

  // 播放音频
  function play(audio) {
    initAudio()
    
    if (currentAudio.value?.id === audio.id) {
      togglePlay()
      return
    }
    
    currentAudio.value = audio
    audioElement.value.src = audio.audioUrl
    audioElement.value.play()
    
    updateMediaSession(audio)
  }

  // 切换播放/暂停
  function togglePlay() {
    if (!audioElement.value || !currentAudio.value) return
    
    if (isPlaying.value) {
      audioElement.value.pause()
    } else {
      audioElement.value.play()
    }
  }

  // 停止播放
  function stop() {
    if (audioElement.value) {
      audioElement.value.pause()
      audioElement.value.currentTime = 0
    }
    currentAudio.value = null
    isPlaying.value = false
    currentTime.value = 0
    duration.value = 0
  }

  // 跳转到指定位置
  function seek(time) {
    if (audioElement.value) {
      audioElement.value.currentTime = time
      currentTime.value = time
    }
  }

  // 设置音量
  function setVolume(val) {
    volume.value = val
    if (audioElement.value) {
      audioElement.value.volume = val / 100
    }
  }

  // 设置定时器
  function setTimer(minutes) {
    if (timerInterval) {
      clearInterval(timerInterval)
      timerInterval = null
    }
    
    if (minutes === 0) {
      timerMinutes.value = 0
      return
    }
    
    timerMinutes.value = minutes
    
    timerInterval = setInterval(() => {
      timerMinutes.value--
      if (timerMinutes.value <= 0) {
        clearInterval(timerInterval)
        timerInterval = null
        if (isPlaying.value) {
          audioElement.value.pause()
          isPlaying.value = false
        }
      }
    }, 60000)
  }

  // 更新媒体会话
  function updateMediaSession(audio) {
    if ('mediaSession' in navigator) {
      const API_BASE = 'http://localhost:8080'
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
      
      navigator.mediaSession.metadata = new MediaMetadata({
        title: audio.name,
        artist: '助眠音乐',
        album: '睡眠管理',
        artwork: [{ src: coverMap[audio.name] || '/placeholder.jpg', sizes: '512x512', type: 'image/jpeg' }]
      })
      
      navigator.mediaSession.setActionHandler('play', () => togglePlay())
      navigator.mediaSession.setActionHandler('pause', () => togglePlay())
      navigator.mediaSession.setActionHandler('stop', () => stop())
    }
  }

  return {
    currentAudio,
    isPlaying,
    currentTime,
    duration,
    volume,
    timerMinutes,
    progress,
    initAudio,
    play,
    togglePlay,
    stop,
    seek,
    setVolume,
    setTimer
  }
})
