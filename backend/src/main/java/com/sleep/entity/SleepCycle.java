package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sleep_cycle")
public class SleepCycle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private String cycleType; // LIGHT, DEEP, REM, AWAKE
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer duration; // 分钟
}
