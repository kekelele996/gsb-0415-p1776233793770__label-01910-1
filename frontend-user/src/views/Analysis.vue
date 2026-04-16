<template>
  <div class="page-container analysis-page">
    <h2 class="page-title">睡眠分析</h2>
    
    <!-- 时间范围选择 -->
    <div class="date-range">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        @change="loadData"
      />
    </div>
    
    <!-- 分析报告 -->
    <div class="report-section" v-if="report.hasData">
      <!-- 概览卡片 -->
      <div class="overview-cards">
        <div class="overview-card card">
          <div class="card-icon" style="background: linear-gradient(135deg, #7c4dff, #536dfe)">
            <el-icon><Star /></el-icon>
          </div>
          <div class="card-content">
            <span class="value">{{ report.averages?.score || 0 }}</span>
            <span class="label">平均评分</span>
          </div>
        </div>
        
        <div class="overview-card card">
          <div class="card-icon" style="background: linear-gradient(135deg, #4caf50, #8bc34a)">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="card-content">
            <span class="value">{{ formatDuration(report.averages?.duration) }}</span>
            <span class="label">平均时长</span>
          </div>
        </div>
        
        <div class="overview-card card">
          <div class="card-icon" style="background: linear-gradient(135deg, #2196f3, #03a9f4)">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="card-content">
            <span class="value">{{ report.totalDays || 0 }}</span>
            <span class="label">记录天数</span>
          </div>
        </div>
      </div>
      
      <!-- 周环比对比 -->
      <section class="comparison-section">
        <h3 class="section-title">
          <el-icon><TrendingUp /></el-icon>
          周环比对比
          <span class="week-range" v-if="weeklyComparison.currentWeekStart">
            ({{ formatDateRange(weeklyComparison) }})
          </span>
        </h3>
        <div class="comparison-cards">
          <div class="comparison-card card">
            <div class="card-header">
              <span class="label">总睡眠时长</span>
              <span class="icon-clock">
                <el-icon><Clock /></el-icon>
              </span>
            </div>
            <div class="card-body">
              <div class="current-value">
                {{ formatDuration(weeklyComparison.totalDuration?.currentValue) }}
              </div>
              <div class="change-info" v-if="weeklyComparison.totalDuration?.changeValue != null && weeklyComparison.totalDuration?.previousValue != null">
                <span :class="['change-badge', { positive: weeklyComparison.totalDuration.isPositive, negative: !weeklyComparison.totalDuration.isPositive }]">
                  <el-icon v-if="weeklyComparison.totalDuration.isPositive"><ArrowUp /></el-icon>
                  <el-icon v-else><ArrowDown /></el-icon>
                  {{ Math.abs(weeklyComparison.totalDuration.changeRate) }}%
                </span>
                <span class="change-text">
                  较上周{{ weeklyComparison.totalDuration.isPositive ? '增加' : '减少' }}
                  {{ formatDuration(Math.abs(weeklyComparison.totalDuration.changeValue)) }}
                </span>
              </div>
              <div class="previous-value" v-else-if="weeklyComparison.totalDuration?.previousValue != null">
                上周: {{ formatDuration(weeklyComparison.totalDuration.previousValue) }}
              </div>
            </div>
          </div>
          
          <div class="comparison-card card">
            <div class="card-header">
              <span class="label">深睡比例</span>
              <span class="icon-moon">
                <el-icon><Moon /></el-icon>
              </span>
            </div>
            <div class="card-body">
              <div class="current-value">
                {{ weeklyComparison.deepSleepRatio?.currentValue || '--' }}%
              </div>
              <div class="change-info" v-if="weeklyComparison.deepSleepRatio?.changeValue != null && weeklyComparison.deepSleepRatio?.previousValue != null">
                <span :class="['change-badge', { positive: weeklyComparison.deepSleepRatio.isPositive, negative: !weeklyComparison.deepSleepRatio.isPositive }]">
                  <el-icon v-if="weeklyComparison.deepSleepRatio.isPositive"><ArrowUp /></el-icon>
                  <el-icon v-else><ArrowDown /></el-icon>
                  {{ Math.abs(weeklyComparison.deepSleepRatio.changeRate) }}%
                </span>
                <span class="change-text">
                  较上周{{ weeklyComparison.deepSleepRatio.isPositive ? '上升' : '下降' }}
                  {{ Math.abs(weeklyComparison.deepSleepRatio.changeValue) }}%
                </span>
              </div>
              <div class="previous-value" v-else-if="weeklyComparison.deepSleepRatio?.previousValue != null">
                上周: {{ weeklyComparison.deepSleepRatio.previousValue }}%
              </div>
            </div>
          </div>
          
          <div class="comparison-card card">
            <div class="card-header">
              <span class="label">质量评分</span>
              <span class="icon-star">
                <el-icon><Star /></el-icon>
              </span>
            </div>
            <div class="card-body">
              <div class="current-value">
                {{ weeklyComparison.qualityScore?.currentValue || '--' }}分
              </div>
              <div class="change-info" v-if="weeklyComparison.qualityScore?.changeValue != null && weeklyComparison.qualityScore?.previousValue != null">
                <span :class="['change-badge', { positive: weeklyComparison.qualityScore.isPositive, negative: !weeklyComparison.qualityScore.isPositive }]">
                  <el-icon v-if="weeklyComparison.qualityScore.isPositive"><ArrowUp /></el-icon>
                  <el-icon v-else><ArrowDown /></el-icon>
                  {{ Math.abs(weeklyComparison.qualityScore.changeRate) }}%
                </span>
                <span class="change-text">
                  较上周{{ weeklyComparison.qualityScore.isPositive ? '提高' : '降低' }}
                  {{ Math.abs(weeklyComparison.qualityScore.changeValue) }}分
                </span>
              </div>
              <div class="previous-value" v-else-if="weeklyComparison.qualityScore?.previousValue != null">
                上周: {{ weeklyComparison.qualityScore.previousValue }}分
              </div>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 睡眠质量分布 -->
      <section class="chart-section">
        <h3 class="section-title">
          <el-icon><PieChart /></el-icon>
          睡眠质量分布
        </h3>
        <div class="card">
          <div ref="distributionChartRef" class="chart"></div>
        </div>
      </section>
      
      <!-- 睡眠阶段占比 -->
      <section class="chart-section">
        <h3 class="section-title">
          <el-icon><DataLine /></el-icon>
          睡眠阶段占比
        </h3>
        <div class="card">
          <div ref="stageChartRef" class="chart"></div>
        </div>
      </section>
      
      <!-- 趋势图 -->
      <section class="chart-section">
        <h3 class="section-title">
          <el-icon><TrendCharts /></el-icon>
          睡眠趋势
        </h3>
        <div class="trend-tabs">
          <el-radio-group v-model="trendType" @change="updateTrendChart">
            <el-radio-button label="week">周趋势</el-radio-button>
            <el-radio-button label="month">月趋势</el-radio-button>
          </el-radio-group>
        </div>
        <div class="card">
          <div ref="trendChartRef" class="chart chart-lg"></div>
        </div>
      </section>
      
      <!-- 影响因素分析 -->
      <section class="chart-section" v-if="factorAnalysis.hasData">
        <h3 class="section-title">
          <el-icon><Connection /></el-icon>
          影响因素分析
        </h3>
        <div class="card">
          <div ref="factorChartRef" class="chart"></div>
          <div class="factor-summary" v-if="factorAnalysis.deviceAnalysis">
            <div class="factor-item">
              <span class="label">使用电子设备</span>
              <span class="value">平均 {{ factorAnalysis.deviceAnalysis.withDevice?.toFixed(0) || 0 }} 分</span>
            </div>
            <div class="factor-item">
              <span class="label">未使用电子设备</span>
              <span class="value">平均 {{ factorAnalysis.deviceAnalysis.withoutDevice?.toFixed(0) || 0 }} 分</span>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 改善建议 -->
      <section class="suggestions-section">
        <h3 class="section-title">
          <el-icon><Promotion /></el-icon>
          改善建议
        </h3>
        <div class="suggestions-list">
          <div class="suggestion-item card" v-for="(suggestion, index) in report.suggestions" :key="index">
            <el-icon><InfoFilled /></el-icon>
            <span>{{ suggestion }}</span>
          </div>
        </div>
      </section>
    </div>
    
    <!-- 无数据状态 -->
    <div class="empty-state card" v-else>
      <el-icon><DataAnalysis /></el-icon>
      <p>暂无足够的睡眠数据进行分析</p>
      <el-button type="primary" @click="$router.push('/record')">去记录睡眠</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getAnalysisReport, getWeekTrend, getMonthTrend, getFactorAnalysis, getWeeklyComparison } from '@/api/sleep'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import {
  Star,
  Clock,
  Calendar,
  TrendingUp,
  ArrowUp,
  ArrowDown,
  Moon,
  PieChart,
  DataLine,
  TrendCharts,
  Connection,
  Promotion,
  InfoFilled,
  DataAnalysis
} from '@element-plus/icons-vue'

