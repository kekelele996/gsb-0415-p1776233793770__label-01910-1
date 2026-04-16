package com.sleep.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sleep.annotation.Log;
import com.sleep.common.PageResult;
import com.sleep.common.Result;
import com.sleep.dto.SleepRecordDTO;
import com.sleep.service.SleepRecordService;
import com.sleep.vo.SleepRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/sleep/record")
@RequiredArgsConstructor
public class SleepRecordController {

    private final SleepRecordService sleepRecordService;

    @PostMapping
    @Log(module = "睡眠记录", action = "创建记录")
    public Result<Long> createRecord(@Valid @RequestBody SleepRecordDTO dto) {
        return Result.success(sleepRecordService.createRecord(dto));
    }

    @GetMapping("/{id}")
    public Result<SleepRecordVO> getRecord(@PathVariable Long id) {
        return Result.success(sleepRecordService.getRecord(id));
    }

    @GetMapping("/today")
    public Result<SleepRecordVO> getTodayRecord() {
        return Result.success(sleepRecordService.getTodayRecord());
    }

    @GetMapping("/list")
    public Result<PageResult<SleepRecordVO>> getRecordList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        IPage<SleepRecordVO> result = sleepRecordService.getRecordList(page, size, startDate, endDate);
        return Result.success(PageResult.of(result));
    }

    @DeleteMapping("/{id}")
    @Log(module = "睡眠记录", action = "删除记录")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        sleepRecordService.deleteRecord(id);
        return Result.success();
    }

    @PostMapping("/sync")
    @Log(module = "睡眠记录", action = "同步设备数据")
    public Result<Long> syncDeviceData(@Valid @RequestBody SleepRecordDTO dto) {
        dto.setDataSource(1); // 设备同步
        return Result.success(sleepRecordService.createRecord(dto));
    }
}
