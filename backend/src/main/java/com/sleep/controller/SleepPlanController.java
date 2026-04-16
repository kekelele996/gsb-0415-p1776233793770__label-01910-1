package com.sleep.controller;

import com.sleep.annotation.Log;
import com.sleep.common.Result;
import com.sleep.dto.CheckinDTO;
import com.sleep.dto.SleepPlanDTO;
import com.sleep.entity.PlanTask;
import com.sleep.service.SleepPlanService;
import com.sleep.vo.PlanProgressVO;
import com.sleep.vo.SleepPlanVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
public class SleepPlanController {

    private final SleepPlanService sleepPlanService;

    @GetMapping("/system")
    public Result<List<SleepPlanVO>> getSystemPlans() {
        return Result.success(sleepPlanService.getSystemPlans());
    }

    @GetMapping("/my")
    public Result<List<SleepPlanVO>> getMyPlans() {
        return Result.success(sleepPlanService.getMyPlans());
    }

    @PostMapping
    @Log(module = "睡眠计划", action = "创建计划")
    public Result<Long> createPlan(@Valid @RequestBody SleepPlanDTO dto) {
        return Result.success(sleepPlanService.createPlan(dto));
    }

    @PostMapping("/{id}/join")
    @Log(module = "睡眠计划", action = "加入计划")
    public Result<Void> joinPlan(@PathVariable Long id) {
        sleepPlanService.joinPlan(id);
        return Result.success();
    }

    @PostMapping("/checkin")
    @Log(module = "睡眠计划", action = "打卡")
    public Result<Void> checkin(@Valid @RequestBody CheckinDTO dto) {
        sleepPlanService.checkin(dto);
        return Result.success();
    }

    @GetMapping("/{id}/progress")
    public Result<PlanProgressVO> getProgress(@PathVariable Long id) {
        return Result.success(sleepPlanService.getProgress(id));
    }

    @GetMapping("/{id}/tasks")
    public Result<List<PlanTask>> getTasks(@PathVariable Long id) {
        return Result.success(sleepPlanService.getTasks(id));
    }
}
