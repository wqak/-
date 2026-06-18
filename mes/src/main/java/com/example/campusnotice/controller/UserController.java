package com.example.campusnotice.controller;

import cn.hutool.core.util.StrUtil;
import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.dto.request.LoginRequest;
import com.example.campusnotice.dto.request.PasswordChangeRequest;
import com.example.campusnotice.dto.request.UserRegisterRequest;
import com.example.campusnotice.dto.response.LoginResponse;
import com.example.campusnotice.entity.User;
import com.example.campusnotice.exception.UnauthorizedException;
import com.example.campusnotice.mapper.UserMapper;
import com.example.campusnotice.service.UserService;
import com.example.campusnotice.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("${api.prefix}/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Value("${invite.code}")
    private String inviteCode;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        User user = userService.login(request.getStuNo(), request.getPassword());
        if (user != null) {
            String token = jwtUtil.generateToken(user.getId(), user.getStuNo(), user.getRole());
            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                    user.getId(), user.getStuNo(), user.getName(), user.getRole(), user.getAvatar());
            return Result.success(new LoginResponse(token, userInfo));
        }
        return Result.error(ErrorCode.UNAUTHORIZED, "账号或密码错误");
    }

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody UserRegisterRequest request) {
        User user = new User();
        user.setStuNo(request.getStuNo());
        user.setName(request.getName());
        user.setPassword(request.getPassword());
        boolean success = userService.register(user);
        if (success) {
            return Result.successMessage("注册成功");
        }
        return Result.error(ErrorCode.STUDENT_NO_EXISTS);
    }

    @PostMapping("/reset")
    public Result<Void> resetPassword(@RequestBody Map<String, String> params) {
        String stuNo = params.get("stuNo");
        String newPassword = params.get("password");
        String code = params.get("inviteCode");

        if (StrUtil.isBlank(stuNo) || StrUtil.isBlank(newPassword) || StrUtil.isBlank(code)) {
            return Result.error(ErrorCode.BAD_REQUEST, "账号、密码和邀请码不能为空");
        }
        if (!this.inviteCode.equals(code)) {
            return Result.error(ErrorCode.INVITE_CODE_INVALID);
        }
        boolean success = userService.resetPasswordByStuNo(stuNo, newPassword);
        if (success) {
            return Result.successMessage("密码重置成功，请使用新密码登录");
        }
        return Result.error(ErrorCode.USER_NOT_FOUND);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        // 将当前token加入Redis黑名单，使其他标签页的token失效
        String authHeader = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                long ttl = jwtUtil.getRemainingExpiration(token);
                if (ttl > 0) {
                    redisTemplate.opsForValue().set(
                            "blacklist:token:" + token,
                            "1",
                            ttl,
                            TimeUnit.MILLISECONDS
                    );
                    log.info("Token已加入黑名单，剩余有效期: {}ms", ttl);
                }
            } catch (Exception e) {
                log.warn("Redis不可用，跳过黑名单: {}", e.getMessage());
            }
        }
        return Result.successMessage("退出成功");
    }

    @PostMapping("/upgrade")
    public Result<?> upgrade(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        String inviteCode = params.get("inviteCode");
        boolean success = userService.upgradeToAdmin(userId, inviteCode);
        if (success) {
            try {
                redisTemplate.delete("admin:user:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            User user = userMapper.selectById(userId);
            if (user != null) {
                String newToken = jwtUtil.generateToken(user.getId(), user.getStuNo(), 1);
                Map<String, Object> result = new HashMap<>();
                result.put("token", newToken);
                result.put("user", user);
                return Result.success(result);
            }
            return Result.successMessage("升级成功");
        }
        return Result.error(ErrorCode.INVITE_CODE_INVALID);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Validated @RequestBody PasswordChangeRequest request, HttpServletRequest httpRequest) {
        Integer userId = (Integer) httpRequest.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        boolean success = userService.updatePassword(userId, request.getOldPassword(), request.getNewPassword());
        if (success) {
            return Result.successMessage("密码修改成功，请重新登录");
        }
        return Result.error(ErrorCode.PASSWORD_ERROR);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        User user = userMapper.selectById(userId);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error(ErrorCode.USER_NOT_FOUND);
    }

    @PutMapping("/name")
    public Result<Void> updateName(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        String name = params.get("name");
        if (StrUtil.isBlank(name)) {
            return Result.error(ErrorCode.BAD_REQUEST, "姓名不能为空");
        }
        User user = new User();
        user.setId(userId);
        user.setName(name);
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.successMessage("姓名更新成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "姓名更新失败");
    }

    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            throw new UnauthorizedException();
        }
        String avatar = params.get("avatar");
        if (StrUtil.isBlank(avatar)) {
            return Result.error(ErrorCode.BAD_REQUEST, "头像URL不能为空");
        }
        User user = new User();
        user.setId(userId);
        user.setAvatar(avatar);
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.successMessage("头像更新成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "头像更新失败");
    }
}
