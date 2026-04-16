<template>
  <div class="logs-page">
    <div class="page-header">
      <h2>操作日志</h2>
    </div>
    
    <div class="search-bar">
      <el-select v-model="module" placeholder="选择模块" clearable style="width: 200px" @change="loadLogs">
        <el-option label="认证" value="认证" />
        <el-option label="睡眠记录" value="睡眠记录" />
        <el-option label="音频" value="音频" />
        <el-option label="睡眠计划" value="睡眠计划" />
        <el-option label="用户管理" value="用户管理" />
        <el-option label="音频管理" value="音频管理" />
        <el-option label="文章管理" value="文章管理" />
      </el-select>
    </div>
    
    <el-card>
      <el-table :data="logs" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="action" label="操作" width="150" />
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column prop="duration" label="耗时(ms)" width="100" />
        <el-table-column prop="result" label="结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ row.result === 'SUCCESS' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadLogs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getLogList } from '@/api/admin'

const logs = ref([])
const loading = ref(false)
const module = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

async function loadLogs() {
  loading.value = true
  try {
    const res = await getLogList({ page: page.value, size: size.value, module: module.value })
    logs.value = res.data.records || []
    total.value = res.data.total
  } catch (error) {
    console.error('加载日志失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadLogs()
})
</script>
