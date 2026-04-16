<template>
  <div class="knowledge-page">
    <div class="page-header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="showDialog()">添加文章</el-button>
    </div>
    
    <div class="search-bar">
      <el-select v-model="categoryId" placeholder="选择分类" clearable style="width: 200px" @change="loadArticles">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
    </div>
    
    <el-card>
      <el-table :data="articles" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="categoryId" label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="阅读量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadArticles"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑文章' : '添加文章'" width="auto" class="form-dialog" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" style="min-width: 500px;">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="form.coverUrl" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="草稿" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getKnowledgeCategories, getArticleList, addArticle, updateArticle, deleteArticle } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const articles = ref([])
const loading = ref(false)
const categoryId = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()

const form = reactive({
  title: '',
  categoryId: null,
  summary: '',
  content: '',
  coverUrl: '',
  tags: '',
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

function getCategoryName(id) {
  return categories.value.find(c => c.id === id)?.name || '-'
}

async function loadCategories() {
  try {
    const res = await getKnowledgeCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadArticles() {
  loading.value = true
  try {
    const res = await getArticleList({ page: page.value, size: size.value, categoryId: categoryId.value })
    articles.value = res.data.records || []
    total.value = res.data.total
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

function showDialog(row = null) {
  editId.value = row?.id || null
  if (row) {
    Object.assign(form, row)
  } else {
    form.title = ''
    form.categoryId = null
    form.summary = ''
    form.content = ''
    form.coverUrl = ''
    form.tags = ''
    form.status = 1
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (editId.value) {
      await updateArticle(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await addArticle(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadArticles()
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该文章吗？删除后无法恢复。', '删除确认', { 
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      center: true,
      draggable: true
    })
    await deleteArticle(id)
    ElMessage.success('删除成功')
    loadArticles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

onMounted(() => {
  loadCategories()
  loadArticles()
})
</script>
