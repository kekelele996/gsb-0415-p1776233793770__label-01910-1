package com.sleep.vo;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class PlanProgressVO {
    private Long planId;
    private String planName;
    private Integer totalDays;
    private Integer currentDay;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer progress;
    private Integer status;
    private List<TaskProgressVO> tasks;
    
    @Data
    public static class TaskProgressVO {
        private Long taskId;
        private Integer dayNumber;
        private String taskName;
        private String taskDescription;
        private String taskType;
        private Boolean completed;
        private LocalDate checkinDate;
    }
}
