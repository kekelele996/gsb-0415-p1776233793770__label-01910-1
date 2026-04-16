<template>
  <div class="dashboard-page">
    <h2>仪表盘</h2>
    
    <div class="stat-cards">
      <el-card class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #7c4dff, #536dfe)">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <span class="value">{{ stats.totalUsers || 0 }}</span>
          <span class="label">总用户数</span>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #4caf50, #8bc34a)">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-info">
          <span class="value">{{ stats.totalRecords || 0 }}</span>
          <span class="label">睡眠记录</span>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #ff9800, #ffc107)">
          <el-icon><Headset /></el-icon>
        </div>
        <div class="stat-info">
          <span class="value">{{ stats.totalAudios || 0 }}</span>
          <span class="label">音频资源</span>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #2196f3, #03a9f4)">
          <el-icon><Reading /></el-icon>
        </div>
        <div class="stat-info">
          <span class="value">{{ stats.totalArticles || 0 }}</span>
          <span class="label">知识文章</span>
        </div>
      </el-card>
    </div>
    
    <el-row :gutter="24">
      <el-col :span="12">
        <el-card>
          <template #header>今日数据</template>
          <div class="today-stats">
            <div class="today-item">
              <span class="value">{{ stats.todayRecords || 0 }}</span>
              <span class="label">今日睡眠记录</span>
            </div>
            <div class="today-item">
              <span class="value">{{ stats.activeUsers || 0 }}</span>
              <span class="label">活跃用户</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>系统计划</template>
          <div class="plan-stats">
            <span class="value">{{ stats.totalPlans || 0 }}</span>
            <span class="label">个系统睡眠计划</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStatistics } from '@/api/admin'

const stats = ref({})

async function loadStats() {
  try {
    const res = await getStatistics()
    stats.value = res.data || {}
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  h2 {
    margin-bottom: 24px;
    
    @media (max-width: 768px) {
      margin-bottom: 16px;
      font-size: 18px;
    }
  }
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 24px;
  
  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  @media (max-width: 576px) {
    grid-template-columns: 1fr;
    gap: 12px;
    margin-bottom: 16px;
  }
}

.stat-card {
  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    gap: 16px;
    
    @media (max-width: 768px) {
      gap: 12px;
      padding: 16px;
    }
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    
    @media (max-width: 768px) {
      width: 48px;
      height: 48px;
      border-radius: 10px;
    }
    
    .el-icon {
      font-size: 28px;
      color: white;
      
      @media (max-width: 768px) {
        font-size: 24px;
      }
    }
  }
  
  .stat-info {
    display: flex;
    flex-direction: column;
    
    .value {
      font-size: 28px;
      font-weight: 700;
      color: #303133;
      
      @media (max-width: 768px) {
        font-size: 24px;
      }
    }
    
    .label {
      font-size: 14px;
      color: #909399;
      
      @media (max-width: 768px) {
        font-size: 13px;
      }
    }
  }
}

.today-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
  
  @media (max-width: 768px) {
    padding: 16px 0;
  }
}

.today-item, .plan-stats {
  text-align: center;
  
  .value {
    display: block;
    font-size: 32px;
    font-weight: 700;
    color: #7c4dff;
    
    @media (max-width: 768px) {
      font-size: 26px;
    }
  }
  
  .label {
    font-size: 14px;
    color: #909399;
    
    @media (max-width: 768px) {
      font-size: 13px;
    }
  }
}

.plan-stats {
  padding: 30px 0;
  
  @media (max-width: 768px) {
    padding: 20px 0;
  }
}

// 响应式 el-row
@media (max-width: 768px) {
  .el-row {
    display: block;
    
    .el-col {
      width: 100%;
      max-width: 100%;
      margin-bottom: 16px;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}
</style>
