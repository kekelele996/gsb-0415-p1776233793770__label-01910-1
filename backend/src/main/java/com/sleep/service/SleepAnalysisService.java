package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sleep.common.BusinessException;
import com.sleep.entity.PreSleepActivity;
import com.sleep.entity.SleepRecord;
import com.sleep.mapper.PreSleepActivityMapper;
import com.sleep.mapper.SleepRecordMapper;
import com.sleep.util.SecurityUtil;
import com.sleep.vo.WeeklyComparisonVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SleepAnalysisService {

    private final SleepRecordMapper sleepRecordMapper;
    private final PreSleepActivityMapper preSleepActivityMapper;

    public Map<String, Object> getAnalysisReport(LocalDate startDate, LocalDate endDate) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        List<SleepRecord> records = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .between(SleepRecord::getRecordDate, startDate, endDate)
                        .orderByAsc(SleepRecord::getRecordDate)
        );
        
        Map<String, Object> report = new HashMap<>();
        
        if (records.isEmpty()) {
            report.put("hasData", false);
            return report;
        }
        
        report.put("hasData", true);
        report.put("totalDays", records.size());
        
        // 计算平均值
        double avgScore = records.stream().mapToInt(SleepRecord::getQualityScore).average().orElse(0);
        double avgDuration = records.stream().mapToInt(SleepRecord::getTotalDuration).average().orElse(0);
        double avgDeepSleep = records.stream().mapToInt(r -> r.getDeepSleep() != null ? r.getDeepSleep() : 0).average().orElse(0);
        double avgLightSleep = records.stream().mapToInt(r -> r.getLightSleep() != null ? r.getLightSleep() : 0).average().orElse(0);
        double avgRemSleep = records.stream().mapToInt(r -> r.getRemSleep() != null ? r.getRemSleep() : 0).average().orElse(0);
        
        Map<String, Object> averages = new HashMap<>();
        averages.put("score", Math.round(avgScore));
        averages.put("duration", Math.round(avgDuration));
        averages.put("deepSleep", Math.round(avgDeepSleep));
        averages.put("lightSleep", Math.round(avgLightSleep));
        averages.put("remSleep", Math.round(avgRemSleep));
        report.put("averages", averages);
        
        // 睡眠质量分布
        Map<String, Long> scoreDistribution = new HashMap<>();
        scoreDistribution.put("excellent", records.stream().filter(r -> r.getQualityScore() >= 85).count());
        scoreDistribution.put("good", records.stream().filter(r -> r.getQualityScore() >= 70 && r.getQualityScore() < 85).count());
        scoreDistribution.put("fair", records.stream().filter(r -> r.getQualityScore() >= 50 && r.getQualityScore() < 70).count());
        scoreDistribution.put("poor", records.stream().filter(r -> r.getQualityScore() < 50).count());
        report.put("scoreDistribution", scoreDistribution);
        
        // 睡眠阶段占比
        double totalSleepTime = records.stream().mapToInt(SleepRecord::getTotalDuration).sum();
        if (totalSleepTime > 0) {
            Map<String, Double> stageRatio = new HashMap<>();
            stageRatio.put("deep", avgDeepSleep / avgDuration * 100);
            stageRatio.put("light", avgLightSleep / avgDuration * 100);
            stageRatio.put("rem", avgRemSleep / avgDuration * 100);
            report.put("stageRatio", stageRatio);
        }
        
        // 建议
        List<String> suggestions = generateSuggestions(avgScore, avgDuration, avgDeepSleep / avgDuration);
        report.put("suggestions", suggestions);
        
        return report;
    }

    public List<Map<String, Object>> getWeekTrend() {
        Long userId = SecurityUtil.getCurrentUserId();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);
        
        List<Map<String, Object>> trend = sleepRecordMapper.getTrendData(userId, startDate, endDate);
        
        // 填充缺失的日期 - 使用字符串格式作为key避免类型转换问题
        Map<String, Map<String, Object>> dataMap = new HashMap<>();
        for (Map<String, Object> item : trend) {
            Object dateObj = item.get("date");
            String dateStr;
            if (dateObj instanceof LocalDate) {
                dateStr = dateObj.toString();
            } else if (dateObj instanceof java.sql.Date) {
                dateStr = ((java.sql.Date) dateObj).toLocalDate().toString();
            } else {
                dateStr = dateObj.toString();
            }
            dataMap.put(dateStr, item);
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            String dateStr = date.toString();
            Map<String, Object> item = dataMap.get(dateStr);
            if (item == null) {
                item = new HashMap<>();
                item.put("date", dateStr);
                item.put("score", null);
            } else {
                // 统一日期格式为字符串
                item.put("date", dateStr);
            }
            result.add(item);
        }
        
        return result;
    }

    public List<Map<String, Object>> getMonthTrend() {
        Long userId = SecurityUtil.getCurrentUserId();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29);
        
        return sleepRecordMapper.getTrendData(userId, startDate, endDate);
    }

    public Map<String, Object> getFactorAnalysis() {
        Long userId = SecurityUtil.getCurrentUserId();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        
        List<SleepRecord> records = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .between(SleepRecord::getRecordDate, startDate, endDate)
        );
        
        Map<String, Object> analysis = new HashMap<>();
        
        if (records.isEmpty()) {
            analysis.put("hasData", false);
            return analysis;
        }
        
        analysis.put("hasData", true);
        
        // 分析睡前活动对睡眠质量的影响
        List<Long> recordIds = records.stream().map(SleepRecord::getId).collect(Collectors.toList());
        List<PreSleepActivity> activities = preSleepActivityMapper.selectList(
                new LambdaQueryWrapper<PreSleepActivity>().in(PreSleepActivity::getRecordId, recordIds)
        );
        
        // 按活动类型分组分析
        Map<String, List<Integer>> activityScores = new HashMap<>();
        for (PreSleepActivity activity : activities) {
            SleepRecord record = records.stream()
                    .filter(r -> r.getId().equals(activity.getRecordId()))
                    .findFirst()
                    .orElse(null);
            if (record != null) {
                activityScores.computeIfAbsent(activity.getActivityType(), k -> new ArrayList<>())
                        .add(record.getQualityScore());
            }
        }
        
        // 计算各活动类型的平均睡眠质量
        Map<String, Double> activityImpact = new HashMap<>();
        for (Map.Entry<String, List<Integer>> entry : activityScores.entrySet()) {
            double avg = entry.getValue().stream().mapToInt(Integer::intValue).average().orElse(0);
            activityImpact.put(entry.getKey(), avg);
        }
        analysis.put("activityImpact", activityImpact);
        
        // 电子设备使用分析
        List<Integer> deviceScores = activityScores.getOrDefault("电子设备", new ArrayList<>());
        List<Integer> noDeviceScores = records.stream()
                .filter(r -> !activityScores.getOrDefault("电子设备", new ArrayList<>())
                        .contains(r.getQualityScore()))
                .map(SleepRecord::getQualityScore)
                .collect(Collectors.toList());
        
        Map<String, Object> deviceAnalysis = new HashMap<>();
        deviceAnalysis.put("withDevice", deviceScores.isEmpty() ? 0 : 
                deviceScores.stream().mapToInt(Integer::intValue).average().orElse(0));
        deviceAnalysis.put("withoutDevice", noDeviceScores.isEmpty() ? 0 : 
                noDeviceScores.stream().mapToInt(Integer::intValue).average().orElse(0));
        analysis.put("deviceAnalysis", deviceAnalysis);
        
        return analysis;
    }

    public List<Map<String, Object>> getCorrelationData() {
        Long userId = SecurityUtil.getCurrentUserId();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        
        List<SleepRecord> records = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .between(SleepRecord::getRecordDate, startDate, endDate)
        );
        
        List<Map<String, Object>> data = new ArrayList<>();
        for (SleepRecord record : records) {
            Map<String, Object> point = new HashMap<>();
            point.put("duration", record.getTotalDuration());
            point.put("score", record.getQualityScore());
            point.put("date", record.getRecordDate());
            data.add(point);
        }
        
        return data;
    }

    /**
     * 获取周环比对比数据
     * @return 周环比对比结果
     */
    public WeeklyComparisonVO getWeekOverWeekComparison() {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 获取本周和上周的时间范围（周一到周日）
        LocalDate now = LocalDate.now();
        LocalDate currentWeekStart = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate currentWeekEnd = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        LocalDate lastWeekStart = currentWeekStart.minusWeeks(1);
        LocalDate lastWeekEnd = currentWeekEnd.minusWeeks(1);
        
        // 查询本周数据
        List<SleepRecord> currentWeekRecords = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .between(SleepRecord::getRecordDate, currentWeekStart, currentWeekEnd)
        );
        
        // 查询上周数据
        List<SleepRecord> lastWeekRecords = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .between(SleepRecord::getRecordDate, lastWeekStart, lastWeekEnd)
        );
        
        WeeklyComparisonVO result = new WeeklyComparisonVO();
        if (lastWeekRecords.isEmpty()) {
            result.setHasData(false);
            return result;
        }
        
        result.setHasData(true);
        result.setCurrentWeekStart(currentWeekStart.toString());
        result.setCurrentWeekEnd(currentWeekEnd.toString());
        result.setLastWeekStart(lastWeekStart.toString());
        result.setLastWeekEnd(lastWeekEnd.toString());
        
        // 计算总睡眠时长环比
        WeeklyComparisonVO.ComparisonItemVO totalDurationItem = calculateComparison(
                calculateTotalDuration(currentWeekRecords),
                calculateTotalDuration(lastWeekRecords)
        );
        result.setTotalDuration(totalDurationItem);
        
        // 计算深睡比例环比
        WeeklyComparisonVO.ComparisonItemVO deepSleepRatioItem = calculateComparison(
                calculateAverageDeepSleepRatio(currentWeekRecords),
                calculateAverageDeepSleepRatio(lastWeekRecords)
        );
        result.setDeepSleepRatio(deepSleepRatioItem);
        
        // 计算质量评分环比
        WeeklyComparisonVO.ComparisonItemVO qualityScoreItem = calculateComparison(
                calculateAverageQualityScore(currentWeekRecords),
                calculateAverageQualityScore(lastWeekRecords)
        );
        result.setQualityScore(qualityScoreItem);
        
        return result;
    }
    
    /**
     * 计算总睡眠时长（分钟）
     */
    private BigDecimal calculateTotalDuration(List<SleepRecord> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        int total = records.stream().mapToInt(SleepRecord::getTotalDuration).sum();
        return BigDecimal.valueOf(total).setScale(1, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算平均总睡眠时长（分钟）
     */
    private BigDecimal calculateAverageTotalDuration(List<SleepRecord> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        double avg = records.stream().mapToInt(SleepRecord::getTotalDuration).average().orElse(0);
        return BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算平均深睡比例（百分比）
     */
    private BigDecimal calculateAverageDeepSleepRatio(List<SleepRecord> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        double totalDuration = records.stream().mapToInt(SleepRecord::getTotalDuration).sum();
        if (totalDuration == 0) {
            return BigDecimal.ZERO;
        }
        double deepSleepTotal = records.stream().mapToInt(r -> r.getDeepSleep() != null ? r.getDeepSleep() : 0).sum();
        double ratio = deepSleepTotal / totalDuration * 100;
        return BigDecimal.valueOf(ratio).setScale(1, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算平均质量评分
     */
    private BigDecimal calculateAverageQualityScore(List<SleepRecord> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        double avg = records.stream().mapToInt(SleepRecord::getQualityScore).average().orElse(0);
        return BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算环比项
     */
    private WeeklyComparisonVO.ComparisonItemVO calculateComparison(BigDecimal currentValue, BigDecimal lastValue) {
        WeeklyComparisonVO.ComparisonItemVO item = new WeeklyComparisonVO.ComparisonItemVO();
        item.setCurrentValue(currentValue);
        item.setLastValue(lastValue);
        
        // 计算变化量
        BigDecimal changeValue = currentValue.subtract(lastValue);
        item.setChangeValue(changeValue.setScale(1, RoundingMode.HALF_UP));
        
        // 计算变化率
        BigDecimal changeRate;
        if (lastValue.compareTo(BigDecimal.ZERO) == 0) {
            changeRate = BigDecimal.ZERO;
        } else {
            changeRate = changeValue.divide(lastValue, 3, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(1, RoundingMode.HALF_UP);
        }
        item.setChangeRate(changeRate);
        
        // 确定变化方向
        int changeDirection = changeValue.compareTo(BigDecimal.ZERO);
        if (changeDirection > 0) {
            item.setChangeDirection(1);
        } else if (changeDirection < 0) {
            item.setChangeDirection(-1);
        } else {
            item.setChangeDirection(0);
        }
        
        return item;
    }

    private List<String> generateSuggestions(double avgScore, double avgDuration, double deepRatio) {
        List<String> suggestions = new ArrayList<>();
        
        if (avgDuration < 420) {
            suggestions.add("您的平均睡眠时长不足7小时，建议适当延长睡眠时间");
        } else if (avgDuration > 540) {
            suggestions.add("您的平均睡眠时长超过9小时，过长的睡眠可能影响睡眠质量");
        }
        
        if (deepRatio < 0.15) {
            suggestions.add("您的深睡眠比例偏低，建议睡前避免剧烈运动和使用电子设备");
        }
        
        if (avgScore < 60) {
            suggestions.add("您的睡眠质量有待提升，建议保持规律作息，创造良好的睡眠环境");
        } else if (avgScore >= 80) {
            suggestions.add("您的睡眠质量良好，请继续保持健康的睡眠习惯");
        }
        
        if (suggestions.isEmpty()) {
            suggestions.add("您的睡眠状况整体良好，继续保持规律的作息时间");
        }
        
        return suggestions;
    }
}