const dateRange = ref([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])

const report = ref({ hasData: false })
const factorAnalysis = ref({ hasData: false })
const weeklyComparison = ref({})
const trendType = ref('week')
const trendData = ref([])

const distributionChartRef = ref()
const stageChartRef = ref()
const trendChartRef = ref()
const factorChartRef = ref()

let distributionChart = null
let stageChart = null
let trendChart = null
let factorChart = null

function formatDuration(minutes) {
  if (!minutes) return '--'
  const hours = Math.floor(minutes / 60)
  const mins = Math.round(minutes % 60)
  return `${hours}h${mins}m`
}

function formatDateRange(data) {
  if (!data || !data.currentWeekStart || !data.currentWeekEnd) return ''
  const start = dayjs(data.currentWeekStart).format('MM/DD')
  const end = dayjs(data.currentWeekEnd).format('MM/DD')
  return `${start}-${end}`
}

function initDistributionChart() {
  if (!distributionChartRef.value || !report.value.scoreDistribution) return
  
  distributionChart = echarts.init(distributionChartRef.value)
  
  const data = [
    { value: report.value.scoreDistribution.excellent || 0, name: '优秀(85+)', itemStyle: { color: '#4caf50' } },
    { value: report.value.scoreDistribution.good || 0, name: '良好(70-84)', itemStyle: { color: '#8bc34a' } },
    { value: report.value.scoreDistribution.fair || 0, name: '一般(50-69)', itemStyle: { color: '#ff9800' } },
    { value: report.value.scoreDistribution.poor || 0, name: '较差(<50)', itemStyle: { color: '#f44336' } }
  ]
  
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: '#243044',
      borderColor: '#37474f',
      textStyle: { color: '#fff' }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: { color: '#b0bec5' }
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      label: { show: false },
      data: data
    }]
  }
  
  distributionChart.setOption(option)
}

