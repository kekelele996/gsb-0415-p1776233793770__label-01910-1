package com.sleep.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class SleepPlanVO {
    private Long id;
    private String name;
    private String description;
    private Integer totalDays;
    private Integer isSystem;
    private Boolean joined;
    private Integer userPlanStatus;
    private Integer progress;
    private LocalDate startDate;
    private LocalDate endDate;
}
