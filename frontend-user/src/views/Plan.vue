<template>
  <div class="page-container plan-page">
    <h2 class="page-title">睡眠计划</h2>
    
    <!-- 我的计划 -->
    <section class="my-plans" v-if="myPlans.length">
      <h3 class="section-title">
        <el-icon><User /></el-icon>
        我的计划
      </h3>
      <div class="plan-list">
        <div 
          class="plan-card card" 
          v-for="plan in myPlans" 
          :key="plan.id"
          @click="$router.push(`/plan/${plan.id}`)"
        >
          <div class="plan-header">
            <h4>{{ plan.name }}</h4>
            <el-tag :type="getStatusType(plan.userPlanStatus)" size="small">
              {{ getStatusText(plan.userPlanStatus) }}
            </el-tag>
          </div>
          <p class="plan-desc">{{ plan.description }}</p>
          <div class="plan-progress">
            <el-progress :percentage="plan.progress || 0" :stroke-width="8" />
            <span>{{ plan.progress || 0 }}%</span>
          </div>
          <div class="plan-meta">
            <span><el-icon><Calendar /></el-icon>{{ plan.totalDays }}天</span>
            <span v-if="plan.startDate">{{ formatDate(plan.startDate) }} 开始</span>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 系统计划 -->
    <section class="system-plans">
      <h3 class="section-title">
        <el-icon><Flag /></el-icon>
        推荐计划
      </h3>
      <div class="plan-list">
        <div 
          class="plan-card card" 
          v-for="plan in systemPlans" 
          :key="plan.id"
        >
          <div class="plan-header">
            <h4>{{ plan.name }}</h4>
            <el-tag v-if="plan.joined" type="success" size="small">已加入</el-tag>
          </div>
          <p class="plan-desc">{{ plan.description }}</p>
          <div class="plan-meta">
            <span><el-icon><Calendar /></el-icon>{{ plan.totalDays }}天</span>
          </div>
          <el-button 
            type="primary" 
            :disabled="plan.joined"
            @click="handleJoin(plan)"
          >
            {{ plan.joined ? '已加入' : '加入计划' }}
          </el-button>
        </div>
      </div>
    </section>
    
    <!-- 创建自定义计划 -->
    <section class="create-plan">
      <h3 class="section-title">
        <el-icon><Plus /></el-icon>
        创建计划
      </h3>
      <div class="card create-card" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        <span>创建自定义睡眠计划</span>
      </div>
    </section>
    
    <!-- 创建计划对话框 -->
    <el-dialog v-model="showCreateDialog" width="auto" :show-close="false" :append-to-body="true" class="form-dialog" align-center>
      <template #header>
        <span class="dialog-title">创建睡眠计划</span>
      </template>
      <el-form ref="formRef" :model="createForm" :rules="rules" label-position="top" class="plan-form">
        <el-form-item label="计划名称" prop="name">
          <el-input v-model="createForm.name" placeholder="例如：30天早睡计划" />
        </el-form-item>
        <el-form-item label="计划描述" prop="description">
          <el-input v-model="createForm.description" type="textarea" :rows="2" placeholder="描述您的计划目标" />
        </el-form-item>
        <el-form-item label="计划天数" prop="totalDays">
          <el-input v-model.number="createForm.totalDays" type="number" :min="7" :max="90" placeholder="计划天数" style="width: 150px">
            <template #suffix>天</template>
          </el-input>
        </el-form-item>
        <el-form-item label="每日任务">
          <div class="task-list">
            <div class="task-item" v-for="(task, index) in createForm.tasks" :key="index">
              <el-input v-model="task.taskName" placeholder="任务名称" />
              <el-button type="danger" :icon="Delete" circle @click="removeTask(index)" />
            </div>
            <el-button type="primary" plain @click="addTask">
              <el-icon><Plus /></el-icon>
              添加任务
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" size="small" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSystemPlans, getMyPlans, joinPlan, createPlan } from '@/api/plan'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const systemPlans = ref([])
const myPlans = ref([])
const showCreateDialog = ref(false)
const creating = ref(false)
const formRef = ref()

