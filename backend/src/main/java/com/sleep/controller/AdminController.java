package com.sleep.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sleep.annotation.Log;
import com.sleep.common.PageResult;
import com.sleep.common.Result;
import com.sleep.entity.*;
import com.sleep.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // 用户管理
    @GetMapping("/users")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        IPage<User> result = adminService.getUserList(page, size, keyword);
        return Result.success(PageResult.of(result));
    }

    @PutMapping("/user/{id}/status")
    @Log(module = "用户管理", action = "更新用户状态")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return Result.success();
    }

    // 音频管理
    @GetMapping("/audio")
    public Result<PageResult<AudioResource>> getAudioList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId) {
        IPage<AudioResource> result = adminService.getAudioList(page, size, categoryId);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/audio")
    @Log(module = "音频管理", action = "添加音频")
    public Result<Long> addAudio(@Valid @RequestBody AudioResource audio) {
        return Result.success(adminService.addAudio(audio));
    }

    @PutMapping("/audio/{id}")
    @Log(module = "音频管理", action = "更新音频")
    public Result<Void> updateAudio(@PathVariable Long id, @RequestBody AudioResource audio) {
        audio.setId(id);
        adminService.updateAudio(audio);
        return Result.success();
    }

    @DeleteMapping("/audio/{id}")
    @Log(module = "音频管理", action = "删除音频")
    public Result<Void> deleteAudio(@PathVariable Long id) {
        adminService.deleteAudio(id);
        return Result.success();
    }

    // 文章管理
    @GetMapping("/knowledge")
    public Result<PageResult<KnowledgeArticle>> getArticleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId) {
        IPage<KnowledgeArticle> result = adminService.getArticleList(page, size, categoryId);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/knowledge")
    @Log(module = "文章管理", action = "添加文章")
    public Result<Long> addArticle(@Valid @RequestBody KnowledgeArticle article) {
        return Result.success(adminService.addArticle(article));
    }

    @PutMapping("/knowledge/{id}")
    @Log(module = "文章管理", action = "更新文章")
    public Result<Void> updateArticle(@PathVariable Long id, @RequestBody KnowledgeArticle article) {
        article.setId(id);
        adminService.updateArticle(article);
        return Result.success();
    }

    @DeleteMapping("/knowledge/{id}")
    @Log(module = "文章管理", action = "删除文章")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        adminService.deleteArticle(id);
        return Result.success();
    }

    // 计划管理
    @GetMapping("/plans")
    public Result<PageResult<SleepPlan>> getPlanList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<SleepPlan> result = adminService.getPlanList(page, size);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/plan/{id}")
    public Result<Map<String, Object>> getPlanDetail(@PathVariable Long id) {
        return Result.success(adminService.getPlanDetail(id));
    }

    @PostMapping("/plan")
    @Log(module = "计划管理", action = "添加系统计划")
    public Result<Long> addPlan(@Valid @RequestBody Map<String, Object> data) {
        return Result.success(adminService.addPlanWithTasks(data));
    }

    @PutMapping("/plan/{id}")
    @Log(module = "计划管理", action = "更新系统计划")
    public Result<Void> updatePlan(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        adminService.updatePlanWithTasks(id, data);
        return Result.success();
    }

    @DeleteMapping("/plan/{id}")
    @Log(module = "计划管理", action = "删除系统计划")
    public Result<Void> deletePlan(@PathVariable Long id) {
        adminService.deletePlan(id);
        return Result.success();
    }

    // 统计数据
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(adminService.getStatistics());
    }

    // 操作日志
    @GetMapping("/logs")
    public Result<PageResult<OperationLog>> getLogList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String module) {
        IPage<OperationLog> result = adminService.getLogList(page, size, module);
        return Result.success(PageResult.of(result));
    }
}
