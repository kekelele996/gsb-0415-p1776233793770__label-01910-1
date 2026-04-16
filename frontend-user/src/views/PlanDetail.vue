<template>
  <div class="page-container plan-detail-page">
    <div class="page-header">
      <el-button :icon="ArrowLeft" circle @click="$router.back()" />
      <h2>{{ progress.planName }}</h2>
    </div>
    
    <div class="progress-overview card" v-if="progress.planId">
      <div class="progress-ring">
        <el-progress 
          type="circle" 
          :percentage="progress.progress || 0"
          :width="120"
          :stroke-width="10"
          color="#7c4dff"
        />
      </div>
      <div class="progress-info">
        <div class="info-item">
          <span class="value">第 {{ progress.currentDay }} 天</span>
          <span class="label">当前进度</span>
        </div>
        <div class="info-item">
          <span class="value">{{ progress.totalDays }} 天</span>
          <span class="label">总天数</span>
        </div>
        <div class="info-item">
          <span class="value">{{ completedCount }}</span>
          <span class="label">已完成任务</span>
        </div>
      </div>
    </div>
    
    <section class="tasks-section">
      <h3 class="section-title">
        <el-icon><List /></el-icon>
        任务列表
      </h3>
      
      <div class="task-list">
        <div 
          class="task-item card" 
          v-for="task in progress.tasks" 
          :key="task.taskId"
          :class="{ completed: task.completed, current: task.dayNumber === progress.currentDay }"
        >
          <div class="task-day">
            <span class="day-num">{{ task.dayNumber }}</span>
            <span class="day-label">天</span>
          </div>
          <div class="task-content">
            <h4>{{ task.taskName }}</h4>
            <p v-if="task.taskDescription">{{ task.taskDescription }}</p>
            <span class="checkin-date" v-if="task.completed">
              <el-icon><Check /></el-icon>
              {{ formatDate(task.checkinDate) }} 已完成
            </span>
          </div>
          <el-button 
            v-if="!task.completed && task.dayNumber <= progress.currentDay"
            type="primary"
            size="small"
            :loading="checkingIn === task.taskId"
            @click="handleCheckin(task)"
          >
            打卡
          </el-button>
          <el-icon v-else-if="task.completed" class="check-icon"><CircleCheck /></el-icon>
          <el-icon v-else class="lock-icon"><Lock /></el-icon>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProgress, checkin } from '@/api/plan'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const planId = route.params.id

const progress = ref({})
const checkingIn = ref(null)

const completedCount = computed(() => {
  return progress.value.tasks?.filter(t => t.completed).length || 0
})

function formatDate(date) {
  return dayjs(date).format('MM月DD日')
}

async function loadProgress() {
  try {
    const res = await getProgress(planId)
    progress.value = res.data || {}
  } catch (error) {
    console.error('加载进度失败:', error)
  }
}

async function handleCheckin(task) {
  checkingIn.value = task.taskId
  try {
    await checkin({
      planId: Number(planId),
      taskId: task.taskId
    })
    ElMessage.success('打卡成功！')
    loadProgress()
  } catch (error) {
    console.error('打卡失败:', error)
  } finally {
    checkingIn.value = null
  }
}

onMounted(() => {
  loadProgress()
})
</script>

<style lang="scss" scoped>
.plan-detail-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
    
    h2 {
      font-size: $font-size-xl;
      color: $text-primary;
    }
  }
}

.progress-overview {
  display: flex;
  align-items: center;
  gap: $spacing-xl;
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;
  
  @media (max-width: $breakpoint-sm) {
    flex-direction: column;
  }
}

.progress-ring {
  flex-shrink: 0;
}

.progress-info {
  display: flex;
  gap: $spacing-xl;
  flex-wrap: wrap;
  
  .info-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    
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

.tasks-section {
  margin-top: $spacing-lg;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.task-item {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  opacity: 0.6;
  
  &.current {
    opacity: 1;
    border-color: $primary-light;
    box-shadow: $shadow-glow;
  }
  
  &.completed {
    opacity: 1;
    
    .task-day {
      background: $success-color;
    }
  }
}

.task-day {
  width: 50px;
  height: 50px;
  background: $bg-secondary;
  border-radius: $radius-md;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  
  .day-num {
    font-size: $font-size-lg;
    font-weight: 700;
    color: $text-primary;
  }
  
  .day-label {
    font-size: $font-size-xs;
    color: $text-muted;
  }
}

.task-content {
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
  }
  
  .checkin-date {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    font-size: $font-size-xs;
    color: $success-color;
  }
}

.check-icon {
  font-size: 24px;
  color: $success-color;
}

.lock-icon {
  font-size: 20px;
  color: $text-muted;
}
</style>
