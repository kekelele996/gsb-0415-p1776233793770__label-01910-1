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
      <!-- 周环比对比 -->
    <div class="comparison-section card" v-if="weekComparison">
      <div v-if="!weekComparison.hasData" class="comparison-empty">
        <el-icon><DataAnalysis /></el-icon>
        <p>暂无足够的历史数据进行周环比对比</p>
      </div>
      
      <template v-else>
      <div class="comparison-header">
        <h3 class="section-title">
          <el-icon><TrendCharts /></el-icon>
          周环比对比
        </h3>
        <div class="date-range-info">
          <span class="date-label">本周 {{ weekComparison.currentWeekStart }} ~ {{ weekComparison.currentWeekEnd }}</span>
          <span class="vs">VS</span>
          <span class="date-label">上周 {{ weekComparison.lastWeekStart }} ~ {{ weekComparison.lastWeekEnd }}</span>
        </div>
      </div>
      
      <div class="comparison-items">
        <div class="comparison-item">
          <div class="item-header">
            <span class="item-label">总睡眠时长</span>
            <span 
              class="change-tag"
              :class="{
                'increase': weekComparison.totalDuration.changeDirection === 1,
                'decrease': weekComparison.totalDuration.changeDirection === -1,
                'flat': weekComparison.totalDuration.changeDirection === 0
              }"
            >
              <span v-if="weekComparison.totalDuration.changeDirection === 1">+{{ weekComparison.totalDuration.changeValue }}m (+{{ weekComparison.totalDuration.changeRate }}%)</span>
              <span v-if="weekComparison.totalDuration.changeDirection === -1">{{ weekComparison.totalDuration.changeValue }}m ({{ weekComparison.totalDuration.changeRate }}%)</span>
              <span v-if="weekComparison.totalDuration.changeDirection === 0">持平</span>
            </span>
          </div>
          <div class="item-content">
            <div class="current-value">
              <span class="value">{{ Math.round(weekComparison.totalDuration.currentValue / 60) }}h{{ Math.round(weekComparison.totalDuration.currentValue % 60) }}m</span>
              <span class="sub-label">本周</span>
            </div>
            <div class="divider"></div>
            <div class="last-value">
              <span class="value">{{ Math.round(weekComparison.totalDuration.lastValue / 60) }}h{{ Math.round(weekComparison.totalDuration.lastValue % 60) }}m</span>
              <span class="sub-label">上周</span>
            </div>
       </div>
       </template>
     </div>
        
        <div class="comparison-item">
          <div class="item-header">
            <span class="item-label">深睡比例</span>
            <span 
              class="change-tag"
              :class="{
                'increase': weekComparison.deepSleepRatio.changeDirection === 1,
                'decrease': weekComparison.deepSleepRatio.changeDirection === -1,
                'flat': weekComparison.deepSleepRatio.changeDirection === 0
              }"
            >
              <span v-if="weekComparison.deepSleepRatio.changeDirection === 1">+{{ weekComparison.deepSleepRatio.changeValue }}% (+{{ weekComparison.deepSleepRatio.changeRate }}%)</span>
              <span v-if="weekComparison.deepSleepRatio.changeDirection === -1">{{ weekComparison.deepSleepRatio.changeValue }}% ({{ weekComparison.deepSleepRatio.changeRate }}%)</span>
              <span v-if="weekComparison.deepSleepRatio.changeDirection === 0">持平</span>
            </span>
          </div>
          <div class="item-content">
            <div class="current-value">
              <span class="value">{{ weekComparison.deepSleepRatio.currentValue.toFixed(1) }}%</span>
              <span class="sub-label">本周</span>
            </div>
            <div class="divider"></div>
            <div class="last-value">
              <span class="value">{{ weekComparison.deepSleepRatio.lastValue.toFixed(1) }}%</span>
              <span class="sub-label">上周</span>
            </div>
          </div>
        </div>
        
        <div class="comparison-item">
          <div class="item-header">
            <span class="item-label">质量评分</span>
            <span 
              class="change-tag"
              :class="{
                'increase': weekComparison.qualityScore.changeDirection === 1,
                'decrease': weekComparison.qualityScore.changeDirection === -1,
                'flat': weekComparison.qualityScore.changeDirection === 0
              }"
            >
              <span v-if="weekComparison.qualityScore.changeDirection === 1">+{{ weekComparison.qualityScore.changeValue }} (+{{ weekComparison.qualityScore.changeRate }}%)</span>
              <span v-if="weekComparison.qualityScore.changeDirection === -1">{{ weekComparison.qualityScore.changeValue }} ({{ weekComparison.qualityScore.changeRate }}%)</span>
              <span v-if="weekComparison.qualityScore.changeDirection === 0">持平</span>
            </span>
          </div>
          <div class="item-content">
            <div class="current-value">
              <span class="value">{{ weekComparison.qualityScore.currentValue.toFixed(1) }}</span>
              <span class="sub-label">本周</span>
            </div>
            <div class="divider"></div>
            <div class="last-value">
              <span class="value">{{ weekComparison.qualityScore.lastValue.toFixed(1) }}</span>
              <span class="sub-label">上周</span>
            </div>
          </div>
       </div>
       </template>
     </div>
     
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
import { getAnalysisReport, getWeekTrend, getMonthTrend, getFactorAnalysis, getWeekOverWeekComparison } from '@/api/sleep'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const dateRange = ref([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])