function initStageChart() {
  if (!stageChartRef.value || !report.value.stageRatio) return
  
  stageChart = echarts.init(stageChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#243044',
      borderColor: '#37474f',
      textStyle: { color: '#fff' },
      formatter: params => {
        return params.map(p => `${p.seriesName}: ${p.value.toFixed(1)}%`).join('<br/>')
      }
    },
    legend: {
      data: ['深睡眠', '浅睡眠', 'REM睡眠'],
      textStyle: { color: '#b0bec5' }
    },
    grid: {
      top: 50,
      right: 20,
      bottom: 30,
      left: 50
    },
    xAxis: {
      type: 'category',
      data: ['睡眠阶段占比'],
      axisLine: { lineStyle: { color: '#37474f' } },
      axisLabel: { color: '#78909c' }
    },
    yAxis: {
      type: 'value',
      max: 100,
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#37474f', type: 'dashed' } },
      axisLabel: { color: '#78909c', formatter: '{value}%' }
    },
    series: [
      {
        name: '深睡眠',
        type: 'bar',
        stack: 'total',
        data: [report.value.stageRatio.deep || 0],
        itemStyle: { color: '#1a237e' }
      },
      {
        name: '浅睡眠',
        type: 'bar',
        stack: 'total',
        data: [report.value.stageRatio.light || 0],
        itemStyle: { color: '#534bae' }
      },
      {
        name: 'REM睡眠',
        type: 'bar',
        stack: 'total',
        data: [report.value.stageRatio.rem || 0],
        itemStyle: { color: '#7c4dff' }
      }
    ]
  }
  
  stageChart.setOption(option)
}

async function updateTrendChart() {
  try {
    const res = trendType.value === 'week' 
      ? await getWeekTrend() 
      : await getMonthTrend()
    trendData.value = res.data || []
    initTrendChart()
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

function initTrendChart() {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const dates = trendData.value.map(item => dayjs(item.date).format('MM/DD'))
  const scores = trendData.value.map(item => item.score)
  
  const option = {
    grid: {
      top: 20,
      right: 20,
      bottom: 30,
      left: 50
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
      symbolSize: 6,
      lineStyle: { color: '#7c4dff', width: 2 },
      itemStyle: { color: '#7c4dff' },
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
      textStyle: { color: '#fff' }
    }
  }
  
  trendChart.setOption(option)
}

function initFactorChart() {
  if (!factorChartRef.value || !factorAnalysis.value.activityImpact) return
  
  factorChart = echarts.init(factorChartRef.value)
  
  const activities = Object.keys(factorAnalysis.value.activityImpact)
  const scores = Object.values(factorAnalysis.value.activityImpact)
  
  const option = {
    grid: {
      top: 20,
      right: 20,
      bottom: 30,
      left: 80
    },
    xAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#37474f', type: 'dashed' } },
      axisLabel: { color: '#78909c' }
    },
    yAxis: {
      type: 'category',
      data: activities,
      axisLine: { lineStyle: { color: '#37474f' } },
      axisLabel: { color: '#78909c' }
    },
    series: [{
      type: 'bar',
      data: scores.map(s => s.toFixed(1)),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#534bae' },
          { offset: 1, color: '#7c4dff' }
        ])
      },
      barWidth: 20
    }],
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#243044',
      borderColor: '#37474f',
      textStyle: { color: '#fff' },
      formatter: params => `${params[0].name}: ${params[0].value}分`
    }
  }
  
  factorChart.setOption(option)
}

