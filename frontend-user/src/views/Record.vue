<template>
  <div class="page-container record-page">
    <h2 class="page-title">睡眠记录</h2>
    
    <!-- 记录方式选择 -->
    <div class="record-tabs">
      <el-radio-group v-model="recordType" size="large">
        <el-radio-button label="manual">手动记录</el-radio-button>
        <el-radio-button label="device">设备同步</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 手动记录表单 -->
    <div class="record-form card" v-if="recordType === 'manual'">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="记录日期" prop="recordDate">
          <el-date-picker
            v-model="form.recordDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        
        <div class="time-row">
          <el-form-item label="入睡时间" prop="sleepTime">
            <el-date-picker
              v-model="form.sleepTime"
              type="datetime"
              placeholder="选择入睡时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
          
          <el-form-item label="起床时间" prop="wakeTime">
            <el-date-picker
              v-model="form.wakeTime"
              type="datetime"
              placeholder="选择起床时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </div>
        
        <el-form-item label="睡眠感受">
          <div class="feeling-tags">
            <el-check-tag 
              v-for="tag in feelingOptions" 
              :key="tag"
              :checked="form.feelingTags.includes(tag)"
              @change="toggleTag(tag)"
            >
              {{ tag }}
            </el-check-tag>
          </div>
        </el-form-item>
        
        <el-form-item label="详细描述">
          <el-input
            v-model="form.feelingNote"
            type="textarea"
            :rows="3"
            placeholder="描述您的睡眠感受（50-200字）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        
        <el-divider>睡眠环境（选填）</el-divider>
        
        <div class="env-row">
          <el-form-item label="温度(℃)">
            <el-input v-model.number="form.temperature" type="number" :min="10" :max="40" step="0.1" placeholder="温度">
              <template #suffix>℃</template>
            </el-input>
          </el-form-item>
          <el-form-item label="湿度(%)">
            <el-input v-model.number="form.humidity" type="number" :min="0" :max="100" placeholder="湿度">
              <template #suffix>%</template>
            </el-input>
          </el-form-item>
        </div>
        
        <div class="env-row">
          <el-form-item label="光线等级">
            <el-rate v-model="form.lightLevel" :max="5" />
          </el-form-item>
          <el-form-item label="噪音等级">
            <el-rate v-model="form.noiseLevel" :max="5" />
          </el-form-item>
        </div>
        
        <el-divider>睡前活动（选填）</el-divider>
        
        <div class="activity-list">
          <div class="activity-item" v-for="(activity, index) in form.activities" :key="index">
            <el-select v-model="activity.activityType" placeholder="活动类型">
              <el-option label="电子设备" value="电子设备" />
              <el-option label="运动" value="运动" />
              <el-option label="饮食" value="饮食" />
              <el-option label="阅读" value="阅读" />
              <el-option label="冥想" value="冥想" />
              <el-option label="其他" value="其他" />
            </el-select>
            <el-input v-model.number="activity.duration" type="number" :min="0" placeholder="时长" class="duration-input">
              <template #suffix>分钟</template>
            </el-input>
            <el-button type="danger" :icon="Delete" circle @click="removeActivity(index)" />
          </div>
          <el-button type="primary" plain @click="addActivity">
            <el-icon><Plus /></el-icon>
            添加活动
          </el-button>
        </div>
        
        <el-form-item class="submit-btn">
          <el-button type="primary" size="large" :loading="submitting" @click="submitRecord">
            保存记录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 设备同步 -->
    <div class="device-sync card" v-else>
      <div class="sync-icon">
        <el-icon><Connection /></el-icon>
      </div>
      <h3>设备数据同步</h3>
      <p>连接您的睡眠监测设备，自动同步睡眠数据</p>
      <el-button type="primary" :loading="syncing" @click="syncDevice">
        {{ syncing ? '同步中...' : '开始同步' }}
      </el-button>
      <p class="sync-tip">支持主流智能手环、智能手表等设备</p>
    </div>
    
    <!-- 历史记录 -->
    <section class="history-section">
      <h3 class="section-title">
        <el-icon><List /></el-icon>
        历史记录
      </h3>
      
      <div class="history-list" v-if="records.length">
        <div class="history-item card" v-for="record in records" :key="record.id">
          <div class="record-date">
            <span class="day">{{ formatDay(record.recordDate) }}</span>
            <span class="month">{{ formatMonth(record.recordDate) }}</span>
          </div>
          <div class="record-info">
            <div class="score">
              <span class="value">{{ record.qualityScore }}</span>
              <span class="label">分</span>
            </div>
            <div class="details">
              <span>{{ formatDuration(record.totalDuration) }}</span>
              <span>{{ formatTimeRange(record.sleepTime, record.wakeTime) }}</span>
            </div>
          </div>
          <el-button type="danger" :icon="Delete" circle size="small" @click="showDeleteConfirm(record.id)" />
        </div>
      </div>
      
      <div class="empty-state" v-else>
        <el-icon><Document /></el-icon>
        <p>暂无睡眠记录</p>
      </div>
      
      <div class="load-more" v-if="hasMore">
        <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
      </div>
    </section>
    
    <!-- 删除确认弹框 -->
    <el-dialog v-model="deleteDialogVisible" width="auto" :show-close="false" :close-on-click-modal="false" :append-to-body="true" class="delete-dialog" align-center>
      <span>确定删除？</span>
      <template #footer>
        <el-button size="small" @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" size="small" :loading="deleting" @click="confirmDelete">删除</el-button>
      </template>
    </el-dialog>
    
    <!-- 同步结果弹框 -->
    <el-dialog v-model="syncResultVisible" width="auto" :show-close="false" :close-on-click-modal="false" :append-to-body="true" class="sync-dialog" align-center>
      <span class="sync-result">
        <el-icon :class="syncResult.success ? 'success' : 'error'">
          <CircleCheckFilled v-if="syncResult.success" />
          <CircleCloseFilled v-else />
        </el-icon>
        {{ syncResult.success ? '同步成功' : syncResult.message }}
      </span>
      <template #footer>
        <el-button type="primary" size="small" @click="syncResultVisible = false">知道了</el-button>
      </template>
    </el-dialog>
    
    <!-- 提示弹框 -->
    <el-dialog v-model="tipDialogVisible" width="auto" :show-close="false" :close-on-click-modal="false" :append-to-body="true" class="sync-dialog" align-center>
      <span class="sync-result">
        <el-icon class="error"><CircleCloseFilled /></el-icon>
        {{ tipMessage }}
      </span>
      <template #footer>
        <el-button type="primary" size="small" @click="tipDialogVisible = false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { createRecord, getRecordList, deleteRecord, syncDeviceData } from '@/api/sleep'
