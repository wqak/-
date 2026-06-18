package com.example.campusnotice.service;

import com.example.campusnotice.entity.FavoriteVO;
import com.example.campusnotice.entity.NoticeFavorite;
import java.util.List;

public interface NoticeFavoriteService {
    boolean addFavorite(Long userId, Long noticeId);
    boolean removeFavorite(Long userId, Long noticeId);
    List<NoticeFavorite> getUserFavorites(Long userId);
    List<FavoriteVO> getFavoritesWithNotice(Long userId);
    boolean isFavorited(Long userId, Long noticeId);
    int getFavoriteCount(Long noticeId);
}
