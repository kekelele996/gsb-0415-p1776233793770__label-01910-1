package com.sleep.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WeeklyComparisonVO {

    private ComparisonItem totalDuration;

    private ComparisonItem deepSleepRatio;

    private ComparisonItem qualityScore;

    private Boolean hasData;

    @Data
    public static class ComparisonItem {
        private BigDecimal currentWeekValue;
        private BigDecimal lastWeekValue;
        private BigDecimal changeAmount;
        private BigDecimal changeRate;

        public ComparisonItem() {
        }

        public ComparisonItem(BigDecimal currentWeekValue, BigDecimal lastWeekValue) {
            this.currentWeekValue = currentWeekValue;
            this.lastWeekValue = lastWeekValue;
            if (lastWeekValue != null && lastWeekValue.compareTo(BigDecimal.ZERO) != 0) {
                this.changeAmount = currentWeekValue.subtract(lastWeekValue);
                this.changeRate = this.changeAmount.divide(lastWeekValue, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
            } else {
                this.changeAmount = currentWeekValue;
                this.changeRate = currentWeekValue.compareTo(BigDecimal.ZERO) > 0 
                        ? new BigDecimal("100") : BigDecimal.ZERO;
            }
        }
    }
}
