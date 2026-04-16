<template>
  <div class="page-container home-page">
    <!-- 今日睡眠概览 -->
    <section class="today-overview animate-slide-up">
      <div class="greeting">
        <h2>{{ greeting }}，{{ userStore.userInfo.nickname || '用户' }}</h2>
        <p>{{ todayDate }}</p>
      </div>
      
      <div class="score-card card" v-if="todayRecord">
        <div class="score-ring">
          <svg viewBox="0 0 100 100">
            <circle cx="50" cy="50" r="45" class="bg-ring" />
            <circle 
              cx="50" cy="50" r="45" 
              class="score-ring-progress"
              :style="{ strokeDashoffset: scoreOffset }"
            />
          </svg>
          <div class="score-value">
            <span class="number">{{ todayRecord.qualityScore }}</span>
            <span class="label">睡眠评分</span>
          </div>
        </div>
        
        <div class="score-details">
          <div class="detail-item">
            <el-icon><Clock /></el-icon>
            <span>{{ formatDuration(todayRecord.totalDuration) }}</span>
            <label>总时长</label>
          </div>
          <div class="detail-item">
            <el-icon><Sunrise /></el-icon>
            <span>{{ formatTime(todayRecord.sleepTime) }}</span>
            <label>入睡</label>
          </div>
          <div class="detail-item">
            <el-icon><Sunny /></el-icon>
            <span>{{ formatTime(todayRecord.wakeTime) }}</span>
            <label>起床</label>
          </div>
        </div>
      </div>
      
      <div class="empty-card card" v-else>
        <el-icon><Moon /></el-icon>
        <p>今日还没有睡眠记录</p>
        <el-button type="primary" @click="$router.push('/record')">
          记录睡眠
        </el-button>
      </div>
    </section>
    
    <!-- 本周趋势 -->
    <section class="week-trend animate-slide-up" style="animation-delay: 0.1s">
      <h3 class="section-title">
        <el-icon><TrendCharts /></el-icon>
        本周睡眠趋势
      </h3>
      <div class="card">
        <div ref="trendChartRef" class="trend-chart"></div>
      </div>
    </section>
    
    <!-- 快捷功能 -->
    <section class="quick-actions animate-slide-up" style="animation-delay: 0.2s">
      <h3 class="section-title">
        <el-icon><Grid /></el-icon>
        快捷功能
      </h3>
      <div class="action-grid">
        <div class="action-item card" @click="$router.push('/audio')">
          <div class="action-icon" style="background: linear-gradient(135deg, #7c4dff, #536dfe)">
            <el-icon><Headset /></el-icon>
          </div>
          <span>助眠音乐</span>
        </div>
        <div class="action-item card" @click="$router.push('/plan')">
          <div class="action-icon" style="background: linear-gradient(135deg, #4caf50, #8bc34a)">
            <el-icon><Calendar /></el-icon>
          </div>
          <span>睡眠计划</span>
        </div>
        <div class="action-item card" @click="$router.push('/knowledge')">
          <div class="action-icon" style="background: linear-gradient(135deg, #ff9800, #ffc107)">
            <el-icon><Reading /></el-icon>
          </div>
          <span>睡眠知识</span>
        </div>
        <div class="action-item card" @click="$router.push('/analysis')">
          <div class="action-icon" style="background: linear-gradient(135deg, #2196f3, #03a9f4)">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <span>数据分析</span>
        </div>
      </div>
    </section>
    
    <!-- 推荐文章 -->
    <section class="recommend-articles animate-slide-up" style="animation-delay: 0.3s" v-if="recommendArticles.length">
      <h3 class="section-title">
        <el-icon><Reading /></el-icon>
        推荐阅读
      </h3>
      <div class="article-list">
        <div 
          class="article-item card" 
          v-for="article in recommendArticles" 
          :key="article.id"
          @click="$router.push(`/knowledge/${article.id}`)"
        >
          <h4>{{ article.title }}</h4>
          <p>{{ article.summary }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getTodayRecord, getWeekTrend } from '@/api/sleep'
import { getRecommendArticles } from '@/api/knowledge'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const userStore = useUserStore()

const todayRecord = ref(null)
const weekTrend = ref([])
const recommendArticles = ref([])
const trendChartRef = ref()
let trendChart = null

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const todayDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

const scoreOffset = computed(() => {
  if (!todayRecord.value) return 283
  const score = todayRecord.value.qualityScore || 0
  return 283 - (283 * score / 100)
})

