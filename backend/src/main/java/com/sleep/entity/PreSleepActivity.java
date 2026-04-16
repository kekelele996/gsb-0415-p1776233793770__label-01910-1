package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("pre_sleep_activity")
public class PreSleepActivity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private String activityType;
    private Integer duration; // 分钟
    private String detail;
}
