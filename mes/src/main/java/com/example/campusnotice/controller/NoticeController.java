package com.example.campusnotice.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.dto.request.NoticeCreateRequest;
import com.example.campusnotice.dto.request.NoticeUpdateRequest;
import com.example.campusnotice.entity.Notice;
import com.example.campusnotice.entity.Notification;
import com.example.campusnotice.entity.User;
import com.example.campusnotice.exception.ResourceNotFoundException;
import com.example.campusnotice.mapper.UserMapper;
import com.example.campusnotice.service.NoticeService;
import com.example.campusnotice.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("${api.prefix}/notice")
public class NoticeController {

    private static final Logger log = LoggerFactory.getLogger(NoticeController.class);

    private final NoticeService noticeService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/admin/list")
    public Result<List<Notice>> getAllNoticesForAdmin() {
        List<Notice> notices = noticeService.getAllNoticesForAdmin();
        return Result.success(notices);
    }

    @GetMapping("/list")
    public Result<List<Notice>> getAllNotices() {
        try {
            String cacheKey = "notice:list";
            String cachedList = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedList)) {
                List<Notice> notices = JSON.parseArray(cachedList, Notice.class);
                return Result.success(notices);
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
        }

        List<Notice> notices = noticeService.getAllNotices();
        try {
            redisTemplate.opsForValue().set("notice:list", JSON.toJSONString(notices), 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存写入: {}", e.getMessage());
        }
        return Result.success(notices);
    }

    @GetMapping("/search")
    public Result<List<Notice>> searchByTitle(@RequestParam String title) {
        List<Notice> notices = noticeService.searchByTitle(title);
        return Result.success(notices);
    }

    @GetMapping("/{id}")
    public Result<Notice> getNoticeById(@PathVariable Integer id) {
        noticeService.incrementViewCount(id);
        try {
            redisTemplate.delete("notice:detail:" + id);
            redisTemplate.delete("notice:list");
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存清除: {}", e.getMessage());
        }
        try {
            String cacheKey = "notice:detail:" + id;
            String cachedNotice = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedNotice)) {
                Notice notice = JSON.parseObject(cachedNotice, Notice.class);
                return Result.success(notice);
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
        }

        Notice notice = noticeService.getNoticeById(id);
        if (notice != null) {
            try {
                redisTemplate.opsForValue().set("notice:detail:" + id, JSON.toJSONString(notice), 5, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("Redis不可用，跳过缓存写入: {}", e.getMessage());
            }
            return Result.success(notice);
        }
        throw new ResourceNotFoundException("公告", id);
    }

    @PostMapping("/add")
    public Result<Void> addNotice(@Validated @RequestBody NoticeCreateRequest request, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        Notice notice = new Notice();
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setCategoryId(request.getCategoryId());
        notice.setStatus(request.getStatus() != null ? Integer.parseInt(request.getStatus()) : 0);
        notice.setPublisherId(userId);
        boolean success = noticeService.addNotice(notice);
        if (success) {
            try {
                redisTemplate.delete("notice:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            if (notice.getStatus() == 1 && notice.getId() != null) {
                sendNoticeNotification(notice.getId(), notice.getTitle());
            }
            return Result.successMessage("添加成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "添加失败");
    }

    @PutMapping("/update")
    public Result<Void> updateNotice(@Validated @RequestBody NoticeUpdateRequest request) {
        Notice notice = new Notice();
        notice.setId(request.getId());
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setCategoryId(request.getCategoryId());
        if (request.getStatus() != null) {
            notice.setStatus(Integer.parseInt(request.getStatus()));
        }
        boolean success = noticeService.updateNotice(notice);
        if (success) {
            try {
                redisTemplate.delete("notice:list");
                redisTemplate.delete("notice:detail:" + notice.getId());
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("修改成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "修改失败");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteNotice(@PathVariable Integer id) {
        boolean success = noticeService.deleteNotice(id);
        if (success) {
            try {
                redisTemplate.delete("notice:list");
                redisTemplate.delete("notice:detail:" + id);
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("删除成功");
        }
        return Result.error(ErrorCode.NOTICE_NOT_FOUND);
    }

    @PutMapping("/top")
    public Result<Void> updateTopStatus(@RequestBody Map<String, Integer> data) {
        Integer id = data.get("id");
        Integer isTop = data.get("isTop");
        boolean success = noticeService.updateTopStatus(id, isTop);
        if (success) {
            try {
                redisTemplate.delete("notice:list");
                redisTemplate.delete("notice:detail:" + id);
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("操作成功");
        }
        return Result.error(ErrorCode.NOTICE_NOT_FOUND);
    }

    @PutMapping("/status")
    public Result<Void> updateNoticeStatus(@RequestBody Map<String, Integer> data) {
        Integer id = data.get("id");
        Integer status = data.get("status");
        Notice oldNotice = noticeService.getNoticeById(id);
        boolean isPublishing = oldNotice != null && oldNotice.getStatus() == 0 && status != null && status == 1;

        boolean success = noticeService.updateNoticeStatus(id, status);
        if (success) {
            try {
                redisTemplate.delete("notice:list");
                redisTemplate.delete("notice:detail:" + id);
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            if (isPublishing && oldNotice.getTitle() != null) {
                sendNoticeNotification(id, oldNotice.getTitle());
            }
            return Result.successMessage("操作成功");
        }
        return Result.error(ErrorCode.NOTICE_NOT_FOUND);
    }

    private void sendNoticeNotification(Integer noticeId, String noticeTitle) {
        try {
            List<User> users = userMapper.selectAll();
            for (User user : users) {
                Notification notification = new Notification();
                notification.setUserId(user.getId());
                notification.setType("system");
                notification.setTitle("新公告：《" + noticeTitle + "》");
                notification.setContent("管理员发布了一篇新公告，请前往查看");
                notification.setRelatedId(noticeId);
                notificationService.addNotification(notification);
            }
            log.info("公告《{}》已发送通知给 {} 个用户", noticeTitle, users.size());
        } catch (Exception e) {
            log.warn("发送公告通知异常: {}", e.getMessage());
        }
    }
}
