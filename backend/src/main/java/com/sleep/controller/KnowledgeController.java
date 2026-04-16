package com.sleep.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sleep.common.PageResult;
import com.sleep.common.Result;
import com.sleep.entity.KnowledgeArticle;
import com.sleep.entity.KnowledgeCategory;
import com.sleep.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @GetMapping("/categories")
    public Result<List<KnowledgeCategory>> getCategories() {
        return Result.success(knowledgeService.getCategories());
    }

    @GetMapping("/list")
    public Result<PageResult<KnowledgeArticle>> getArticleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        IPage<KnowledgeArticle> result = knowledgeService.getArticleList(page, size, categoryId, keyword);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/{id}")
    public Result<KnowledgeArticle> getArticle(@PathVariable Long id) {
        return Result.success(knowledgeService.getArticle(id));
    }

    @GetMapping("/recommend")
    public Result<List<KnowledgeArticle>> getRecommendArticles() {
        return Result.success(knowledgeService.getRecommendArticles());
    }
}
