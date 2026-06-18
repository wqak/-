package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.NoticeFavorite;
import com.example.campusnotice.entity.FavoriteVO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoticeFavoriteMapper {
    int insert(NoticeFavorite favorite);
    int deleteByUserIdAndNoticeId(Long userId, Long noticeId);
    NoticeFavorite selectByUserIdAndNoticeId(Long userId, Long noticeId);
    List<NoticeFavorite> selectByUserId(Long userId);
    List<FavoriteVO> selectFavoritesWithNotice(Long userId);
    int countByNoticeId(Long noticeId);
}
