package com.sleep.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sleep.common.BusinessException;
import com.sleep.entity.AudioCategory;
import com.sleep.entity.AudioResource;
import com.sleep.entity.UserAudioFavorite;
import com.sleep.mapper.AudioCategoryMapper;
import com.sleep.mapper.AudioResourceMapper;
import com.sleep.mapper.UserAudioFavoriteMapper;
import com.sleep.util.SecurityUtil;
import com.sleep.vo.AudioVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AudioService {

    private final AudioCategoryMapper audioCategoryMapper;
    private final AudioResourceMapper audioResourceMapper;
    private final UserAudioFavoriteMapper userAudioFavoriteMapper;

    public List<AudioCategory> getCategories() {
        return audioCategoryMapper.selectList(
                new LambdaQueryWrapper<AudioCategory>().orderByAsc(AudioCategory::getSortOrder)
        );
    }

    public IPage<AudioVO> getAudioList(int page, int size, Long categoryId) {
        LambdaQueryWrapper<AudioResource> wrapper = new LambdaQueryWrapper<AudioResource>()
                .eq(AudioResource::getStatus, 1)
                .orderByDesc(AudioResource::getPlayCount);
        
        if (categoryId != null) {
            wrapper.eq(AudioResource::getCategoryId, categoryId);
        }
        
        IPage<AudioResource> audioPage = audioResourceMapper.selectPage(new Page<>(page, size), wrapper);
        
        // 获取用户收藏列表
        Long userId = SecurityUtil.getCurrentUserId();
        Set<Long> favoriteIds = getFavoriteIds(userId);
        
        return audioPage.convert(audio -> {
            AudioVO vo = new AudioVO();
            vo.setId(audio.getId());
            vo.setCategoryId(audio.getCategoryId());
            vo.setName(audio.getName());
            vo.setDescription(audio.getDescription());
            vo.setCoverUrl(audio.getCoverUrl());
            vo.setAudioUrl(audio.getAudioUrl());
            vo.setDuration(audio.getDuration());
            vo.setPlayCount(audio.getPlayCount());
            vo.setFavorited(favoriteIds.contains(audio.getId()));
            return vo;
        });
    }

    public AudioVO getAudio(Long id) {
        AudioResource audio = audioResourceMapper.selectById(id);
        if (audio == null || audio.getStatus() != 1) {
            throw new BusinessException("音频不存在");
        }
        
        Long userId = SecurityUtil.getCurrentUserId();
        Set<Long> favoriteIds = getFavoriteIds(userId);
        
        AudioVO vo = new AudioVO();
        vo.setId(audio.getId());
        vo.setCategoryId(audio.getCategoryId());
        vo.setName(audio.getName());
        vo.setDescription(audio.getDescription());
        vo.setCoverUrl(audio.getCoverUrl());
        vo.setAudioUrl(audio.getAudioUrl());
        vo.setDuration(audio.getDuration());
        vo.setPlayCount(audio.getPlayCount());
        vo.setFavorited(favoriteIds.contains(audio.getId()));
        
        return vo;
    }

    public void addFavorite(Long audioId) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        // 检查是否已收藏
        Long count = userAudioFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserAudioFavorite>()
                        .eq(UserAudioFavorite::getUserId, userId)
                        .eq(UserAudioFavorite::getAudioId, audioId)
        );
        if (count > 0) {
            throw new BusinessException("已收藏该音频");
        }
        
        UserAudioFavorite favorite = new UserAudioFavorite();
        favorite.setUserId(userId);
        favorite.setAudioId(audioId);
        userAudioFavoriteMapper.insert(favorite);
        
        log.info("用户收藏音频: userId={}, audioId={}", userId, audioId);
    }

    public void removeFavorite(Long audioId) {
        Long userId = SecurityUtil.getCurrentUserId();
        
        userAudioFavoriteMapper.delete(
                new LambdaQueryWrapper<UserAudioFavorite>()
                        .eq(UserAudioFavorite::getUserId, userId)
                        .eq(UserAudioFavorite::getAudioId, audioId)
        );
        
        log.info("用户取消收藏音频: userId={}, audioId={}", userId, audioId);
    }

    public List<AudioVO> getFavorites() {
        Long userId = SecurityUtil.getCurrentUserId();
        
        List<UserAudioFavorite> favorites = userAudioFavoriteMapper.selectList(
                new LambdaQueryWrapper<UserAudioFavorite>()
                        .eq(UserAudioFavorite::getUserId, userId)
                        .orderByDesc(UserAudioFavorite::getCreatedAt)
        );
        
        if (favorites.isEmpty()) {
            return List.of();
        }
        
        List<Long> audioIds = favorites.stream()
                .map(UserAudioFavorite::getAudioId)
                .collect(Collectors.toList());
        
        List<AudioResource> audios = audioResourceMapper.selectList(
                new LambdaQueryWrapper<AudioResource>()
                        .in(AudioResource::getId, audioIds)
                        .eq(AudioResource::getStatus, 1)
        );
        
        return audios.stream().map(audio -> {
            AudioVO vo = new AudioVO();
            vo.setId(audio.getId());
            vo.setCategoryId(audio.getCategoryId());
            vo.setName(audio.getName());
            vo.setDescription(audio.getDescription());
            vo.setCoverUrl(audio.getCoverUrl());
            vo.setAudioUrl(audio.getAudioUrl());
            vo.setDuration(audio.getDuration());
            vo.setPlayCount(audio.getPlayCount());
            vo.setFavorited(true);
            return vo;
        }).collect(Collectors.toList());
    }

    public void recordPlay(Long audioId) {
        AudioResource audio = audioResourceMapper.selectById(audioId);
        if (audio != null) {
            audio.setPlayCount(audio.getPlayCount() + 1);
            audioResourceMapper.updateById(audio);
        }
    }

    private Set<Long> getFavoriteIds(Long userId) {
        if (userId == null) {
            return Set.of();
        }
        List<UserAudioFavorite> favorites = userAudioFavoriteMapper.selectList(
                new LambdaQueryWrapper<UserAudioFavorite>().eq(UserAudioFavorite::getUserId, userId)
        );
        return favorites.stream()
                .map(UserAudioFavorite::getAudioId)
                .collect(Collectors.toSet());
    }
}
