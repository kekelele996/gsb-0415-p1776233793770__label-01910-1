package com.sleep.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SleepRecordDTO {
    private Long id;
    
    @NotNull(message = "记录日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;
    
    @NotNull(message = "入睡时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sleepTime;
    
    @NotNull(message = "起床时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime wakeTime;
    
    private Integer lightSleep;
    private Integer deepSleep;
    private Integer remSleep;
    private Integer awakeCount;
    private Integer awakeDuration;
    
    private List<String> feelingTags;
    private String feelingNote;
    
    private Integer dataSource;
    
    // 环境信息
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer lightLevel;
    private Integer noiseLevel;
    
    // 睡前活动
    private List<ActivityDTO> activities;
    
    // 中断记录
    private List<InterruptionDTO> interruptions;
    
    @Data
    public static class ActivityDTO {
        private String activityType;
        private Integer duration;
        private String detail;
    }
    
    @Data
    public static class InterruptionDTO {
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime interruptTime;
        private Integer duration;
        private String reason;
    }
}