import { ElMessage } from 'element-plus'
import { Delete, Plus, WarningFilled, CircleCheckFilled, CircleCloseFilled, Connection, List, Document } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const recordType = ref('manual')
const formRef = ref()
const submitting = ref(false)
const syncing = ref(false)

// 删除确认弹框
const deleteDialogVisible = ref(false)
const deleteRecordId = ref(null)
const deleting = ref(false)

// 同步结果弹框
const syncResultVisible = ref(false)
const syncResult = reactive({ success: false, message: '' })

// 提示弹框
const tipDialogVisible = ref(false)
const tipMessage = ref('')

const form = reactive({
  recordDate: dayjs().format('YYYY-MM-DD'),
  sleepTime: '',
  wakeTime: '',
  feelingTags: [],
  feelingNote: '',
  temperature: null,
  humidity: null,
  lightLevel: 0,
  noiseLevel: 0,
  activities: []
})

const rules = {
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  sleepTime: [{ required: true, message: '请选择入睡时间', trigger: 'change' }],
  wakeTime: [{ required: true, message: '请选择起床时间', trigger: 'change' }]
}

const feelingOptions = ['入睡困难', '多梦', '易醒', '睡眠充足', '精神饱满', '疲惫', '头痛', '其他']
const records = ref([])
const page = ref(1)
const hasMore = ref(true)
const loadingMore = ref(false)

function disabledDate(date) { return date > new Date() }
function toggleTag(tag) {
  const index = form.feelingTags.indexOf(tag)
  if (index > -1) { form.feelingTags.splice(index, 1) } else { form.feelingTags.push(tag) }
}
function addActivity() { form.activities.push({ activityType: '', duration: 30, detail: '' }) }
function removeActivity(index) { form.activities.splice(index, 1) }

async function submitRecord() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createRecord({ ...form, lightLevel: form.lightLevel || null, noiseLevel: form.noiseLevel || null, activities: form.activities.filter(a => a.activityType) })
    ElMessage.success('记录保存成功')
    resetForm()
    loadRecords()
  } catch (error) {
    console.error('保存失败:', error)
    tipMessage.value = error.message || '保存失败，请稍后重试'
    tipDialogVisible.value = true
  }
  finally { submitting.value = false }
}

function resetForm() {
  form.sleepTime = ''; form.wakeTime = ''; form.feelingTags = []; form.feelingNote = ''
  form.temperature = null; form.humidity = null; form.lightLevel = 0; form.noiseLevel = 0; form.activities = []
}

async function syncDevice() {
  syncing.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 2000))
    const mockData = {
      recordDate: dayjs().format('YYYY-MM-DD'),
      sleepTime: dayjs().subtract(1, 'day').hour(23).minute(30).format('YYYY-MM-DD HH:mm:ss'),
      wakeTime: dayjs().hour(7).minute(15).format('YYYY-MM-DD HH:mm:ss'),
      lightSleep: 180, deepSleep: 120, remSleep: 90, awakeCount: 2, awakeDuration: 15, dataSource: 1
    }
    await syncDeviceData(mockData)
    syncResult.success = true
    syncResult.message = '设备数据同步成功！已自动生成今日睡眠记录。'
    syncResultVisible.value = true
    loadRecords()
  } catch (error) {
    console.error('同步失败:', error)
    syncResult.success = false
    syncResult.message = error.message || '网络连接失败'
    syncResultVisible.value = true
  } finally { syncing.value = false }
}