async function loadData() {
  try {
    const [reportRes, factorRes, weeklyRes] = await Promise.all([
      getAnalysisReport({
        startDate: dateRange.value[0],
        endDate: dateRange.value[1]
      }),
      getFactorAnalysis(),
      getWeeklyComparison()
    ])
    
    report.value = reportRes.data || { hasData: false }
    factorAnalysis.value = factorRes.data || { hasData: false }
    weeklyComparison.value = weeklyRes.data || {}
    
    if (report.value.hasData) {
      setTimeout(() => {
        initDistributionChart()
        initStageChart()
        updateTrendChart()
        initFactorChart()
      }, 100)
    }
  } catch (error) {
    console.error('加载分析数据失败:', error)
  }
}

function handleResize() {
  distributionChart?.resize()
  stageChart?.resize()
  trendChart?.resize()
  factorChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  distributionChart?.dispose()
  stageChart?.dispose()
  trendChart?.dispose()
  factorChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.analysis-page {
  .page-title {
    font-size: $font-size-xl;
    color: $text-primary;
    margin-bottom: $spacing-lg;
  }
}

.date-range {
  margin-bottom: $spacing-lg;
  
  :deep(.el-date-editor) {
    width: 100%;
  }
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $spacing-md;
  margin-bottom: $spacing-lg;
  
  @media (max-width: $breakpoint-sm) {
    grid-template-columns: 1fr;
  }
}

.overview-card {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  
  .card-icon {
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
  
  .card-content {
    display: flex;
    flex-direction: column;
    
    .value {
      font-size: $font-size-xl;
      font-weight: 700;
      color: $text-primary;
    }
    
    .label {
      font-size: $font-size-xs;
      color: $text-muted;
    }
  }
}

.chart-section {
  margin-bottom: $spacing-lg;
}

.chart {
  height: 250px;
}

.chart-lg {
  height: 300px;
}

.trend-tabs {
  margin-bottom: $spacing-md;
  
  :deep(.el-radio-button__inner) {
    background: $bg-card;
    border-color: $border-color;
    color: $text-secondary;
  }
  
  :deep(.el-radio-button.is-active .el-radio-button__inner) {
    background: $primary-light;
    border-color: $primary-light;
    color: white;
  }
}

.factor-summary {
  display: flex;
  justify-content: space-around;
  padding-top: $spacing-md;
  border-top: 1px solid $border-color;
  margin-top: $spacing-md;
  
  .factor-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: $spacing-xs;
    
    .label {
      font-size: $font-size-sm;
      color: $text-muted;
    }
    
    .value {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $primary-light;
    }
  }
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: $spacing-md;
  
  .el-icon {
    font-size: 20px;
    color: $success-color;
    flex-shrink: 0;
    margin-top: 2px;
  }
  
  span {
    color: $text-secondary;
    line-height: 1.6;
  }
}

.empty-state {
  text-align: center;
  padding: $spacing-xxl;
  
  .el-icon {
    font-size: 64px;
    color: $border-color;
    margin-bottom: $spacing-md;
  }
  
  p {
    color: $text-muted;
    margin-bottom: $spacing-lg;
  }
}

.comparison-section {
  margin-bottom: $spacing-lg;
  
  .section-title {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: $spacing-md;
    
    .el-icon {
      color: $primary-light;
    }
    
    .week-range {
      font-size: $font-size-sm;
      font-weight: normal;
      color: $text-muted;
      margin-left: $spacing-xs;
    }
  }
  
  .comparison-cards {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-md;
    
    @media (max-width: $breakpoint-sm) {
      grid-template-columns: 1fr;
    }
  }
  
  .comparison-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: $spacing-md;
      
      .label {
        font-size: $font-size-sm;
        color: $text-muted;
      }
      
      .el-icon {
        font-size: 20px;
        color: $primary-light;
      }
    }
    
    .card-body {
      .current-value {
        font-size: $font-size-xxl;
        font-weight: 700;
        color: $text-primary;
        margin-bottom: $spacing-sm;
      }
      
      .change-info {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        margin-bottom: $spacing-xs;
        
        .change-badge {
          display: inline-flex;
          align-items: center;
          gap: 2px;
          padding: 2px 8px;
          border-radius: $radius-sm;
          font-size: $font-size-xs;
          font-weight: 600;
          
          &.positive {
            background: rgba(76, 175, 80, 0.15);
            color: $success-color;
          }
          
          &.negative {
            background: rgba(244, 67, 54, 0.15);
            color: $error-color;
          }
          
          .el-icon {
            font-size: 12px;
          }
        }
        
        .change-text {
          font-size: $font-size-xs;
          color: $text-muted;
        }
      }
      
      .previous-value {
        font-size: $font-size-xs;
        color: $text-muted;
      }
    }
  }
}
</style>
