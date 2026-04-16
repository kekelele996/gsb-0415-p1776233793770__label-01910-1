<template>
  <div class="page-container knowledge-detail-page">
    <div class="page-header">
      <el-button :icon="ArrowLeft" circle @click="$router.back()" />
      <span>文章详情</span>
    </div>
    
    <article class="article-content card" v-if="article.id">
      <h1>{{ article.title }}</h1>
      
      <div class="article-meta">
        <span><el-icon><View /></el-icon>{{ article.viewCount }}次阅读</span>
        <span><el-icon><Clock /></el-icon>{{ formatDate(article.createdAt) }}</span>
      </div>
      
      <div class="article-tags" v-if="article.tags">
        <el-tag v-for="tag in article.tags.split(',')" :key="tag" size="small">
          {{ tag }}
        </el-tag>
      </div>
      
      <div class="article-cover" v-if="article.coverUrl">
        <img :src="article.coverUrl" :alt="article.title" />
      </div>
      
      <div class="article-body" v-html="renderContent(article.content)"></div>
    </article>
    
    <div class="loading-state" v-else>
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getArticle } from '@/api/knowledge'
import { ArrowLeft } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const articleId = route.params.id

const article = ref({})

function formatDate(date) {
  return dayjs(date).format('YYYY年MM月DD日')
}

function renderContent(content) {
  if (!content) return ''
  // 简单的Markdown渲染
  return content
    .replace(/^### (.*$)/gim, '<h3>$1</h3>')
    .replace(/^## (.*$)/gim, '<h2>$1</h2>')
    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
    .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
    .replace(/\*(.*)\*/gim, '<em>$1</em>')
    .replace(/\n/gim, '<br>')
}

async function loadArticle() {
  try {
    const res = await getArticle(articleId)
    article.value = res.data || {}
  } catch (error) {
    console.error('加载文章失败:', error)
  }
}

onMounted(() => {
  loadArticle()
})
</script>

<style lang="scss" scoped>
.knowledge-detail-page {
  .page-header {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
    
    span {
      font-size: $font-size-lg;
      color: $text-primary;
    }
  }
}

.article-content {
  padding: $spacing-lg;
  
  h1 {
    font-size: $font-size-xxl;
    color: $text-primary;
    margin-bottom: $spacing-md;
    line-height: 1.4;
  }
  
  .article-meta {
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
  
  .article-tags {
    display: flex;
    gap: $spacing-sm;
    margin-bottom: $spacing-lg;
  }
  
  .article-cover {
    margin-bottom: $spacing-lg;
    border-radius: $radius-lg;
    overflow: hidden;
    
    img {
      width: 100%;
      height: auto;
    }
  }
  
  .article-body {
    font-size: $font-size-base;
    color: $text-secondary;
    line-height: 1.8;
    
    :deep(h1), :deep(h2), :deep(h3) {
      color: $text-primary;
      margin: $spacing-lg 0 $spacing-md;
    }
    
    :deep(h2) {
      font-size: $font-size-xl;
    }
    
    :deep(h3) {
      font-size: $font-size-lg;
    }
    
    :deep(strong) {
      color: $text-primary;
    }
    
    :deep(ul), :deep(ol) {
      padding-left: $spacing-lg;
      margin: $spacing-md 0;
    }
    
    :deep(li) {
      margin-bottom: $spacing-sm;
    }
  }
}

.loading-state {
  padding: $spacing-lg;
}
</style>
