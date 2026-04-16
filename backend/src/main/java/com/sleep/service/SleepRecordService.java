package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sleep.common.BusinessException;
import com.sleep.dto.SleepRecordDTO;
import com.sleep.entity.*;
import com.sleep.mapper.*;
import com.sleep.util.SecurityUtil;
import com.sleep.vo.SleepRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SleepRecordService {

    private final SleepRecordMapper sleepRecordMapper;
    private final SleepCycleMapper sleepCycleMapper;
    private final SleepInterruptionMapper sleepInterruptionMapper;
    private final SleepEnvironmentMapper sleepEnvironmentMapper;
    private final PreSleepActivityMapper preSleepActivityMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public Long createRecord(SleepRecordDTO dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 检查当天是否已有记录
        Long count = sleepRecordMapper.selectCount(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .eq(SleepRecord::getRecordDate, dto.getRecordDate())
        );
        if (count > 0) {
            throw new BusinessException("当天已有睡眠记录");
        }
        
        SleepRecord record = new SleepRecord();
        record.setUserId(userId);
        record.setRecordDate(dto.getRecordDate());
        record.setSleepTime(dto.getSleepTime());
        record.setWakeTime(dto.getWakeTime());
        
        // 计算总睡眠时长
        long totalMinutes = Duration.between(dto.getSleepTime(), dto.getWakeTime()).toMinutes();
        record.setTotalDuration((int) totalMinutes);
        
        record.setLightSleep(dto.getLightSleep() != null ? dto.getLightSleep() : 0);
        record.setDeepSleep(dto.getDeepSleep() != null ? dto.getDeepSleep() : 0);
        record.setRemSleep(dto.getRemSleep() != null ? dto.getRemSleep() : 0);
        record.setAwakeCount(dto.getAwakeCount() != null ? dto.getAwakeCount() : 0);
        record.setAwakeDuration(dto.getAwakeDuration() != null ? dto.getAwakeDuration() : 0);
        record.setDataSource(dto.getDataSource() != null ? dto.getDataSource() : 0);
        
        // 处理感受标签
        if (dto.getFeelingTags() != null && !dto.getFeelingTags().isEmpty()) {
            try {
                record.setFeelingTags(objectMapper.writeValueAsString(dto.getFeelingTags()));
            } catch (JsonProcessingException e) {
                log.warn("序列化感受标签失败", e);
            }
        }
        record.setFeelingNote(dto.getFeelingNote());
        
        // 计算睡眠质量评分
        record.setQualityScore(calculateQualityScore(record));
        
        sleepRecordMapper.insert(record);
        
        // 保存环境信息
        if (dto.getTemperature() != null || dto.getHumidity() != null || 
            dto.getLightLevel() != null || dto.getNoiseLevel() != null) {
            SleepEnvironment env = new SleepEnvironment();
            env.setRecordId(record.getId());
            env.setTemperature(dto.getTemperature());
            env.setHumidity(dto.getHumidity());
            env.setLightLevel(dto.getLightLevel());
            env.setNoiseLevel(dto.getNoiseLevel());
            sleepEnvironmentMapper.insert(env);
        }
        
        // 保存睡前活动
        if (dto.getActivities() != null) {
            for (SleepRecordDTO.ActivityDTO actDto : dto.getActivities()) {
                PreSleepActivity activity = new PreSleepActivity();
                activity.setRecordId(record.getId());
                activity.setActivityType(actDto.getActivityType());
                activity.setDuration(actDto.getDuration());
                activity.setDetail(actDto.getDetail());
                preSleepActivityMapper.insert(activity);
            }
        }
        
        // 保存中断记录
        if (dto.getInterruptions() != null) {
            for (SleepRecordDTO.InterruptionDTO intDto : dto.getInterruptions()) {
                SleepInterruption interruption = new SleepInterruption();
                interruption.setRecordId(record.getId());
                interruption.setInterruptTime(intDto.getInterruptTime());
                interruption.setDuration(intDto.getDuration());
                interruption.setReason(intDto.getReason());
                sleepInterruptionMapper.insert(interruption);
            }
        }
        
        log.info("创建睡眠记录成功: userId={}, recordId={}", userId, record.getId());
        return record.getId();
    }

    public SleepRecordVO getRecord(Long id) {
        SleepRecord record = sleepRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("记录不存在");
        }
        
        // 检查权限
        if (!record.getUserId().equals(SecurityUtil.getCurrentUserId()) && !SecurityUtil.isAdmin()) {
            throw new BusinessException(403, "无权访问");
        }
        
        return buildRecordVO(record);
    }

    public SleepRecordVO getTodayRecord() {
        Long userId = SecurityUtil.getCurrentUserId();
        SleepRecord record = sleepRecordMapper.selectOne(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .eq(SleepRecord::getRecordDate, LocalDate.now())
        );
        
        if (record == null) {
            return null;
        }
        return buildRecordVO(record);
    }

    public IPage<SleepRecordVO> getRecordList(int page, int size, LocalDate startDate, LocalDate endDate) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        LambdaQueryWrapper<SleepRecord> wrapper = new LambdaQueryWrapper<SleepRecord>()
                .eq(SleepRecord::getUserId, userId)
                .orderByDesc(SleepRecord::getSleepTime);
        
        if (startDate != null) {
            wrapper.ge(SleepRecord::getRecordDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(SleepRecord::getRecordDate, endDate);
        }
        
        IPage<SleepRecord> recordPage = sleepRecordMapper.selectPage(new Page<>(page, size), wrapper);
        
        return recordPage.convert(this::buildRecordVO);
    }

    @Transactional
    public void deleteRecord(Long id) {
        SleepRecord record = sleepRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("记录不存在");
        }
        
        if (!record.getUserId().equals(SecurityUtil.getCurrentUserId()) && !SecurityUtil.isAdmin()) {
            throw new BusinessException(403, "无权删除");
        }
        
        // 删除关联数据
        sleepCycleMapper.delete(new LambdaQueryWrapper<SleepCycle>().eq(SleepCycle::getRecordId, id));
        sleepInterruptionMapper.delete(new LambdaQueryWrapper<SleepInterruption>().eq(SleepInterruption::getRecordId, id));
        sleepEnvironmentMapper.delete(new LambdaQueryWrapper<SleepEnvironment>().eq(SleepEnvironment::getRecordId, id));
        preSleepActivityMapper.delete(new LambdaQueryWrapper<PreSleepActivity>().eq(PreSleepActivity::getRecordId, id));
        
        sleepRecordMapper.deleteById(id);
        log.info("删除睡眠记录: id={}", id);
    }

    private SleepRecordVO buildRecordVO(SleepRecord record) {
        SleepRecordVO vo = new SleepRecordVO();
        vo.setId(record.getId());
        vo.setRecordDate(record.getRecordDate());
        vo.setSleepTime(record.getSleepTime());
        vo.setWakeTime(record.getWakeTime());
        vo.setTotalDuration(record.getTotalDuration());
        vo.setLightSleep(record.getLightSleep());
        vo.setDeepSleep(record.getDeepSleep());
        vo.setRemSleep(record.getRemSleep());
        vo.setAwakeCount(record.getAwakeCount());
        vo.setAwakeDuration(record.getAwakeDuration());
        vo.setQualityScore(record.getQualityScore());
        vo.setFeelingNote(record.getFeelingNote());
        vo.setDataSource(record.getDataSource());
        
        // 解析感受标签
        if (record.getFeelingTags() != null) {
            try {
                vo.setFeelingTags(objectMapper.readValue(record.getFeelingTags(), List.class));
            } catch (JsonProcessingException e) {
                log.warn("解析感受标签失败", e);
            }
        }
        
        // 获取环境信息
        SleepEnvironment env = sleepEnvironmentMapper.selectOne(
                new LambdaQueryWrapper<SleepEnvironment>().eq(SleepEnvironment::getRecordId, record.getId())
        );
        if (env != null) {
            vo.setEnvironment(env);
        }
        
        // 获取睡前活动
        List<PreSleepActivity> activities = preSleepActivityMapper.selectList(
                new LambdaQueryWrapper<PreSleepActivity>().eq(PreSleepActivity::getRecordId, record.getId())
        );
        vo.setActivities(activities);
        
        // 获取中断记录
        List<SleepInterruption> interruptions = sleepInterruptionMapper.selectList(
                new LambdaQueryWrapper<SleepInterruption>().eq(SleepInterruption::getRecordId, record.getId())
        );
        vo.setInterruptions(interruptions);
        
        return vo;
    }

    private int calculateQualityScore(SleepRecord record) {
        int score = 0;
        
        // 睡眠时长评分 (满分40分)
        int duration = record.getTotalDuration();
        if (duration >= 420 && duration <= 540) { // 7-9小时
            score += 40;
        } else if (duration >= 360 && duration < 420) { // 6-7小时
            score += 30;
        } else if (duration >= 540 && duration <= 600) { // 9-10小时
            score += 30;
        } else if (duration >= 300 && duration < 360) { // 5-6小时
            score += 20;
        } else {
            score += 10;
        }
        
        // 深睡眠比例评分 (满分30分)
        if (duration > 0 && record.getDeepSleep() != null) {
            double deepRatio = (double) record.getDeepSleep() / duration;
            if (deepRatio >= 0.15 && deepRatio <= 0.25) {
                score += 30;
            } else if (deepRatio >= 0.10 && deepRatio < 0.15) {
                score += 20;
            } else if (deepRatio > 0.25 && deepRatio <= 0.30) {
                score += 25;
            } else {
                score += 10;
            }
        } else {
            score += 15; // 无数据时给中等分
        }
        
        // 睡眠连续性评分 (满分30分)
        int awakeCount = record.getAwakeCount() != null ? record.getAwakeCount() : 0;
        if (awakeCount == 0) {
            score += 30;
        } else if (awakeCount == 1) {
            score += 25;
        } else if (awakeCount == 2) {
            score += 20;
        } else if (awakeCount <= 4) {
            score += 15;
        } else {
            score += 10;
        }
        
        return Math.min(100, Math.max(0, score));
    }
}
