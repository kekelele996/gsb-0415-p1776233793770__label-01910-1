package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("plan_checkin")
public class PlanCheckin {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Long taskId;
    private Long userId;
    private LocalDate checkinDate;
    private Integer status; // 0-未完成, 1-已完成
    private String note;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
