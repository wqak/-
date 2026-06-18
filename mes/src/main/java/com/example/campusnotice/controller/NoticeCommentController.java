package com.example.campusnotice.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.dto.request.CommentCreateRequest;
import com.example.campusnotice.entity.CommentVO;
import com.example.campusnotice.entity.Notice;
import com.example.campusnotice.entity.NoticeComment;
import com.example.campusnotice.entity.Notification;
import com.example.campusnotice.exception.UnauthorizedException;
import com.example.campusnotice.service.NoticeCommentService;
import com.example.campusnotice.service.NotificationService;
import com.example.campusnotice.service.NoticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("${api.prefix}/comment")
public class NoticeCommentController {

    private static final Logger log = LoggerFactory.getLogger(NoticeCommentController.class);

    private final NoticeCommentService commentService;
    private final NoticeService noticeService;
    private final NotificationService notificationService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public NoticeCommentController(NoticeCommentService commentService, NoticeService noticeService, NotificationService notificationService) {
        this.commentService = commentService;
        this.noticeService = noticeService;
        this.notificationService = notificationService;
    }

    @GetMapping("/all")
    public Result<List<NoticeComment>> getAllComments() {
        List<NoticeComment> comments = commentService.getAllComments();
        return Result.success(comments);
    }

    @GetMapping("/my")
    public Result<List<NoticeComment>> getMyComments(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        List<NoticeComment> comments = commentService.getCommentsByUserId(userId);
        return Result.success(comments);
    }

    @GetMapping("/my/details")
    public Result<List<CommentVO>> getMyCommentsWithNotice(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        List<CommentVO> comments = commentService.getCommentsByUserIdWithNotice(userId);
        return Result.success(comments);
    }

    @GetMapping("/list/{noticeId}")
    public Result<List<NoticeComment>> getComments(@PathVariable Integer noticeId) {
        try {
            String cacheKey = "comment:list:" + noticeId;
            String cachedList = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedList)) {
                List<NoticeComment> comments = JSON.parseArray(cachedList, NoticeComment.class);
                return Result.success(comments);
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
        }

        List<NoticeComment> comments = commentService.getCommentsByNoticeId(noticeId);
        try {
            redisTemplate.opsForValue().set("comment:list:" + noticeId, JSON.toJSONString(comments), 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存写入: {}", e.getMessage());
        }
        return Result.success(comments);
    }

    @PostMapping("/add")
    public Result<Void> addComment(@Validated @RequestBody CommentCreateRequest request, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }

        NoticeComment comment = new NoticeComment();
        comment.setNoticeId(request.getNoticeId());
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        comment.setUserId(userId);

        boolean success = commentService.addComment(comment);
        if (success) {
            // 如果是回复评论，通知被回复的用户
            if (comment.getParentId() != null) {
                try {
                    NoticeComment parentComment = commentService.getCommentById(comment.getParentId());
                    if (parentComment != null && !parentComment.getUserId().equals(userId)) {
                        String replyContent = comment.getContent().length() > 50
                            ? comment.getContent().substring(0, 50) + "..."
                            : comment.getContent();
                        Notification replyNotif = new Notification();
                        replyNotif.setUserId(parentComment.getUserId());
                        replyNotif.setType("comment");
                        replyNotif.setTitle("回复通知");
                        replyNotif.setContent("用户 " + httpRequest.getAttribute("stuNo") + " 回复了你的评论: " + replyContent);
                        replyNotif.setRelatedId(comment.getNoticeId());
                        notificationService.addNotification(replyNotif);
                    }
                } catch (Exception e) {
                    log.warn("发送回复通知异常: {}", e.getMessage());
                }
            }

            // 给公告发布者发送评论通知
            try {
                Notice notice = noticeService.getNoticeById(comment.getNoticeId());
                if (notice != null && !notice.getPublisherId().equals(userId)) {
                    Notification notification = new Notification();
                    notification.setUserId(notice.getPublisherId());
                    notification.setType("comment");
                    notification.setTitle("新评论通知");
                    notification.setContent("您的公告《" + notice.getTitle() + "》收到了新的评论");
                    notification.setRelatedId(comment.getNoticeId());
                    notificationService.addNotification(notification);
                }
            } catch (Exception e) {
                log.warn("发送评论通知异常: {}", e.getMessage());
            }

            try {
                redisTemplate.delete("comment:list:" + comment.getNoticeId());
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("评论成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "评论失败");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteComment(@PathVariable Integer id, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }

        // 先获取评论信息，用于后续清除缓存和权限验证
        NoticeComment comment = commentService.getCommentById(id);
        if (comment == null) {
            return Result.error(ErrorCode.COMMENT_NOT_FOUND);
        }

        // 权限验证：只有评论作者或管理员可以删除
        if (!comment.getUserId().equals(userId)) {
            Integer userRole = (Integer) request.getAttribute("role");
            if (userRole == null || userRole != 1) {
                return Result.error(ErrorCode.FORBIDDEN, "无权删除此评论");
            }
        }

        boolean success = commentService.deleteComment(id);
        if (success) {
            try {
                // 清除对应公告的评论列表缓存
                redisTemplate.delete("comment:list:" + comment.getNoticeId());
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("删除成功");
        }
        return Result.error(ErrorCode.COMMENT_NOT_FOUND);
    }
}
