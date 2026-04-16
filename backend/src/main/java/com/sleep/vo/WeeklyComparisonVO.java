package com.sleep.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WeeklyComparisonVO {
    
    /**
     * 是否有数据
     */
    private Boolean hasData;
    
    /**
     * 总睡眠时长环比
     */
    private ComparisonItemVO totalDuration;
    
    /**
     * 深睡比例环比
     */
    private ComparisonItemVO deepSleepRatio;
    
    /**
     * 质量评分环比
     */
    private ComparisonItemVO qualityScore;
    
    /**
     * 本周开始日期
     */
    private String currentWeekStart;
    
    /**
     * 本周结束日期
     */
    private String currentWeekEnd;
    
    /**
     * 上周开始日期
     */
    private String lastWeekStart;
    
    /**
     * 上周结束日期
     */
    private String lastWeekEnd;
    
    @Data
    public static class ComparisonItemVO {
        /**
         * 本周数值
         */
        private BigDecimal currentValue;
        
        /**
         * 上周数值
         */
        private BigDecimal lastValue;
        
        /**
         * 变化量
         */
        private BigDecimal changeValue;
        
        /**
         * 变化率（百分比，保留1位小数）
         */
        private BigDecimal changeRate;
        
        /**
         * 变化方向：1-上升，0-持平，-1-下降
         */
        private Integer changeDirection;
    }
}
