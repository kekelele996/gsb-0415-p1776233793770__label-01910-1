<template>
  <div class="plans-page">
    <div class="page-header">
      <h2>计划管理</h2>
      <el-button type="primary" @click="showDialog()">添加计划</el-button>
    </div>
    
    <el-card>
      <el-table :data="plans" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="totalDays" label="天数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">详情</el-button>
            <el-button type="primary" link size="small" @click="showDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该计划?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadPlans"
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑计划' : '添加计划'" width="700px" class="form-dialog" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="天数" prop="totalDays">
          <el-input v-model.number="form.totalDays" type="number" :min="1" :max="90" placeholder="计划天数" style="width: 150px">
            <template #suffix>天</template>
          </el-input>
        </el-form-item>
        <el-form-item label="任务列表">
          <div class="task-list">
            <div v-for="(task, index) in form.tasks" :key="index" class="task-item">
              <span class="task-index">{{ index + 1 }}</span>
              <el-input v-model="task.taskName" placeholder="任务名称" style="width: 150px" />
              <el-input v-model="task.taskDescription" placeholder="任务描述" style="flex: 1" />
              <el-select v-model="task.taskType" placeholder="类型" style="width: 110px">
                <el-option label="记录" value="record" />
                <el-option label="目标" value="goal" />
                <el-option label="行动" value="action" />
                <el-option label="习惯" value="habit" />
                <el-option label="练习" value="practice" />
                <el-option label="环境" value="environment" />
                <el-option label="回顾" value="review" />
                <el-option label="放松" value="relax" />
                <el-option label="其他" value="other" />
              </el-select>
              <el-button type="danger" :icon="Delete" circle size="small" @click="removeTask(index)" />
            </div>
            <el-button type="primary" :icon="Plus" size="small" @click="addTask">添加任务</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="计划详情" width="600px" align-center>
      <el-descriptions :column="2" border v-if="detailData.plan">
        <el-descriptions-item label="名称">{{ detailData.plan.name }}</el-descriptions-item>
        <el-descriptions-item label="天数">{{ detailData.plan.totalDays }}天</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detailData.plan.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ detailData.plan.createdAt }}</el-descriptions-item>
      </el-descriptions>
      <div class="detail-tasks" v-if="detailData.tasks?.length">
        <h4>任务列表</h4>
        <el-table :data="detailData.tasks" size="small">
          <el-table-column prop="dayNumber" label="天数" width="70" />
          <el-table-column prop="taskName" label="任务名称" />
          <el-table-column prop="taskDescription" label="描述" show-overflow-tooltip />
          <el-table-column prop="taskType" label="类型" width="80">
            <template #default="{ row }">
              {{ taskTypeMap[row.taskType] || row.taskType }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-empty v-else description="暂无任务" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPlanList, getPlanDetail, addPlan, updatePlan, deletePlan } from '@/api/admin'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'

const plans = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const detailVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const isEdit = ref(false)
const editId = ref(null)

const taskTypeMap = {
  record: '记录',
  goal: '目标',
  action: '行动',
  habit: '习惯',
  practice: '练习',
  environment: '环境',
  review: '回顾',
  relax: '放松',
  other: '其他'
}

const form = reactive({
  name: '',
  description: '',
  totalDays: 21,
  tasks: []
})

const detailData = reactive({
  plan: null,
  tasks: []
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  totalDays: [{ required: true, message: '请设置天数', trigger: 'change' }]
}

async function loadPlans() {
  loading.value = true
  try {
    const res = await getPlanList({ page: page.value, size: size.value })
    plans.value = res.data.records || []
    total.value = res.data.total
  } catch (error) {
    console.error('加载计划失败:', error)
  } finally {
    loading.value = false
  }
}

function showDialog(row) {
  isEdit.value = !!row
  editId.value = row?.id || null
  if (row) {
    loadPlanForEdit(row.id)
  } else {
    form.name = ''
    form.description = ''
    form.totalDays = 21
    form.tasks = []
    dialogVisible.value = true
  }
}

async function loadPlanForEdit(id) {
  try {
    const res = await getPlanDetail(id)
    form.name = res.data.plan.name
    form.description = res.data.plan.description
    form.totalDays = res.data.plan.totalDays
    form.tasks = res.data.tasks || []
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载计划详情失败')
  }
}

async function showDetail(row) {
  try {
    const res = await getPlanDetail(row.id)
    detailData.plan = res.data.plan
    detailData.tasks = res.data.tasks || []
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

function addTask() {
  form.tasks.push({
    dayNumber: form.tasks.length + 1,
    taskName: '',
    taskDescription: '',
    taskType: 'habit'
  })
}

function removeTask(index) {
  form.tasks.splice(index, 1)
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    const data = {
      name: form.name,
      description: form.description,
      totalDays: form.totalDays,
      tasks: form.tasks.map((task, index) => ({
        ...task,
        dayNumber: index + 1
      }))
    }
    if (isEdit.value) {
      await updatePlan(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await addPlan(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadPlans()
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id) {
  try {
    await deletePlan(id)
    ElMessage.success('删除成功')
    loadPlans()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadPlans()
})
</script>

<style scoped>
.task-list {
  width: 100%;
}
.task-item {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  align-items: center;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}
.task-item:hover {
  border-color: #409eff;
}
.task-index {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}
.detail-tasks {
  margin-top: 24px;
}
.detail-tasks h4 {
  margin-bottom: 12px;
  color: #303133;
  font-size: 15px;
  font-weight: 600;
}
</style>
