package com.sleep.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CheckinDTO {
    @NotNull(message = "计划ID不能为空")
    private Long planId;
    
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    
    private LocalDate checkinDate;
    
    private String note;
}
