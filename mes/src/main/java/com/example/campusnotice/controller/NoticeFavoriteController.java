package com.example.campusnotice.controller;

import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.entity.FavoriteVO;
import com.example.campusnotice.entity.NoticeFavorite;
import com.example.campusnotice.exception.UnauthorizedException;
import com.example.campusnotice.service.NoticeFavoriteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/favorite")
public class NoticeFavoriteController {

    @Autowired
    private NoticeFavoriteService noticeFavoriteService;

    @PostMapping("/add")
    public Result<Void> addFavorite(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Integer userIdInt = (Integer) request.getAttribute("userId");
        if (userIdInt == null) {
            throw new UnauthorizedException();
        }
        Long userId = userIdInt.longValue();

        Object noticeIdObj = params.get("noticeId");
        if (noticeIdObj == null) {
            return Result.error(ErrorCode.BAD_REQUEST, "公告ID不能为空");
        }
        Long noticeId = noticeIdObj instanceof Number ? ((Number) noticeIdObj).longValue() : Long.valueOf(noticeIdObj.toString());

        boolean success = noticeFavoriteService.addFavorite(userId, noticeId);
        if (success) {
            return Result.successMessage("收藏成功");
        }
        return Result.error(ErrorCode.FAVORITE_EXISTS);
    }

    @DeleteMapping("/remove")
    public Result<Void> removeFavorite(@RequestParam Long noticeId, HttpServletRequest request) {
        Integer userIdInt = (Integer) request.getAttribute("userId");
        if (userIdInt == null) {
            throw new UnauthorizedException();
        }
        Long userId = userIdInt.longValue();

        boolean success = noticeFavoriteService.removeFavorite(userId, noticeId);
        if (success) {
            return Result.successMessage("取消收藏成功");
        }
        return Result.error(ErrorCode.FAVORITE_NOT_FOUND);
    }

    @GetMapping("/my")
    public Result<List<NoticeFavorite>> getMyFavorites(HttpServletRequest request) {
        Integer userIdInt = (Integer) request.getAttribute("userId");
        if (userIdInt == null) {
            throw new UnauthorizedException();
        }
        Long userId = userIdInt.longValue();

        List<NoticeFavorite> favorites = noticeFavoriteService.getUserFavorites(userId);
        return Result.success(favorites);
    }

    @GetMapping("/my/details")
    public Result<List<FavoriteVO>> getMyFavoritesWithNotice(HttpServletRequest request) {
        Integer userIdInt = (Integer) request.getAttribute("userId");
        if (userIdInt == null) {
            throw new UnauthorizedException();
        }
        Long userId = userIdInt.longValue();

        List<FavoriteVO> favorites = noticeFavoriteService.getFavoritesWithNotice(userId);
        return Result.success(favorites);
    }

    @GetMapping("/check")
    public Result<Map<String, Object>> checkFavorite(@RequestParam Long noticeId, HttpServletRequest request) {
        Integer userIdInt = (Integer) request.getAttribute("userId");
        if (userIdInt == null) {
            throw new UnauthorizedException();
        }
        Long userId = userIdInt.longValue();

        boolean favorited = noticeFavoriteService.isFavorited(userId, noticeId);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return Result.success(result);
    }

    @GetMapping("/count")
    public Result<Map<String, Object>> getFavoriteCount(@RequestParam Long noticeId) {
        int count = noticeFavoriteService.getFavoriteCount(noticeId);
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
}
