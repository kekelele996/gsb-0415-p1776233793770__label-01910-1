<template>
  <div class="page-container knowledge-page">
    <h2 class="page-title">睡眠知识</h2>
    
    <!-- 搜索 -->
    <div class="search-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索文章"
        prefix-icon="Search"
        clearable
        @keyup.enter="loadArticles"
        @clear="loadArticles"
      />
    </div>
    
    <!-- 分类导航 -->
    <div class="category-tabs">
      <div 
        class="category-tab" 
        :class="{ active: activeCategory === null }"
        @click="activeCategory = null; loadArticles()"
      >
        全部
      </div>
      <div 
        class="category-tab" 
        v-for="cat in categories" 
        :key="cat.id"
        :class="{ active: activeCategory === cat.id }"
        @click="activeCategory = cat.id; loadArticles()"
      >
        {{ cat.name }}
      </div>
    </div>
    
    <!-- 文章列表 -->
    <div class="article-list" v-loading="loading">
      <div 
        class="article-item card" 
        v-for="article in articles" 
        :key="article.id"
        @click="$router.push(`/knowledge/${article.id}`)"
      >
        <div class="article-cover" v-if="article.coverUrl">
          <img :src="article.coverUrl" :alt="article.title" />
        </div>
        <div class="article-content">
          <h4>{{ article.title }}</h4>
          <p>{{ article.summary }}</p>
          <div class="article-meta">
            <span><el-icon><View /></el-icon>{{ article.viewCount }}次阅读</span>
            <span v-if="article.tags">
              <el-tag size="small" v-for="tag in article.tags.split(',').slice(0, 2)" :key="tag">
                {{ tag }}
              </el-tag>
            </span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-if="!loading && articles.length === 0">
      <el-icon><Document /></el-icon>
      <p>暂无相关文章</p>
    </div>
    
    <div class="load-more" v-if="hasMore">
      <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategories, getArticleList } from '@/api/knowledge'

const categories = ref([])
const articles = ref([])
const activeCategory = ref(null)
const keyword = ref('')
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const hasMore = ref(true)

async function loadCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

async function loadArticles() {
  loading.value = true
  page.value = 1
  try {
    const res = await getArticleList({
      page: 1,
      size: 10,
      categoryId: activeCategory.value,
      keyword: keyword.value
    })
    articles.value = res.data.records || []
    hasMore.value = res.data.current < res.data.pages
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  loadingMore.value = true
  page.value++
  try {
    const res = await getArticleList({
      page: page.value,
      size: 10,
      categoryId: activeCategory.value,
      keyword: keyword.value
    })
    articles.value.push(...(res.data.records || []))
    hasMore.value = res.data.current < res.data.pages
  } catch (error) {
    console.error('加载更多失败:', error)
  } finally {
    loadingMore.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadArticles()
})
</script>

<style lang="scss" scoped>
.knowledge-page {
  .page-title {
    font-size: $font-size-xl;
    color: $text-primary;
    margin-bottom: $spacing-lg;
  }
}

.search-bar {
  margin-bottom: $spacing-md;
}

.category-tabs {
  display: flex;
  gap: $spacing-sm;
  overflow-x: auto;
  padding-bottom: $spacing-sm;
  margin-bottom: $spacing-lg;
  
  &::-webkit-scrollbar {
    display: none;
  }
}

.category-tab {
  padding: $spacing-sm $spacing-md;
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  color: $text-secondary;
  font-size: $font-size-sm;
  white-space: nowrap;
  cursor: pointer;
  transition: all $transition-fast;
  
  &:hover {
    border-color: $primary-light;
  }
  
  &.active {
    background: $primary-light;
    border-color: $primary-light;
    color: white;
  }
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.article-item {
  display: flex;
  gap: $spacing-md;
  cursor: pointer;
}

.article-cover {
  width: 100px;
  height: 80px;
  border-radius: $radius-md;
  overflow: hidden;
  flex-shrink: 0;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.article-content {
  flex: 1;
  min-width: 0;
  
  h4 {
    font-size: $font-size-base;
    color: $text-primary;
    margin-bottom: $spacing-xs;
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  p {
    font-size: $font-size-sm;
    color: $text-muted;
    margin-bottom: $spacing-sm;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .article-meta {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    font-size: $font-size-xs;
    color: $text-muted;
    
    span {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
    }
    
    .el-tag {
      margin-left: $spacing-xs;
    }
  }
}

.load-more {
  text-align: center;
  margin-top: $spacing-lg;
}
</style>