const createForm = reactive({
  name: '',
  description: '',
  totalDays: 21,
  tasks: [{ dayNumber: 1, taskName: '', taskDescription: '', taskType: 'daily' }]
})

const rules = {
  name: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  totalDays: [{ required: true, message: '请设置计划天数', trigger: 'change' }]
}

function getStatusType(status) {
  const types = { 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '未开始', 1: '进行中', 2: '已完成', 3: '已放弃' }
  return texts[status] || '未知'
}

function formatDate(date) {
  return dayjs(date).format('MM月DD日')
}

function addTask() {
  createForm.tasks.push({
    dayNumber: createForm.tasks.length + 1,
    taskName: '',
    taskDescription: '',
    taskType: 'daily'
  })
}

function removeTask(index) {
  createForm.tasks.splice(index, 1)
}

async function loadPlans() {
  try {
    const [systemRes, myRes] = await Promise.all([
      getSystemPlans(),
      getMyPlans()
    ])
    systemPlans.value = systemRes.data || []
    myPlans.value = myRes.data || []
  } catch (error) {
    console.error('加载计划失败:', error)
  }
}

async function handleJoin(plan) {
  try {
    await joinPlan(plan.id)
    ElMessage.success('加入计划成功')
    loadPlans()
  } catch (error) {
    console.error('加入失败:', error)
  }
}

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  creating.value = true
  try {
    await createPlan({
      ...createForm,
      tasks: createForm.tasks.filter(t => t.taskName).map((t, i) => ({
        ...t,
        dayNumber: i + 1
      }))
    })
    ElMessage.success('计划创建成功')
    showCreateDialog.value = false
    resetForm()
    loadPlans()
  } catch (error) {
    console.error('创建失败:', error)
  } finally {
    creating.value = false
  }
}

function resetForm() {
  createForm.name = ''
  createForm.description = ''
  createForm.totalDays = 21
  createForm.tasks = [{ dayNumber: 1, taskName: '', taskDescription: '', taskType: 'daily' }]
}

onMounted(() => {
  loadPlans()
})
</script>

<style lang="scss" scoped>
.plan-page {
  .page-title {
    font-size: $font-size-xl;
    color: $text-primary;
    margin-bottom: $spacing-lg;
  }
}

.my-plans, .system-plans, .create-plan {
  margin-bottom: $spacing-xl;
}

.plan-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.plan-card {
  cursor: pointer;
  
  .plan-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    h4 {
      font-size: $font-size-base;
      color: $text-primary;
    }
  }
  
  .plan-desc {
    font-size: $font-size-sm;
    color: $text-muted;
    margin-bottom: $spacing-md;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .plan-progress {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    margin-bottom: $spacing-md;
    
    .el-progress {
      flex: 1;
    }
    
    span {
      font-size: $font-size-sm;
      color: $primary-light;
      font-weight: 600;
    }
  }
  
  .plan-meta {
    display: flex;
    gap: $spacing-lg;
    font-size: $font-size-sm;
    color: $text-muted;
    margin-bottom: $spacing-md;
    
    span {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
    }
  }
  
  .el-button {
    width: 100%;
  }
}

.create-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: $spacing-md;
  padding: $spacing-xl;
  cursor: pointer;
  border: 2px dashed $border-color;
  background: transparent;
  
  &:hover {
    border-color: $primary-light;
    
    .el-icon, span {
      color: $primary-light;
    }
  }
  
  .el-icon {
    font-size: 32px;
    color: $text-muted;
  }
  
  span {
    color: $text-muted;
  }
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
  width: 100%;
  
  .task-item {
    display: flex;
    gap: $spacing-sm;
    padding: $spacing-sm;
    background: $bg-secondary;
    border-radius: $radius-md;
    border: 1px solid $border-color;
    
    .el-input {
      flex: 1;
      
      :deep(.el-input__wrapper) {
        border-radius: $radius-md !important;
      }
    }
    
    .el-button {
      flex-shrink: 0;
    }
  }
  
  > .el-button {
    border-radius: $radius-md;
  }
}

.plan-form {
  min-width: 280px;
  max-width: 400px;
}
</style>
