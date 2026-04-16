package com.sleep.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SleepPlanDTO {
    private Long id;
    
    @NotBlank(message = "计划名称不能为空")
    private String name;
    
    private String description;
    
    @NotNull(message = "计划天数不能为空")
    private Integer totalDays;
    
    private List<TaskDTO> tasks;
    
    @Data
    public static class TaskDTO {
        private Integer dayNumber;
        private String taskName;
        private String taskDescription;
        private String taskType;
    }
}
