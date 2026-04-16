package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("sleep_environment")
public class SleepEnvironment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer lightLevel; // 1-5
    private Integer noiseLevel; // 1-5
}
