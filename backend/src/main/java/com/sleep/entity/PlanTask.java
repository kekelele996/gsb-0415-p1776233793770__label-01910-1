package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("plan_task")
public class PlanTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Integer dayNumber;
    private String taskName;
    private String taskDescription;
    private String taskType;
}
