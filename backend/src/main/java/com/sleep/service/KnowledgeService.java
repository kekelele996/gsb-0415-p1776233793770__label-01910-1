package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sleep.common.BusinessException;
import com.sleep.entity.KnowledgeArticle;
import com.sleep.entity.KnowledgeCategory;
import com.sleep.entity.SleepRecord;
import com.sleep.mapper.KnowledgeArticleMapper;
import com.sleep.mapper.KnowledgeCategoryMapper;
import com.sleep.mapper.SleepRecordMapper;
import com.sleep.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final KnowledgeCategoryMapper knowledgeCategoryMapper;
    private final KnowledgeArticleMapper knowledgeArticleMapper;
    private final SleepRecordMapper sleepRecordMapper;

    public List<KnowledgeCategory> getCategories() {
        return knowledgeCategoryMapper.selectList(
                new LambdaQueryWrapper<KnowledgeCategory>().orderByAsc(KnowledgeCategory::getSortOrder)
        );
    }

    public IPage<KnowledgeArticle> getArticleList(int page, int size, Long categoryId, String keyword) {
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getStatus, 1)
                .orderByDesc(KnowledgeArticle::getCreatedAt);
        
        if (categoryId != null) {
            wrapper.eq(KnowledgeArticle::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(KnowledgeArticle::getTitle, keyword)
                    .or().like(KnowledgeArticle::getTags, keyword));
        }
        
        return knowledgeArticleMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public KnowledgeArticle getArticle(Long id) {
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);
        if (article == null || article.getStatus() != 1) {
            throw new BusinessException("文章不存在");
        }
        
        // 增加阅读次数
        article.setViewCount(article.getViewCount() + 1);
        knowledgeArticleMapper.updateById(article);
        
        return article;
    }

    public List<KnowledgeArticle> getRecommendArticles() {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 获取用户最近的睡眠数据
        List<SleepRecord> records = sleepRecordMapper.selectList(
                new LambdaQueryWrapper<SleepRecord>()
                        .eq(SleepRecord::getUserId, userId)
                        .ge(SleepRecord::getRecordDate, LocalDate.now().minusDays(7))
                        .orderByDesc(SleepRecord::getRecordDate)
        );
        
        List<String> recommendTags = new ArrayList<>();
        
        if (!records.isEmpty()) {
            // 根据睡眠质量推荐
            double avgScore = records.stream().mapToInt(SleepRecord::getQualityScore).average().orElse(0);
            if (avgScore < 60) {
                recommendTags.add("失眠");
                recommendTags.add("改善");
            }
            
            // 根据深睡眠比例推荐
            double avgDeepRatio = records.stream()
                    .filter(r -> r.getTotalDuration() > 0 && r.getDeepSleep() != null)
                    .mapToDouble(r -> (double) r.getDeepSleep() / r.getTotalDuration())
                    .average().orElse(0);
            if (avgDeepRatio < 0.15) {
                recommendTags.add("深睡眠");
            }
        }
        
        // 如果没有特定推荐，返回热门文章
        if (recommendTags.isEmpty()) {
            return knowledgeArticleMapper.selectList(
                    new LambdaQueryWrapper<KnowledgeArticle>()
                            .eq(KnowledgeArticle::getStatus, 1)
                            .orderByDesc(KnowledgeArticle::getViewCount)
                            .last("LIMIT 5")
            );
        }
        
        // 根据标签推荐
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getStatus, 1);
        
        wrapper.and(w -> {
            for (int i = 0; i < recommendTags.size(); i++) {
                if (i == 0) {
                    w.like(KnowledgeArticle::getTags, recommendTags.get(i));
                } else {
                    w.or().like(KnowledgeArticle::getTags, recommendTags.get(i));
                }
            }
        });
        
        wrapper.orderByDesc(KnowledgeArticle::getViewCount).last("LIMIT 5");
        
        List<KnowledgeArticle> articles = knowledgeArticleMapper.selectList(wrapper);
        
        // 如果推荐结果不足，补充热门文章
        if (articles.size() < 5) {
            List<KnowledgeArticle> hotArticles = knowledgeArticleMapper.selectList(
                    new LambdaQueryWrapper<KnowledgeArticle>()
                            .eq(KnowledgeArticle::getStatus, 1)
                            .notIn(KnowledgeArticle::getId, 
                                    articles.stream().map(KnowledgeArticle::getId).toList())
                            .orderByDesc(KnowledgeArticle::getViewCount)
                            .last("LIMIT " + (5 - articles.size()))
            );
            articles.addAll(hotArticles);
        }
        
        return articles;
    }
}
