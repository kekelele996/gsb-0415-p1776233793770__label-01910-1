package com.sleep.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class WeeklyComparisonVO {
    private WeeklyComparisonItemVO totalDuration;
    private WeeklyComparisonItemVO deepSleepRatio;
    private WeeklyComparisonItemVO qualityScore;
    private LocalDate currentWeekStart;
    private LocalDate currentWeekEnd;
    private LocalDate previousWeekStart;
    private LocalDate previousWeekEnd;
    private Boolean hasCurrentWeekData;
    private Boolean hasPreviousWeekData;
}
