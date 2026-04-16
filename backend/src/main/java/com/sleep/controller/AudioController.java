package com.sleep.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sleep.annotation.Log;
import com.sleep.common.PageResult;
import com.sleep.common.Result;
import com.sleep.entity.AudioCategory;
import com.sleep.service.AudioService;
import com.sleep.vo.AudioVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audio")
@RequiredArgsConstructor
public class AudioController {

    private final AudioService audioService;

    @GetMapping("/categories")
    public Result<List<AudioCategory>> getCategories() {
        return Result.success(audioService.getCategories());
    }

    @GetMapping("/list")
    public Result<PageResult<AudioVO>> getAudioList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId) {
        IPage<AudioVO> result = audioService.getAudioList(page, size, categoryId);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/{id}")
    public Result<AudioVO> getAudio(@PathVariable Long id) {
        return Result.success(audioService.getAudio(id));
    }

    @PostMapping("/favorite/{id}")
    @Log(module = "音频", action = "收藏音频")
    public Result<Void> addFavorite(@PathVariable Long id) {
        audioService.addFavorite(id);
        return Result.success();
    }

    @DeleteMapping("/favorite/{id}")
    @Log(module = "音频", action = "取消收藏")
    public Result<Void> removeFavorite(@PathVariable Long id) {
        audioService.removeFavorite(id);
        return Result.success();
    }

    @GetMapping("/favorites")
    public Result<List<AudioVO>> getFavorites() {
        return Result.success(audioService.getFavorites());
    }

    @PostMapping("/play/{id}")
    public Result<Void> recordPlay(@PathVariable Long id) {
        audioService.recordPlay(id);
        return Result.success();
    }
}