function formatDuration(minutes) {
  if (!minutes) return '--'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${hours}h${mins}m`
}

function formatTime(datetime) {
  if (!datetime) return '--'
  return dayjs(datetime).format('HH:mm')
}

function initTrendChart() {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = weekTrend.value.map(item => dayjs(item.date).format('MM/DD'))
  const scores = weekTrend.value.map(item => item.score)
  
  const option = {
    grid: {
      top: 20,
      right: 20,
      bottom: 30,
      left: 40
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#37474f' } },
      axisLabel: { color: '#78909c', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#37474f', type: 'dashed' } },
      axisLabel: { color: '#78909c', fontSize: 12 }
    },
    series: [{
      type: 'line',
      data: scores,
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: {
        color: '#7c4dff',
        width: 3
      },
      itemStyle: {
        color: '#7c4dff',
        borderColor: '#fff',
        borderWidth: 2
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(124, 77, 255, 0.3)' },
          { offset: 1, color: 'rgba(124, 77, 255, 0)' }
        ])
      }
    }],
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#243044',
      borderColor: '#37474f',
      textStyle: { color: '#fff' },
      formatter: params => {
        const data = params[0]
        return `${data.name}<br/>睡眠评分: ${data.value || '无数据'}`
      }
    }
  }
  
  trendChart.setOption(option)
}

async function loadData() {
  try {
    const [recordRes, trendRes, articlesRes] = await Promise.all([
      getTodayRecord(),
      getWeekTrend(),
      getRecommendArticles()
    ])
    
    todayRecord.value = recordRes.data
    weekTrend.value = trendRes.data || []
    recommendArticles.value = articlesRes.data || []
    
    initTrendChart()
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', () => trendChart?.resize())
})

onUnmounted(() => {
  trendChart?.dispose()
  window.removeEventListener('resize', () => trendChart?.resize())
})
</script>

<style lang="scss" scoped>
.home-page {
  padding-top: $spacing-md;
}

.greeting {
  margin-bottom: $spacing-lg;
  
  h2 {
    font-size: $font-size-xl;
    color: $text-primary;
    margin-bottom: $spacing-xs;
  }
  
  p {
    color: $text-muted;
    font-size: $font-size-sm;
  }
}

.score-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $spacing-lg;
  
  @media (min-width: $breakpoint-md) {
    flex-direction: row;
    justify-content: space-around;
  }
}

.score-ring {
  position: relative;
  width: 160px;
  height: 160px;
  margin-bottom: $spacing-lg;
  
  @media (min-width: $breakpoint-md) {
    margin-bottom: 0;
  }
  
  svg {
    width: 100%;
    height: 100%;
    transform: rotate(-90deg);
  }
  
  .bg-ring {
    fill: none;
    stroke: $border-color;
    stroke-width: 8;
  }
  
  .score-ring-progress {
    fill: none;
    stroke: url(#scoreGradient);
    stroke-width: 8;
    stroke-linecap: round;
    stroke-dasharray: 283;
    transition: stroke-dashoffset 1s ease;
  }
  
  .score-value {
    position: absolute;
    inset: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .number {
      font-size: 48px;
      font-weight: 700;
      background: linear-gradient(135deg, $primary-light, $relaxing-color);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
    
    .label {
      font-size: $font-size-sm;
      color: $text-muted;
    }
  }
}

.score-details {
  display: flex;
  gap: $spacing-lg;
  
  .detail-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: $spacing-xs;
    
    .el-icon {
      font-size: 24px;
      color: $relaxing-color;
    }
    
    span {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-primary;
    }
    
    label {
      font-size: $font-size-xs;
      color: $text-muted;
    }
  }
}

.empty-card {
  text-align: center;
  padding: $spacing-xl;
  
  .el-icon {
    font-size: 48px;
    color: $border-color;
    margin-bottom: $spacing-md;
  }
  
  p {
    color: $text-muted;
    margin-bottom: $spacing-md;
  }
}

.week-trend {
  margin-top: $spacing-lg;
  
  .trend-chart {
    height: 200px;
  }
}

.quick-actions {
  margin-top: $spacing-lg;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: $spacing-md;
  
  @media (min-width: $breakpoint-md) {
    grid-template-columns: repeat(4, 1fr);
  }
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: $spacing-sm;
  padding: $spacing-lg;
  cursor: pointer;
  
  .action-icon {
    width: 48px;
    height: 48px;
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 24px;
      color: white;
    }
  }
  
  span {
    font-size: $font-size-sm;
    color: $text-secondary;
  }
}

.recommend-articles {
  margin-top: $spacing-lg;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.article-item {
  cursor: pointer;
  
  h4 {
    font-size: $font-size-base;
    color: $text-primary;
    margin-bottom: $spacing-xs;
  }
  
  p {
    font-size: $font-size-sm;
    color: $text-muted;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}
</style>
