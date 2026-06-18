package com.example.campusnotice.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.entity.User;
import com.example.campusnotice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("${api.prefix}/admin/user")
public class AdminUserController {

    private static final Logger log = LoggerFactory.getLogger(AdminUserController.class);

    private final UserService userService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/list")
    public Result<List<User>> getAllUsers(HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");

        try {
            String cacheKey = "admin:user:list";
            String cachedList = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedList)) {
                List<User> users = JSON.parseArray(cachedList, User.class);
                sortWithCurrentFirst(users, currentUserId);
                return Result.success(users);
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
        }

        List<User> users = userService.getAllUsers();
        sortWithCurrentFirst(users, currentUserId);
        try {
            redisTemplate.opsForValue().set("admin:user:list", JSON.toJSONString(users), 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存写入: {}", e.getMessage());
        }
        return Result.success(users);
    }

    private void sortWithCurrentFirst(List<User> users, Integer currentUserId) {
        if (currentUserId == null) {
            return;
        }
        users.sort((a, b) -> {
            if (a.getId().equals(currentUserId)) {
                return -1;
            }
            if (b.getId().equals(currentUserId)) {
                return 1;
            }
            return a.getId().compareTo(b.getId());
        });
    }

    @PutMapping("/status")
    public Result<Void> updateUserStatus(@RequestBody Map<String, Integer> data, HttpServletRequest request) {
        Integer id = data.get("id");
        Integer status = data.get("status");
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id) && status == 0) {
            return Result.error(ErrorCode.FORBIDDEN, "不能禁用自己的账号");
        }
        boolean success = userService.updateUserStatus(id, status);
        if (success) {
            try {
                redisTemplate.delete("admin:user:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("操作成功");
        }
        return Result.error(ErrorCode.USER_NOT_FOUND);
    }

    @PostMapping("/add")
    public Result<Void> addUser(@RequestBody User user) {
        boolean success = userService.createUser(user);
        if (success) {
            try {
                redisTemplate.delete("admin:user:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("创建成功");
        }
        return Result.error(ErrorCode.STUDENT_NO_EXISTS);
    }

    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody User user) {
        boolean success = userService.updateUser(user);
        if (success) {
            try {
                redisTemplate.delete("admin:user:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("修改成功");
        }
        return Result.error(ErrorCode.USER_NOT_FOUND);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Integer id, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id)) {
            return Result.error(ErrorCode.FORBIDDEN, "不能删除自己的账号");
        }
        boolean success = userService.deleteUser(id);
        if (success) {
            try {
                redisTemplate.delete("admin:user:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("删除成功");
        }
        return Result.error(ErrorCode.USER_NOT_FOUND);
    }
}
