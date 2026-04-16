package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sleep.common.BusinessException;
import com.sleep.entity.*;
import com.sleep.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final AudioResourceMapper audioResourceMapper;
    private final AudioCategoryMapper audioCategoryMapper;
    private final KnowledgeArticleMapper knowledgeArticleMapper;
    private final KnowledgeCategoryMapper knowledgeCategoryMapper;
    private final SleepPlanMapper sleepPlanMapper;
    private final PlanTaskMapper planTaskMapper;
    private final SleepRecordMapper sleepRecordMapper;
    private final OperationLogMapper operationLogMapper;

    // 用户管理
    public IPage<User> getUserList(int page, int size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt);
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword));
        }
        
        return userMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态: userId={}, status={}", userId, status);
    }

    // 音频管理
    public IPage<AudioResource> getAudioList(int page, int size, Long categoryId) {
        LambdaQueryWrapper<AudioResource> wrapper = new LambdaQueryWrapper<AudioResource>()
                .orderByDesc(AudioResource::getCreatedAt);
        
        if (categoryId != null) {
            wrapper.eq(AudioResource::getCategoryId, categoryId);
        }
        
        return audioResourceMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Transactional
    public Long addAudio(AudioResource audio) {
        audio.setPlayCount(0);
        audio.setStatus(1);
        audioResourceMapper.insert(audio);
        log.info("添加音频: id={}, name={}", audio.getId(), audio.getName());
        return audio.getId();
    }

    public void updateAudio(AudioResource audio) {
        AudioResource existing = audioResourceMapper.selectById(audio.getId());
        if (existing == null) {
            throw new BusinessException("音频不存在");
        }
        audioResourceMapper.updateById(audio);
        log.info("更新音频: id={}", audio.getId());
    }

    public void deleteAudio(Long id) {
        audioResourceMapper.deleteById(id);
        log.info("删除音频: id={}", id);
    }

    // 文章管理
    public IPage<KnowledgeArticle> getArticleList(int page, int size, Long categoryId) {
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<KnowledgeArticle>()
                .orderByDesc(KnowledgeArticle::getCreatedAt);
        
        if (categoryId != null) {
            wrapper.eq(KnowledgeArticle::getCategoryId, categoryId);
        }
        
        return knowledgeArticleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Transactional
    public Long addArticle(KnowledgeArticle article) {
        article.setViewCount(0);
        article.setStatus(1);
        knowledgeArticleMapper.insert(article);
        log.info("添加文章: id={}, title={}", article.getId(), article.getTitle());
        return article.getId();
    }

    public void updateArticle(KnowledgeArticle article) {
        KnowledgeArticle existing = knowledgeArticleMapper.selectById(article.getId());
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }
        knowledgeArticleMapper.updateById(article);
        log.info("更新文章: id={}", article.getId());
    }

    public void deleteArticle(Long id) {
        knowledgeArticleMapper.deleteById(id);
        log.info("删除文章: id={}", id);
    }

    // 计划管理
    public IPage<SleepPlan> getPlanList(int page, int size) {
        return sleepPlanMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<SleepPlan>()
                        .eq(SleepPlan::getIsSystem, 1)
                        .orderByDesc(SleepPlan::getCreatedAt)
        );
    }

    public Map<String, Object> getPlanDetail(Long id) {
        SleepPlan plan = sleepPlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("计划不存在");
        }
        List<PlanTask> tasks = planTaskMapper.selectList(
                new LambdaQueryWrapper<PlanTask>()
                        .eq(PlanTask::getPlanId, id)
                        .orderByAsc(PlanTask::getDayNumber)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("plan", plan);
        result.put("tasks", tasks);
        return result;
    }

    @Transactional
    public Long addPlanWithTasks(Map<String, Object> data) {
        SleepPlan plan = new SleepPlan();
        plan.setName((String) data.get("name"));
        plan.setDescription((String) data.get("description"));
        plan.setTotalDays((Integer) data.get("totalDays"));
        plan.setIsSystem(1);
        plan.setStatus(1);
        sleepPlanMapper.insert(plan);
        
        saveTasks(plan.getId(), data);
        log.info("添加系统计划: id={}, name={}", plan.getId(), plan.getName());
        return plan.getId();
    }

    @Transactional
    public void updatePlanWithTasks(Long id, Map<String, Object> data) {
        SleepPlan plan = sleepPlanMapper.selectById(id);
        if (plan == null) {
            throw new BusinessException("计划不存在");
        }
        plan.setName((String) data.get("name"));
        plan.setDescription((String) data.get("description"));
        plan.setTotalDays((Integer) data.get("totalDays"));
        sleepPlanMapper.updateById(plan);
        
        // 删除旧任务，重新添加
        planTaskMapper.delete(new LambdaQueryWrapper<PlanTask>().eq(PlanTask::getPlanId, id));
        saveTasks(id, data);
        log.info("更新系统计划: id={}", id);
    }

    private void saveTasks(Long planId, Map<String, Object> data) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> tasks = (List<Map<String, Object>>) data.get("tasks");
        if (tasks != null) {
            for (Map<String, Object> t : tasks) {
                PlanTask task = new PlanTask();
                task.setPlanId(planId);
                task.setDayNumber((Integer) t.get("dayNumber"));
                task.setTaskName((String) t.get("taskName"));
                task.setTaskDescription((String) t.get("taskDescription"));
                task.setTaskType((String) t.get("taskType"));
                planTaskMapper.insert(task);
            }
        }
    }

    @Transactional
    public void deletePlan(Long id) {
        planTaskMapper.delete(new LambdaQueryWrapper<PlanTask>().eq(PlanTask::getPlanId, id));
        sleepPlanMapper.deleteById(id);
        log.info("删除系统计划: id={}", id);
    }

    // 统计数据
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户统计
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("activeUsers", userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        ));
        
        // 睡眠记录统计
        stats.put("totalRecords", sleepRecordMapper.selectCount(null));
        stats.put("todayRecords", sleepRecordMapper.selectCount(
                new LambdaQueryWrapper<SleepRecord>().eq(SleepRecord::getRecordDate, LocalDate.now())
        ));
        
        // 音频统计
        stats.put("totalAudios", audioResourceMapper.selectCount(
                new LambdaQueryWrapper<AudioResource>().eq(AudioResource::getStatus, 1)
        ));
        
        // 文章统计
        stats.put("totalArticles", knowledgeArticleMapper.selectCount(
                new LambdaQueryWrapper<KnowledgeArticle>().eq(KnowledgeArticle::getStatus, 1)
        ));
        
        // 计划统计
        stats.put("totalPlans", sleepPlanMapper.selectCount(
                new LambdaQueryWrapper<SleepPlan>().eq(SleepPlan::getIsSystem, 1)
        ));
        
        return stats;
    }

    // 操作日志
    public IPage<OperationLog> getLogList(int page, int size, String module) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .orderByDesc(OperationLog::getCreatedAt);
        
        if (module != null && !module.isEmpty()) {
            wrapper.eq(OperationLog::getModule, module);
        }
        
        return operationLogMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
