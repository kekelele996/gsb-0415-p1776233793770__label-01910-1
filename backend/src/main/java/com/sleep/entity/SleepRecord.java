package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sleep_record")
public class SleepRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate recordDate;
    private LocalDateTime sleepTime;
    private LocalDateTime wakeTime;
    private Integer totalDuration; // 分钟
    private Integer lightSleep; // 分钟
    private Integer deepSleep; // 分钟
    private Integer remSleep; // 分钟
    private Integer awakeCount;
    private Integer awakeDuration; // 分钟
    private Integer qualityScore; // 0-100
    private String feelingTags; // JSON数组
    private String feelingNote;
    private Integer dataSource; // 0-手动, 1-设备同步
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
