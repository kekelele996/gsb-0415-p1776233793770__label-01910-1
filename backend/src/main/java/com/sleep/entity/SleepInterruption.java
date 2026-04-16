package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sleep_interruption")
public class SleepInterruption {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private LocalDateTime interruptTime;
    private Integer duration; // 分钟
    private String reason;
}
