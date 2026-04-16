package com.sleep.vo;

import lombok.Data;

@Data
public class WeeklyComparisonItemVO {
    private Integer currentValue;
    private Integer previousValue;
    private Integer changeValue;
    private Double changeRate;
    private Boolean isPositive;
}