async function loadRecords() {
  try {
    const res = await getRecordList({ page: 1, size: 10 })
    records.value = res.data.records || []
    hasMore.value = res.data.current < res.data.pages
    page.value = 1
  } catch (error) { console.error('加载记录失败:', error) }
}

async function loadMore() {
  loadingMore.value = true
  try {
    page.value++
    const res = await getRecordList({ page: page.value, size: 10 })
    records.value.push(...(res.data.records || []))
    hasMore.value = res.data.current < res.data.pages
  } catch (error) { console.error('加载更多失败:', error) }
  finally { loadingMore.value = false }
}

function showDeleteConfirm(id) { deleteRecordId.value = id; deleteDialogVisible.value = true }

async function confirmDelete() {
  if (!deleteRecordId.value) return
  deleting.value = true
  try {
    await deleteRecord(deleteRecordId.value)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    loadRecords()
  } catch (error) { console.error('删除失败:', error); ElMessage.error('删除失败，请稍后重试') }
  finally { deleting.value = false }
}

function formatDay(date) { return dayjs(date).format('DD') }
function formatMonth(date) { return dayjs(date).format('MM月') }
function formatDuration(minutes) {
  if (!minutes) return '--'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${hours}小时${mins}分钟`
}
function formatTimeRange(sleepTime, wakeTime) { return `${dayjs(sleepTime).format('HH:mm')} - ${dayjs(wakeTime).format('HH:mm')}` }

onMounted(() => { loadRecords() })
</script>

<style lang="scss" scoped>
.record-page {
  .page-title { font-size: $font-size-xl; color: $text-primary; margin-bottom: $spacing-lg; }
}

.record-tabs {
  margin-bottom: $spacing-lg;
  :deep(.el-radio-group) {
    width: 100%; display: flex;
    .el-radio-button {
      flex: 1;
      .el-radio-button__inner { width: 100%; background: $bg-card; border-color: $border-color; color: $text-secondary; }
      &.is-active .el-radio-button__inner { background: linear-gradient(135deg, $primary-light, $relaxing-color); border-color: $primary-light; color: white; }
    }
  }
}

.record-form {
  .time-row, .env-row { display: grid; grid-template-columns: 1fr 1fr; gap: $spacing-md; }
  .feeling-tags {
    display: flex; flex-wrap: wrap; gap: $spacing-sm;
    .el-check-tag { background: $bg-secondary; border: 1px solid $border-color; border-radius: $radius-md; color: $text-secondary;
      &.is-checked { background: $primary-light; border-color: $primary-light; color: white; }
    }
  }
  :deep(.el-divider) { margin: $spacing-lg 0; .el-divider__text { font-size: $font-size-sm; color: $text-muted; } }
  :deep(.el-select) { .el-select__wrapper { border-radius: $radius-md !important; } }
  .activity-list {
    display: flex; flex-direction: column; gap: $spacing-md;
    .activity-item { display: flex; gap: $spacing-sm; align-items: center; padding: $spacing-sm; background: $bg-secondary; border-radius: $radius-md; border: 1px solid $border-color;
      .el-select { flex: 1; } .duration-input { width: 130px; } .el-button { flex-shrink: 0; }
    }
    > .el-button { border-radius: $radius-md; }
  }
  .submit-btn { margin-top: $spacing-lg; .el-button { width: 100%; border-radius: $radius-md; } }
}

.device-sync {
  text-align: center; padding: $spacing-xxl;
  .sync-icon { width: 80px; height: 80px; margin: 0 auto $spacing-lg; background: linear-gradient(135deg, $primary-light, $relaxing-color); border-radius: $radius-round; display: flex; align-items: center; justify-content: center;
    .el-icon { font-size: 40px; color: white; }
  }
  h3 { font-size: $font-size-lg; color: $text-primary; margin-bottom: $spacing-sm; }
  p { color: $text-muted; margin-bottom: $spacing-lg; }
  .sync-tip { font-size: $font-size-xs; margin-top: $spacing-lg; }
}

.history-section { margin-top: $spacing-xl; }
.history-list { display: flex; flex-direction: column; gap: $spacing-md; }
.history-item {
  display: flex; align-items: center; gap: $spacing-md;
  .record-date { display: flex; flex-direction: column; align-items: center; min-width: 50px;
    .day { font-size: $font-size-xxl; font-weight: 700; color: $primary-light; }
    .month { font-size: $font-size-xs; color: $text-muted; }
  }
  .record-info { flex: 1; display: flex; align-items: center; gap: $spacing-lg;
    .score { display: flex; align-items: baseline;
      .value { font-size: $font-size-xxl; font-weight: 700; color: $success-color; }
      .label { font-size: $font-size-xs; color: $text-muted; margin-left: 2px; }
    }
    .details { display: flex; flex-direction: column; gap: 2px; span { font-size: $font-size-sm; color: $text-secondary; } }
  }
}
.load-more { text-align: center; margin-top: $spacing-lg; }

.sync-result {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: $text-primary;
  .el-icon {
    font-size: 18px;
    &.success { color: $success-color; }
    &.error { color: $danger-color; }
  }
}
</style>
