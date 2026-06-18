package com.example.campusnotice.controller;

import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.entity.Notification;
import com.example.campusnotice.exception.UnauthorizedException;
import com.example.campusnotice.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/list")
    public Result<List<Notification>> list(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
        return Result.success(notifications);
    }

    @GetMapping("/unread")
    public Result<Map<String, Integer>> unread(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        int count = notificationService.countUnread(userId);
        return Result.success(Map.of("count", count));
    }

    @PutMapping("/read/{id}")
    public Result<Void> markRead(@PathVariable Integer id) {
        boolean success = notificationService.markAsRead(id);
        if (success) {
            return Result.successMessage("已标记为已读");
        }
        return Result.error(ErrorCode.NOT_FOUND, "通知不存在");
    }

    @PutMapping("/readAll")
    public Result<Void> markAllRead(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        notificationService.markAllAsRead(userId);
        return Result.successMessage("已全部标记为已读");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        boolean success = notificationService.deleteNotification(id);
        if (success) {
            return Result.successMessage("删除成功");
        }
        return Result.error(ErrorCode.NOT_FOUND, "通知不存在");
    }

    @DeleteMapping("/clear")
    public Result<Void> clearAll(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        notificationService.clearAll(userId);
        return Result.successMessage("已清空所有消息");
    }
}
