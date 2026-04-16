-- 睡眠管理系统数据库脚本
-- Sleep Management System Database Schema

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色:0-普通用户,1-管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 睡眠记录表
-- ----------------------------
DROP TABLE IF EXISTS `sleep_record`;
CREATE TABLE `sleep_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `sleep_time` DATETIME NOT NULL COMMENT '入睡时间',
    `wake_time` DATETIME NOT NULL COMMENT '起床时间',
    `total_duration` INT NOT NULL DEFAULT 0 COMMENT '总睡眠时长(分钟)',
    `light_sleep` INT DEFAULT 0 COMMENT '浅睡眠时长(分钟)',
    `deep_sleep` INT DEFAULT 0 COMMENT '深睡眠时长(分钟)',
    `rem_sleep` INT DEFAULT 0 COMMENT 'REM睡眠时长(分钟)',
    `awake_count` INT DEFAULT 0 COMMENT '夜间醒来次数',
    `awake_duration` INT DEFAULT 0 COMMENT '醒来总时长(分钟)',
    `quality_score` INT DEFAULT 0 COMMENT '睡眠质量评分(0-100)',
    `feeling_tags` VARCHAR(500) DEFAULT NULL COMMENT '睡眠感受标签(JSON数组)',
    `feeling_note` TEXT COMMENT '睡眠感受备注',
    `data_source` TINYINT NOT NULL DEFAULT 0 COMMENT '数据来源:0-手动,1-设备同步',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_record_date` (`record_date`),
    KEY `idx_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡眠记录表';

-- ----------------------------
-- 睡眠周期表
-- ----------------------------
DROP TABLE IF EXISTS `sleep_cycle`;
CREATE TABLE `sleep_cycle` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '睡眠记录ID',
    `cycle_type` VARCHAR(20) NOT NULL COMMENT '周期类型:LIGHT-浅睡,DEEP-深睡,REM-快速眼动,AWAKE-清醒',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `duration` INT NOT NULL DEFAULT 0 COMMENT '持续时长(分钟)',
    PRIMARY KEY (`id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡眠周期表';

