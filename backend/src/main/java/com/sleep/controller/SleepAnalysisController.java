package com.sleep.controller;

import com.sleep.common.Result;
import com.sleep.service.SleepAnalysisService;
import com.sleep.vo.WeeklyComparisonVO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class SleepAnalysisController {

    private final SleepAnalysisService sleepAnalysisService;

    @GetMapping("/report")
    public Result<Map<String, Object>> getAnalysisReport(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(sleepAnalysisService.getAnalysisReport(startDate, endDate));
    }

    @GetMapping("/trend/week")
    public Result<List<Map<String, Object>>> getWeekTrend() {
        return Result.success(sleepAnalysisService.getWeekTrend());
    }

    @GetMapping("/trend/month")
    public Result<List<Map<String, Object>>> getMonthTrend() {
        return Result.success(sleepAnalysisService.getMonthTrend());
    }

    @GetMapping("/factors")
    public Result<Map<String, Object>> getFactorAnalysis() {
        return Result.success(sleepAnalysisService.getFactorAnalysis());
    }

    @GetMapping("/correlation")
    public Result<List<Map<String, Object>>> getCorrelationData() {
        return Result.success(sleepAnalysisService.getCorrelationData());
    }

    @GetMapping("/weekly-comparison")
    public Result<WeeklyComparisonVO> getWeeklyComparison() {
        return Result.success(sleepAnalysisService.getWeeklyComparison());
    }
}