const report = ref({ hasData: false })
const factorAnalysis = ref({ hasData: false })
const trendType = ref('week')
const trendData = ref([])
const weekComparison = ref(null)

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
    const [reportRes, factorRes, comparisonRes] = await Promise.allSettled([
      getAnalysisReport({
        startDate: dateRange.value[0],
        endDate: dateRange.value[1]
      }),
      getFactorAnalysis(),
      getWeekOverWeekComparison()
    ])
    
    report.value = reportRes.status === 'fulfilled' ? (reportRes.value.data || { hasData: false }) : { hasData: false }
    factorAnalysis.value = factorRes.status === 'fulfilled' ? (factorRes.value.data || { hasData: false }) : { hasData: false }
    weekComparison.value = comparisonRes.status === 'fulfilled' ? comparisonRes.value.data : null
    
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

.comparison-section {
  margin-bottom: $spacing-lg;
  padding: $spacing-lg;
  
  .comparison-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: $spacing-xl 0;
    color: $text-muted;
    
    .el-icon {
      font-size: 48px;
      margin-bottom: $spacing-md;
      opacity: 0.5;
    }
    
    p {
      font-size: $font-size-sm;
      margin: 0;
    }
  }
  
  .comparison-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
    
    .section-title {
      margin: 0;
    }
    
    .date-range-info {
      display: flex;
      align-items: center;
      gap: $spacing-md;
      font-size: $font-size-sm;
      color: $text-muted;
      
      .vs {
        font-weight: 700;
        color: $primary-color;
      }
    }
  }
  
  .comparison-items {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-lg;
    
    @media (max-width: $breakpoint-sm) {
      grid-template-columns: 1fr;
    }
    
    .comparison-item {
      display: flex;
      flex-direction: column;
      gap: $spacing-md;
      padding: $spacing-md;
      background: $bg-secondary;
      border-radius: $radius-md;
      
      .item-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .item-label {
          font-size: $font-size-sm;
          color: $text-muted;
          font-weight: 500;
        }
        
        .change-tag {
          padding: 2px 8px;
          border-radius: $radius-sm;
          font-size: $font-size-xs;
          font-weight: 600;
          
          &.increase {
            background: rgba(76, 175, 80, 0.1);
            color: #4caf50;
          }
          
          &.decrease {
            background: rgba(244, 67, 54, 0.1);
            color: #f44336;
          }
          
          &.flat {
            background: rgba(158, 158, 158, 0.1);
            color: #9e9e9e;
          }
        }
      }
      
      .item-content {
        display: flex;
        align-items: center;
        justify-content: space-around;
        
        .current-value,
        .last-value {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          
          .value {
            font-size: $font-size-xl;
            font-weight: 700;
            color: $text-primary;
          }
          
          .sub-label {
            font-size: $font-size-xs;
            color: $text-muted;
          }
        }
        
        .divider {
          width: 1px;
          height: 40px;
          background: $border-color;
        }
      }
    }
  }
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
</style>
