package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sleep.common.BusinessException;
import com.sleep.dto.CheckinDTO;
import com.sleep.dto.SleepPlanDTO;
import com.sleep.entity.*;
import com.sleep.mapper.*;
import com.sleep.util.SecurityUtil;
import com.sleep.vo.PlanProgressVO;
import com.sleep.vo.SleepPlanVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SleepPlanService {

    private final SleepPlanMapper sleepPlanMapper;
    private final PlanTaskMapper planTaskMapper;
    private final PlanCheckinMapper planCheckinMapper;
    private final UserPlanMapper userPlanMapper;

    public List<SleepPlanVO> getSystemPlans() {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 获取系统计划和当前用户创建的计划
        List<SleepPlan> plans = sleepPlanMapper.selectList(
                new LambdaQueryWrapper<SleepPlan>()
                        .and(wrapper -> wrapper
                                .eq(SleepPlan::getIsSystem, 1)
                                .or()
                                .eq(SleepPlan::getUserId, userId)
                        )
                        .eq(SleepPlan::getStatus, 1)
        );
        
        List<UserPlan> userPlans = userPlanMapper.selectList(
                new LambdaQueryWrapper<UserPlan>().eq(UserPlan::getUserId, userId)
        );
        Map<Long, UserPlan> userPlanMap = userPlans.stream()
                .collect(Collectors.toMap(UserPlan::getPlanId, up -> up));
        
        return plans.stream().map(plan -> {
            SleepPlanVO vo = buildPlanVO(plan);
            UserPlan userPlan = userPlanMap.get(plan.getId());
            if (userPlan != null) {
                vo.setJoined(true);
                vo.setUserPlanStatus(userPlan.getStatus());
                vo.setProgress(userPlan.getProgress());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    public List<SleepPlanVO> getMyPlans() {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 获取用户参与的计划
        List<UserPlan> userPlans = userPlanMapper.selectList(
                new LambdaQueryWrapper<UserPlan>()
                        .eq(UserPlan::getUserId, userId)
                        .orderByDesc(UserPlan::getCreatedAt)
        );
        
        if (userPlans.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> planIds = userPlans.stream().map(UserPlan::getPlanId).collect(Collectors.toList());
        List<SleepPlan> plans = sleepPlanMapper.selectList(
                new LambdaQueryWrapper<SleepPlan>().in(SleepPlan::getId, planIds)
        );
        Map<Long, SleepPlan> planMap = plans.stream()
                .collect(Collectors.toMap(SleepPlan::getId, p -> p));
        
        return userPlans.stream().map(userPlan -> {
            SleepPlan plan = planMap.get(userPlan.getPlanId());
            if (plan == null) return null;
            
            SleepPlanVO vo = buildPlanVO(plan);
            vo.setJoined(true);
            vo.setUserPlanStatus(userPlan.getStatus());
            vo.setProgress(userPlan.getProgress());
            vo.setStartDate(userPlan.getStartDate());
            vo.setEndDate(userPlan.getEndDate());
            return vo;
        }).filter(vo -> vo != null).collect(Collectors.toList());
    }

    @Transactional
    public Long createPlan(SleepPlanDTO dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        SleepPlan plan = new SleepPlan();
        plan.setUserId(userId);
        plan.setName(dto.getName());
        plan.setDescription(dto.getDescription());
        plan.setTotalDays(dto.getTotalDays());
        plan.setIsSystem(0);
        plan.setStatus(1);
        
        sleepPlanMapper.insert(plan);
        
        // 保存任务
        if (dto.getTasks() != null) {
            for (SleepPlanDTO.TaskDTO taskDto : dto.getTasks()) {
                PlanTask task = new PlanTask();
                task.setPlanId(plan.getId());
                task.setDayNumber(taskDto.getDayNumber());
                task.setTaskName(taskDto.getTaskName());
                task.setTaskDescription(taskDto.getTaskDescription());
                task.setTaskType(taskDto.getTaskType());
                planTaskMapper.insert(task);
            }
        }
        
        log.info("创建睡眠计划: userId={}, planId={}", userId, plan.getId());
        return plan.getId();
    }

    @Transactional
    public void joinPlan(Long planId) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        SleepPlan plan = sleepPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("计划不存在");
        }
        
        // 检查是否已加入
        Long count = userPlanMapper.selectCount(
                new LambdaQueryWrapper<UserPlan>()
                        .eq(UserPlan::getUserId, userId)
                        .eq(UserPlan::getPlanId, planId)
        );
        if (count > 0) {
            throw new BusinessException("已加入该计划");
        }
        
        UserPlan userPlan = new UserPlan();
        userPlan.setUserId(userId);
        userPlan.setPlanId(planId);
        userPlan.setStartDate(LocalDate.now());
        userPlan.setEndDate(LocalDate.now().plusDays(plan.getTotalDays() - 1));
        userPlan.setStatus(1);
        userPlan.setProgress(0);
        
        userPlanMapper.insert(userPlan);
        log.info("用户加入计划: userId={}, planId={}", userId, planId);
    }

    @Transactional
    public void checkin(CheckinDTO dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        LocalDate checkinDate = dto.getCheckinDate() != null ? dto.getCheckinDate() : LocalDate.now();
        
        // 检查是否已打卡
        Long count = planCheckinMapper.selectCount(
                new LambdaQueryWrapper<PlanCheckin>()
                        .eq(PlanCheckin::getUserId, userId)
                        .eq(PlanCheckin::getTaskId, dto.getTaskId())
                        .eq(PlanCheckin::getCheckinDate, checkinDate)
        );
        if (count > 0) {
            throw new BusinessException("今日已打卡");
        }
        
        PlanCheckin checkin = new PlanCheckin();
        checkin.setPlanId(dto.getPlanId());
        checkin.setTaskId(dto.getTaskId());
        checkin.setUserId(userId);
        checkin.setCheckinDate(checkinDate);
        checkin.setStatus(1);
        checkin.setNote(dto.getNote());
        
        planCheckinMapper.insert(checkin);
        
        // 更新进度
        updateProgress(userId, dto.getPlanId());
        
        log.info("用户打卡: userId={}, planId={}, taskId={}", userId, dto.getPlanId(), dto.getTaskId());
    }

    public PlanProgressVO getProgress(Long planId) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        UserPlan userPlan = userPlanMapper.selectOne(
                new LambdaQueryWrapper<UserPlan>()
                        .eq(UserPlan::getUserId, userId)
                        .eq(UserPlan::getPlanId, planId)
        );
        
        if (userPlan == null) {
            throw new BusinessException("未加入该计划");
        }
        
        SleepPlan plan = sleepPlanMapper.selectById(planId);
        List<PlanTask> tasks = planTaskMapper.selectList(
                new LambdaQueryWrapper<PlanTask>()
                        .eq(PlanTask::getPlanId, planId)
                        .orderByAsc(PlanTask::getDayNumber)
        );
        
        List<PlanCheckin> checkins = planCheckinMapper.selectList(
                new LambdaQueryWrapper<PlanCheckin>()
                        .eq(PlanCheckin::getUserId, userId)
                        .eq(PlanCheckin::getPlanId, planId)
        );
        Map<Long, PlanCheckin> checkinMap = checkins.stream()
                .collect(Collectors.toMap(PlanCheckin::getTaskId, c -> c, (a, b) -> b));
        
        PlanProgressVO vo = new PlanProgressVO();
        vo.setPlanId(planId);
        vo.setPlanName(plan.getName());
        vo.setTotalDays(plan.getTotalDays());
        vo.setStartDate(userPlan.getStartDate());
        vo.setEndDate(userPlan.getEndDate());
        vo.setProgress(userPlan.getProgress());
        vo.setStatus(userPlan.getStatus());
        
        // 计算当前天数
        long currentDay = java.time.temporal.ChronoUnit.DAYS.between(userPlan.getStartDate(), LocalDate.now()) + 1;
        vo.setCurrentDay((int) Math.min(currentDay, plan.getTotalDays()));
        
        // 构建任务列表
        List<PlanProgressVO.TaskProgressVO> taskList = tasks.stream().map(task -> {
            PlanProgressVO.TaskProgressVO taskVo = new PlanProgressVO.TaskProgressVO();
            taskVo.setTaskId(task.getId());
            taskVo.setDayNumber(task.getDayNumber());
            taskVo.setTaskName(task.getTaskName());
            taskVo.setTaskDescription(task.getTaskDescription());
            taskVo.setTaskType(task.getTaskType());
            
            PlanCheckin checkin = checkinMap.get(task.getId());
            taskVo.setCompleted(checkin != null);
            if (checkin != null) {
                taskVo.setCheckinDate(checkin.getCheckinDate());
            }
            return taskVo;
        }).collect(Collectors.toList());
        vo.setTasks(taskList);
        
        return vo;
    }

    public List<PlanTask> getTasks(Long planId) {
        return planTaskMapper.selectList(
                new LambdaQueryWrapper<PlanTask>()
                        .eq(PlanTask::getPlanId, planId)
                        .orderByAsc(PlanTask::getDayNumber)
        );
    }

    private void updateProgress(Long userId, Long planId) {
        SleepPlan plan = sleepPlanMapper.selectById(planId);
        if (plan == null) return;
        
        // 计算完成的任务数
        Long completedCount = planCheckinMapper.selectCount(
                new LambdaQueryWrapper<PlanCheckin>()
                        .eq(PlanCheckin::getUserId, userId)
                        .eq(PlanCheckin::getPlanId, planId)
        );
        
        // 获取总任务数
        Long totalTasks = planTaskMapper.selectCount(
                new LambdaQueryWrapper<PlanTask>().eq(PlanTask::getPlanId, planId)
        );
        
        if (totalTasks > 0) {
            int progress = (int) (completedCount * 100 / totalTasks);
            
            UserPlan userPlan = userPlanMapper.selectOne(
                    new LambdaQueryWrapper<UserPlan>()
                            .eq(UserPlan::getUserId, userId)
                            .eq(UserPlan::getPlanId, planId)
            );
            
            if (userPlan != null) {
                userPlan.setProgress(progress);
                if (progress >= 100) {
                    userPlan.setStatus(2); // 已完成
                }
                userPlanMapper.updateById(userPlan);
            }
        }
    }

    private SleepPlanVO buildPlanVO(SleepPlan plan) {
        SleepPlanVO vo = new SleepPlanVO();
        vo.setId(plan.getId());
        vo.setName(plan.getName());
        vo.setDescription(plan.getDescription());
        vo.setTotalDays(plan.getTotalDays());
        vo.setIsSystem(plan.getIsSystem());
        vo.setJoined(false);
        return vo;
    }
}
