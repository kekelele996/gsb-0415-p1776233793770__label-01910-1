package com.sleep.vo;

import com.sleep.entity.PreSleepActivity;
import com.sleep.entity.SleepEnvironment;
import com.sleep.entity.SleepInterruption;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SleepRecordVO {
    private Long id;
    private LocalDate recordDate;
    private LocalDateTime sleepTime;
    private LocalDateTime wakeTime;
    private Integer totalDuration;
    private Integer lightSleep;
    private Integer deepSleep;
    private Integer remSleep;
    private Integer awakeCount;
    private Integer awakeDuration;
    private Integer qualityScore;
    private List<String> feelingTags;
    private String feelingNote;
    private Integer dataSource;
    private SleepEnvironment environment;
    private List<PreSleepActivity> activities;
    private List<SleepInterruption> interruptions;
}