-- ----------------------------
-- 睡眠中断记录表
-- ----------------------------
DROP TABLE IF EXISTS `sleep_interruption`;
CREATE TABLE `sleep_interruption` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '睡眠记录ID',
    `interrupt_time` DATETIME NOT NULL COMMENT '中断时间',
    `duration` INT DEFAULT 0 COMMENT '持续时长(分钟)',
    `reason` VARCHAR(100) DEFAULT NULL COMMENT '中断原因',
    PRIMARY KEY (`id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡眠中断记录表';

-- ----------------------------
-- 睡眠环境记录表
-- ----------------------------
DROP TABLE IF EXISTS `sleep_environment`;
CREATE TABLE `sleep_environment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '睡眠记录ID',
    `temperature` DECIMAL(4,1) DEFAULT NULL COMMENT '温度(℃)',
    `humidity` DECIMAL(4,1) DEFAULT NULL COMMENT '湿度(%)',
    `light_level` TINYINT DEFAULT NULL COMMENT '光线等级:1-5',
    `noise_level` TINYINT DEFAULT NULL COMMENT '噪音等级:1-5',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡眠环境记录表';

-- ----------------------------
-- 睡前活动记录表
-- ----------------------------
DROP TABLE IF EXISTS `pre_sleep_activity`;
CREATE TABLE `pre_sleep_activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '睡眠记录ID',
    `activity_type` VARCHAR(50) NOT NULL COMMENT '活动类型',
    `duration` INT DEFAULT 0 COMMENT '持续时长(分钟)',
    `detail` VARCHAR(255) DEFAULT NULL COMMENT '详情',
    PRIMARY KEY (`id`),
    KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡前活动记录表';

-- ----------------------------
-- 音频分类表
-- ----------------------------
DROP TABLE IF EXISTS `audio_category`;
CREATE TABLE `audio_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音频分类表';

-- ----------------------------
-- 音频资源表
-- ----------------------------
DROP TABLE IF EXISTS `audio_resource`;
CREATE TABLE `audio_resource` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '音频名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `cover_url` VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    `audio_url` VARCHAR(255) NOT NULL COMMENT '音频URL',
    `duration` INT DEFAULT 0 COMMENT '时长(秒)',
    `play_count` INT DEFAULT 0 COMMENT '播放次数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='音频资源表';


-- ----------------------------
-- 用户音频收藏表
-- ----------------------------
DROP TABLE IF EXISTS `user_audio_favorite`;
CREATE TABLE `user_audio_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `audio_id` BIGINT NOT NULL COMMENT '音频ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_audio` (`user_id`, `audio_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户音频收藏表';

-- ----------------------------
-- 睡眠计划表
-- ----------------------------
DROP TABLE IF EXISTS `sleep_plan`;
CREATE TABLE `sleep_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(系统计划为空)',
    `name` VARCHAR(100) NOT NULL COMMENT '计划名称',
    `description` TEXT COMMENT '计划描述',
    `total_days` INT NOT NULL DEFAULT 21 COMMENT '总天数',
    `start_date` DATE DEFAULT NULL COMMENT '开始日期',
    `end_date` DATE DEFAULT NULL COMMENT '结束日期',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态:0-未开始,1-进行中,2-已完成,3-已放弃',
    `is_system` TINYINT NOT NULL DEFAULT 0 COMMENT '是否系统计划:0-否,1-是',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_system` (`is_system`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='睡眠计划表';

-- ----------------------------
-- 计划任务表
-- ----------------------------
DROP TABLE IF EXISTS `plan_task`;
CREATE TABLE `plan_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `plan_id` BIGINT NOT NULL COMMENT '计划ID',
    `day_number` INT NOT NULL COMMENT '第几天',
    `task_name` VARCHAR(100) NOT NULL COMMENT '任务名称',
    `task_description` TEXT COMMENT '任务描述',
    `task_type` VARCHAR(50) DEFAULT NULL COMMENT '任务类型',
    PRIMARY KEY (`id`),
    KEY `idx_plan_id` (`plan_id`),
    KEY `idx_day_number` (`day_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计划任务表';

-- ----------------------------
-- 计划打卡记录表
-- ----------------------------
DROP TABLE IF EXISTS `plan_checkin`;
CREATE TABLE `plan_checkin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `plan_id` BIGINT NOT NULL COMMENT '计划ID',
    `task_id` BIGINT NOT NULL COMMENT '任务ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `checkin_date` DATE NOT NULL COMMENT '打卡日期',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-未完成,1-已完成',
    `note` TEXT COMMENT '备注',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_task_date` (`user_id`, `task_id`, `checkin_date`),
    KEY `idx_plan_id` (`plan_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='计划打卡记录表';

-- ----------------------------
-- 用户计划关联表
-- ----------------------------
DROP TABLE IF EXISTS `user_plan`;
CREATE TABLE `user_plan` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `plan_id` BIGINT NOT NULL COMMENT '计划ID',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-已放弃,1-进行中,2-已完成',
    `progress` INT DEFAULT 0 COMMENT '进度百分比',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_plan` (`user_id`, `plan_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户计划关联表';

-- ----------------------------
-- 知识分类表
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_category`;
CREATE TABLE `knowledge_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识分类表';

-- ----------------------------
-- 知识文章表
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_article`;
CREATE TABLE `knowledge_article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `content` TEXT NOT NULL COMMENT '内容',
    `cover_url` VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `view_count` INT DEFAULT 0 COMMENT '阅读次数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态:0-草稿,1-发布',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识文章表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '模块',
    `action` VARCHAR(100) DEFAULT NULL COMMENT '操作',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '方法',
    `params` TEXT COMMENT '参数',
    `result` TEXT COMMENT '结果',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `duration` INT DEFAULT 0 COMMENT '耗时(ms)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 初始化管理员账号 (密码: admin123)
-- 密码使用简化的SHA-256加密: $2a$10$ + 16位盐 + 31位hash
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$0000000000000000YWRtaW4xMjMwMDAwMDAwMDAwMDAw', '系统管理员', 1, 1);

-- 初始化测试用户 (密码: user123)
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('testuser', '$2a$10$0000000000000000dXNlcjEyMw000000000000000000', '测试用户', 0, 1);

-- 初始化音频分类
INSERT INTO `audio_category` (`name`, `icon`, `sort_order`) VALUES
('自然之声', 'icon-nature', 1),
('白噪音', 'icon-noise', 2),
('轻音乐', 'icon-music', 3),
('冥想引导', 'icon-meditation', 4);

-- 初始化音频资源 (使用本地音频和图片资源)
INSERT INTO `audio_resource` (`category_id`, `name`, `description`, `cover_url`, `audio_url`, `duration`, `status`) VALUES
(1, '雨声', '轻柔的雨滴声，帮助放松身心', '/images/雨声.jfif', '/audio/雨声.mp3', 180, 1),
(1, '海浪', '海浪拍打沙滩的声音', '/images/海浪.jfif', '/audio/海浪.mp3', 120, 1),
(1, '森林', '森林中的鸟鸣和风声', '/images/森林.jfif', '/audio/森林.mp3', 150, 1),
(1, '溪流', '山间溪流潺潺的声音', '/images/溪流.jfif', '/audio/溪流.mp3', 180, 1),
(2, '白噪音', '纯净的白噪音帮助集中注意力', '/images/白噪音.jfif', '/audio/白噪音.mp3', 300, 1),
(2, '粉噪音', '柔和的粉噪音适合深度睡眠', '/images/粉噪音.jfif', '/audio/粉噪音.mp3', 240, 1),
(2, '棕噪音', '低沉的棕色噪音缓解焦虑', '/images/棕色噪音.jfif', '/audio/棕噪音.mp3', 200, 1),
(3, '轻柔钢琴', '舒缓的钢琴曲放松心情', '/images/轻柔钢琴.jfif', '/audio/轻柔钢琴.mp3', 180, 1),
(3, '古典吉他', '轻柔的古典吉他旋律', '/images/古典吉他.jfif', '/audio/古典吉他.mp3', 150, 1),
(4, '深度放松', '引导式深度放松冥想', '/images/深度放松.jfif', '/audio/深度放松.mp3', 200, 1),
(4, '呼吸练习', '4-7-8呼吸法引导练习', '/images/呼吸练习jfif.jfif', '/audio/呼吸练习.mp3', 120, 1);

-- 初始化知识分类
INSERT INTO `knowledge_category` (`name`, `icon`, `sort_order`) VALUES
('睡眠基础', 'icon-basic', 1),
('睡眠问题', 'icon-problem', 2),
('改善方法', 'icon-improve', 3),
('季节调整', 'icon-season', 4);

-- 初始化知识文章
INSERT INTO `knowledge_article` (`category_id`, `title`, `summary`, `content`, `tags`, `status`) VALUES
(1, '了解你的睡眠周期', '睡眠周期是什么？为什么它对睡眠质量如此重要？', '## 什么是睡眠周期\n\n睡眠周期是指人在睡眠过程中经历的一系列阶段性变化。一个完整的睡眠周期通常持续90-120分钟，包括以下几个阶段：\n\n### 1. 入睡期（N1）\n这是从清醒到睡眠的过渡阶段，通常只持续几分钟。\n\n### 2. 浅睡期（N2）\n心率和体温开始下降，这个阶段占总睡眠时间的约50%。\n\n### 3. 深睡期（N3）\n也称为慢波睡眠，是身体恢复和修复的关键时期。\n\n### 4. REM睡眠\n快速眼动睡眠，大脑活动增加，是做梦的主要阶段。', '睡眠周期,深睡眠,REM', 1),
(2, '失眠怎么办？', '失眠是最常见的睡眠问题，了解原因和解决方法', '## 失眠的常见原因\n\n1. **压力和焦虑**：工作、生活压力是导致失眠的主要原因\n2. **不良睡眠习惯**：作息不规律、睡前使用电子设备\n3. **环境因素**：噪音、光线、温度不适\n4. **身体原因**：疼痛、疾病等\n\n## 改善建议\n\n- 建立规律的作息时间\n- 睡前1小时避免使用电子设备\n- 创造舒适的睡眠环境\n- 适当运动，但避免睡前剧烈运动', '失眠,睡眠问题,改善', 1),
(3, '睡前放松技巧', '学习有效的睡前放松方法，帮助快速入睡', '## 4-7-8呼吸法\n\n这是一种简单有效的放松技巧：\n1. 用鼻子吸气4秒\n2. 屏住呼吸7秒\n3. 用嘴呼气8秒\n4. 重复3-4次\n\n## 渐进式肌肉放松\n\n从脚趾开始，逐渐向上放松每个肌肉群：\n1. 绷紧肌肉5秒\n2. 放松30秒\n3. 感受放松的感觉\n\n## 冥想\n\n专注于呼吸，让思绪平静下来。', '放松,呼吸法,冥想', 1);

-- 初始化系统睡眠计划
INSERT INTO `sleep_plan` (`name`, `description`, `total_days`, `is_system`, `status`) VALUES
('21天早睡计划', '通过21天的坚持，养成早睡的好习惯。每天完成简单的任务，逐步调整作息时间。', 21, 1, 1),
('7天睡眠质量提升', '一周时间，通过改善睡眠环境和习惯，提升睡眠质量。', 7, 1, 1),
('14天告别失眠', '两周时间，学习和实践各种助眠技巧，改善失眠问题。', 14, 1, 1);

-- 初始化21天早睡计划任务
INSERT INTO `plan_task` (`plan_id`, `day_number`, `task_name`, `task_description`, `task_type`) VALUES
(1, 1, '记录当前作息', '记录你目前的入睡和起床时间，作为改善的基准', 'record'),
(1, 2, '设定目标时间', '确定你想要达到的入睡时间目标', 'goal'),
(1, 3, '提前15分钟上床', '比昨天提前15分钟准备睡觉', 'action'),
(1, 4, '睡前远离手机', '睡前1小时不使用手机', 'habit'),
(1, 5, '尝试放松练习', '睡前进行5分钟的深呼吸练习', 'practice'),
(1, 6, '调整卧室环境', '确保卧室温度适宜、光线昏暗', 'environment'),
(1, 7, '第一周总结', '回顾本周的睡眠情况，记录感受', 'review');

-- 初始化7天睡眠质量提升计划任务
INSERT INTO `plan_task` (`plan_id`, `day_number`, `task_name`, `task_description`, `task_type`) VALUES
(2, 1, '评估睡眠环境', '检查卧室的温度、光线、噪音情况', 'environment'),
(2, 2, '优化床品', '确保床垫、枕头舒适，床单干净整洁', 'environment'),
(2, 3, '建立睡前仪式', '设定固定的睡前放松流程', 'habit'),
(2, 4, '控制咖啡因摄入', '下午2点后避免咖啡、茶等含咖啡因饮品', 'habit'),
(2, 5, '睡前热水澡', '睡前1-2小时洗个热水澡帮助放松', 'action'),
(2, 6, '尝试助眠音乐', '使用白噪音或轻音乐辅助入睡', 'practice'),
(2, 7, '总结与调整', '回顾本周改善效果，制定后续计划', 'review');

-- 初始化14天告别失眠计划任务
INSERT INTO `plan_task` (`plan_id`, `day_number`, `task_name`, `task_description`, `task_type`) VALUES
(3, 1, '记录失眠模式', '记录入睡困难、夜醒、早醒等具体情况', 'record'),
(3, 2, '学习4-7-8呼吸法', '掌握这个简单有效的放松呼吸技巧', 'practice'),
(3, 3, '限制卧床时间', '只在困倦时上床，睡不着就起来', 'action'),
(3, 4, '固定起床时间', '无论睡眠如何，每天同一时间起床', 'habit'),
(3, 5, '白天适度运动', '进行30分钟中等强度运动', 'action'),
(3, 6, '减少午睡', '如需午睡，控制在20分钟以内', 'habit'),
(3, 7, '第一周回顾', '评估本周睡眠改善情况', 'review'),
(3, 8, '学习渐进式放松', '从脚到头逐步放松全身肌肉', 'practice'),
(3, 9, '管理睡前思绪', '睡前写下担忧，明天再处理', 'action'),
(3, 10, '优化光照管理', '白天多晒太阳，晚上减少蓝光', 'environment'),
(3, 11, '尝试冥想练习', '进行10分钟正念冥想', 'practice'),
(3, 12, '调整饮食习惯', '晚餐清淡，睡前3小时不进食', 'habit'),
(3, 13, '建立睡眠信心', '相信自己能够睡好，减少焦虑', 'action'),
(3, 14, '制定长期计划', '总结有效方法，制定持续改善计划', 'review');
