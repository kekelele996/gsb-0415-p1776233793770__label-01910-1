# 睡眠管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue3 + Element Plus)"]
        A[用户端 frontend-user:8081]
        B[管理后台 frontend-admin:8082]
    end
    
    subgraph Backend["后端 (Spring Boot 3)"]
        C[API Gateway]
        D[Auth Module]
        E[Sleep Data Module]
        F[Analysis Module]
        G[Audio Module]
        H[Plan Module]
        I[Knowledge Module]
    end
    
    subgraph Database["数据层"]
        J[(MySQL 8.0)]
        K[(Redis Cache)]
    end
    
    A --> C
    B --> C
    C --> D
    C --> E
    C --> F
    C --> G
    C --> H
    C --> I
    D --> J
    E --> J
    F --> J
    G --> J
    H --> J
    I --> J
    E --> K
    F --> K
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ SLEEP_RECORD : has
    USER ||--o{ SLEEP_PLAN : creates
    USER ||--o{ PLAN_CHECKIN : completes
    USER ||--o{ USER_AUDIO_FAVORITE : favorites
    
    SLEEP_RECORD ||--o{ SLEEP_CYCLE : contains
    SLEEP_RECORD ||--o{ SLEEP_INTERRUPTION : has
    SLEEP_RECORD ||--o{ SLEEP_ENVIRONMENT : records
    SLEEP_RECORD ||--o{ PRE_SLEEP_ACTIVITY : logs
    
    SLEEP_PLAN ||--o{ PLAN_TASK : contains
    SLEEP_PLAN ||--o{ PLAN_CHECKIN : tracks
    
    AUDIO_CATEGORY ||--o{ AUDIO_RESOURCE : contains
    
    KNOWLEDGE_CATEGORY ||--o{ KNOWLEDGE_ARTICLE : contains
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar nickname
        varchar avatar
        varchar email
        varchar phone
        tinyint role
        datetime created_at
        datetime updated_at
    }
    
    SLEEP_RECORD {
        bigint id PK
        bigint user_id FK
        date record_date
        datetime sleep_time
        datetime wake_time
        int total_duration
        int light_sleep
        int deep_sleep
        int rem_sleep
        int awake_count
        int awake_duration
        int quality_score
        varchar feeling_tags
        text feeling_note
        tinyint data_source
        datetime created_at
    }
    
    SLEEP_CYCLE {
        bigint id PK
        bigint record_id FK
        varchar cycle_type
        datetime start_time
        datetime end_time
        int duration
    }
    
    SLEEP_INTERRUPTION {
        bigint id PK
        bigint record_id FK
        datetime interrupt_time
        int duration
        varchar reason
    }
    
    SLEEP_ENVIRONMENT {
        bigint id PK
        bigint record_id FK
        decimal temperature
        decimal humidity
        tinyint light_level
        tinyint noise_level
    }
    
    PRE_SLEEP_ACTIVITY {
        bigint id PK
        bigint record_id FK
        varchar activity_type
        int duration
        varchar detail
    }
    
    AUDIO_CATEGORY {
        bigint id PK
        varchar name
        varchar icon
        int sort_order
    }
    
    AUDIO_RESOURCE {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar description
        varchar cover_url
        varchar audio_url
        int duration
        int play_count
        tinyint status
    }
    
    USER_AUDIO_FAVORITE {
        bigint id PK
        bigint user_id FK
        bigint audio_id FK
        datetime created_at
    }
    
    SLEEP_PLAN {
        bigint id PK
        bigint user_id FK
        varchar name
        text description
        int total_days
        date start_date
        date end_date
        tinyint status
        tinyint is_system
        datetime created_at
    }
    
    PLAN_TASK {
        bigint id PK
        bigint plan_id FK
        int day_number
        varchar task_name
        text task_description
        varchar task_type
    }
    
    PLAN_CHECKIN {
        bigint id PK
        bigint plan_id FK
        bigint task_id FK
        bigint user_id FK
        date checkin_date
        tinyint status
        text note
        datetime created_at
    }
    
    KNOWLEDGE_CATEGORY {
        bigint id PK
        varchar name
        varchar icon
        int sort_order
    }
    
    KNOWLEDGE_ARTICLE {
        bigint id PK
        bigint category_id FK
        varchar title
        text summary
        text content
        varchar cover_url
        varchar tags
        int view_count
        tinyint status
        datetime created_at
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        varchar method
        varchar params
        varchar ip
        int duration
        datetime created_at
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |
| PUT | /api/auth/password | 修改密码 |

### 3.2 睡眠数据模块 (SleepRecordController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/sleep/record | 创建睡眠记录 |
| PUT | /api/sleep/record/{id} | 更新睡眠记录 |
| GET | /api/sleep/record/{id} | 获取睡眠记录详情 |
| GET | /api/sleep/record/list | 获取睡眠记录列表 |
| GET | /api/sleep/record/today | 获取今日睡眠记录 |
| POST | /api/sleep/sync | 同步设备数据 |
| DELETE | /api/sleep/record/{id} | 删除睡眠记录 |

### 3.3 睡眠分析模块 (SleepAnalysisController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/analysis/score | 获取睡眠质量评分 |
| GET | /api/analysis/report | 获取睡眠分析报告 |
| GET | /api/analysis/trend/week | 获取周睡眠趋势 |
| GET | /api/analysis/trend/month | 获取月睡眠趋势 |
| GET | /api/analysis/factors | 获取影响因素分析 |
| GET | /api/analysis/correlation | 获取相关性分析数据 |

### 3.4 音频模块 (AudioController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/audio/categories | 获取音频分类列表 |
| GET | /api/audio/list | 获取音频列表 |
| GET | /api/audio/{id} | 获取音频详情 |
| POST | /api/audio/favorite/{id} | 收藏音频 |
| DELETE | /api/audio/favorite/{id} | 取消收藏 |
| GET | /api/audio/favorites | 获取收藏列表 |
| POST | /api/audio/play/{id} | 记录播放 |

### 3.5 睡眠计划模块 (SleepPlanController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/plan/system | 获取系统计划列表 |
| GET | /api/plan/my | 获取我的计划列表 |
| POST | /api/plan | 创建自定义计划 |
| PUT | /api/plan/{id} | 更新计划 |
| DELETE | /api/plan/{id} | 删除计划 |
| POST | /api/plan/{id}/join | 加入计划 |
| POST | /api/plan/checkin | 打卡 |
| GET | /api/plan/{id}/progress | 获取计划进度 |
| GET | /api/plan/{id}/tasks | 获取计划任务列表 |

### 3.6 知识科普模块 (KnowledgeController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/knowledge/categories | 获取知识分类 |
| GET | /api/knowledge/list | 获取文章列表 |
| GET | /api/knowledge/{id} | 获取文章详情 |
| GET | /api/knowledge/recommend | 获取推荐文章 |

### 3.7 管理后台接口 (AdminController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/admin/users | 用户列表 |
| PUT | /api/admin/user/{id}/status | 更新用户状态 |
| GET | /api/admin/audio | 音频管理列表 |
| POST | /api/admin/audio | 添加音频 |
| PUT | /api/admin/audio/{id} | 更新音频 |
| DELETE | /api/admin/audio/{id} | 删除音频 |
| GET | /api/admin/knowledge | 文章管理列表 |
| POST | /api/admin/knowledge | 添加文章 |
| PUT | /api/admin/knowledge/{id} | 更新文章 |
| DELETE | /api/admin/knowledge/{id} | 删除文章 |
| GET | /api/admin/plans | 系统计划管理 |
| POST | /api/admin/plan | 添加系统计划 |
| GET | /api/admin/statistics | 系统统计数据 |
| GET | /api/admin/logs | 操作日志列表 |

## 4. UI/UX 规范

### 4.1 色彩系统
```scss
// 主色调 - 深蓝/靛蓝系
$primary-color: #1a237e;        // 主色
$primary-light: #534bae;        // 主色浅
$primary-dark: #000051;         // 主色深

// 辅助色
$success-color: #4caf50;        // 健康绿
$relaxing-color: #7c4dff;       // 放松紫
$warning-color: #ff9800;        // 警告橙
$danger-color: #f44336;         // 危险红

// 背景色
$bg-primary: #0d1421;           // 主背景（深夜色）
$bg-secondary: #1a2332;         // 次级背景
$bg-card: #243044;              // 卡片背景
$bg-hover: #2d3a4f;             // 悬停背景

// 文字色
$text-primary: #ffffff;         // 主文字
$text-secondary: #b0bec5;       // 次级文字
$text-muted: #78909c;           // 弱化文字

// 边框色
$border-color: #37474f;         // 边框色
$border-light: #455a64;         // 浅边框
```

### 4.2 字体规范
```scss
// 字体家族
$font-family: 'PingFang SC', 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, sans-serif;

// 字号
$font-size-xs: 12px;
$font-size-sm: 14px;
$font-size-base: 16px;
$font-size-lg: 18px;
$font-size-xl: 20px;
$font-size-xxl: 24px;
$font-size-title: 32px;

// 字重
$font-weight-normal: 400;
$font-weight-medium: 500;
$font-weight-bold: 600;

// 行高
$line-height-tight: 1.25;
$line-height-normal: 1.5;
$line-height-loose: 1.75;
```

### 4.3 间距系统
```scss
$spacing-xs: 4px;
$spacing-sm: 8px;
$spacing-md: 16px;
$spacing-lg: 24px;
$spacing-xl: 32px;
$spacing-xxl: 48px;
```

### 4.4 圆角规范
```scss
$radius-sm: 4px;
$radius-md: 8px;
$radius-lg: 12px;
$radius-xl: 16px;
$radius-round: 50%;
```

### 4.5 阴影规范
```scss
$shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.3);
$shadow-md: 0 4px 12px rgba(0, 0, 0, 0.4);
$shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.5);
$shadow-glow: 0 0 20px rgba(83, 75, 174, 0.3);
```

### 4.6 动画规范
```scss
$transition-fast: 0.15s ease;
$transition-normal: 0.3s ease;
$transition-slow: 0.5s ease;

// 缓动函数
$ease-out-expo: cubic-bezier(0.19, 1, 0.22, 1);
$ease-in-out-expo: cubic-bezier(0.87, 0, 0.13, 1);
```

### 4.7 响应式断点
```scss
$breakpoint-sm: 576px;   // 手机
$breakpoint-md: 768px;   // 平板
$breakpoint-lg: 992px;   // 小桌面
$breakpoint-xl: 1200px;  // 大桌面
$breakpoint-xxl: 1400px; // 超大桌面
```

## 5. 页面结构

### 5.1 用户端页面
1. **首页 (Dashboard)**
   - 今日睡眠概览卡片
   - 睡眠质量评分环形图
   - 本周睡眠趋势图
   - 快捷功能入口

2. **睡眠记录页**
   - 设备数据同步入口
   - 手动记录表单
   - 历史记录列表

3. **睡眠分析页**
   - 睡眠质量评分详情
   - 睡眠周期分布图
   - 影响因素分析
   - 趋势图表（周/月）

4. **助眠工具页**
   - 音频分类导航
   - 音频播放器
   - 收藏列表

5. **睡眠计划页**
   - 系统计划列表
   - 我的计划
   - 计划详情与打卡

6. **知识科普页**
   - 分类导航
   - 文章列表
   - 文章详情

7. **个人中心**
   - 用户信息
   - 设置
   - 数据统计

### 5.2 管理后台页面
1. **登录页**
2. **仪表盘** - 系统统计概览
3. **用户管理** - 用户列表与状态管理
4. **音频管理** - 音频资源CRUD
5. **文章管理** - 知识文章CRUD
6. **计划管理** - 系统计划CRUD
7. **操作日志** - 系统操作记录
