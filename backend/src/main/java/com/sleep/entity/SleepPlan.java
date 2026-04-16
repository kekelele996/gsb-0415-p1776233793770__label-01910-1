package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sleep_plan")
public class SleepPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String description;
    private Integer totalDays;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status; // 0-未开始, 1-进行中, 2-已完成, 3-已放弃
    private Integer isSystem; // 0-否, 1-是
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
