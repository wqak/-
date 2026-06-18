package com.example.campusnotice.service.impl;

import com.example.campusnotice.entity.FavoriteVO;
import com.example.campusnotice.entity.NoticeFavorite;
import com.example.campusnotice.mapper.NoticeFavoriteMapper;
import com.example.campusnotice.service.NoticeFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeFavoriteServiceImpl implements NoticeFavoriteService {

    @Autowired
    private NoticeFavoriteMapper noticeFavoriteMapper;

    @Override
    public boolean addFavorite(Long userId, Long noticeId) {
        if (userId == null || noticeId == null) {
            return false;
        }
        
        // 检查是否已收藏
        NoticeFavorite existing = noticeFavoriteMapper.selectByUserIdAndNoticeId(userId, noticeId);
        if (existing != null) {
            return false;
        }
        
        NoticeFavorite favorite = new NoticeFavorite();
        favorite.setUserId(userId);
        favorite.setNoticeId(noticeId);
        
        return noticeFavoriteMapper.insert(favorite) > 0;
    }

    @Override
    public boolean removeFavorite(Long userId, Long noticeId) {
        if (userId == null || noticeId == null) {
            return false;
        }
        
        return noticeFavoriteMapper.deleteByUserIdAndNoticeId(userId, noticeId) > 0;
    }

    @Override
    public List<NoticeFavorite> getUserFavorites(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return noticeFavoriteMapper.selectByUserId(userId);
    }

    @Override
    public List<FavoriteVO> getFavoritesWithNotice(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return noticeFavoriteMapper.selectFavoritesWithNotice(userId);
    }

    @Override
    public boolean isFavorited(Long userId, Long noticeId) {
        if (userId == null || noticeId == null) {
            return false;
        }
        return noticeFavoriteMapper.selectByUserIdAndNoticeId(userId, noticeId) != null;
    }

    @Override
    public int getFavoriteCount(Long noticeId) {
        if (noticeId == null) {
            return 0;
        }
        return noticeFavoriteMapper.countByNoticeId(noticeId);
    }
}
