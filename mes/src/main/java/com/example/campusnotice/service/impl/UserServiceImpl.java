package com.example.campusnotice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.example.campusnotice.entity.User;
import com.example.campusnotice.mapper.UserMapper;
import com.example.campusnotice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final int MIN_PASSWORD_LENGTH = 6;

    @Value("${invite.code}")
    private String inviteCode;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User login(String stuNo, String password) {
        if (StrUtil.isBlank(stuNo) || StrUtil.isBlank(password)) {
            return null;
        }
        User user = userMapper.selectByStuNo(stuNo);
        if (user != null && user.getStatus() == 1) {
            boolean passwordMatch = false;
            String storedPwd = user.getPassword();

            // 方式1: BCrypt验证（数据库存储的是加密密码）
            try {
                if (storedPwd != null && storedPwd.startsWith("$2a$")) {
                    passwordMatch = passwordEncoder.matches(password, storedPwd);
                }
            } catch (Exception e) {
                log.warn("BCrypt验证异常: {}", e.getMessage());
            }

            // 方式2: 明文直接比较（兼容手动插入的明文密码）
            if (!passwordMatch && storedPwd != null) {
                passwordMatch = password.equals(storedPwd);
            }

            if (passwordMatch) {
                // 使用BeanUtil拷贝对象，避免敏感信息泄露
                User safeUser = new User();
                BeanUtil.copyProperties(user, safeUser);
                safeUser.setPassword(null); // 不返回密码
                return safeUser;
            }
        }
        return null;
    }

    @Override
    public boolean register(User user) {
        if (StrUtil.isBlank(user.getStuNo()) || StrUtil.isBlank(user.getPassword())) {
            return false;
        }
        if (userMapper.selectByStuNo(user.getStuNo()) != null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(0);
        user.setStatus(1);
        return userMapper.insert(user) > 0;
    }

    @Override
    public boolean upgradeToAdmin(Integer userId, String inviteCode) {
        if (StrUtil.isBlank(inviteCode) || !this.inviteCode.equals(inviteCode)) {
            return false;
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        user.setRole(1);
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean updatePassword(Integer id, String oldPassword, String newPassword) {
        if (StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            return false;
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            return false;
        }
        String storedPwd = user.getPassword();
        boolean passwordMatch = false;

        // 方式1: BCrypt验证（数据库存储的是加密密码）
        try {
            if (storedPwd != null && storedPwd.startsWith("$2a$")) {
                passwordMatch = passwordEncoder.matches(oldPassword, storedPwd);
            }
        } catch (Exception e) {
            log.warn("BCrypt验证异常: {}", e.getMessage());
        }

        // 方式2: 明文直接比较（兼容手动插入的明文密码）
        if (!passwordMatch && storedPwd != null) {
            passwordMatch = oldPassword.equals(storedPwd);
        }

        if (!passwordMatch) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        return userMapper.update(user) > 0;
    }


    @Override
    public List<User> getAllUsers() {
        List<User> users = userMapper.selectAll();
        // 清除所有用户密码
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @Override
    public boolean updateUserStatus(Integer id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return false;
        }
        user.setStatus(status);
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean resetPasswordByStuNo(String stuNo, String newPassword) {
        if (StrUtil.isBlank(stuNo) || StrUtil.isBlank(newPassword)) {
            return false;
        }
        User user = userMapper.selectByStuNo(stuNo);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean createUser(User user) {
        if (StrUtil.isBlank(user.getStuNo()) || StrUtil.isBlank(user.getPassword())) {
            return false;
        }
        if (userMapper.selectByStuNo(user.getStuNo()) != null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null) {
            user.setRole(0);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        return userMapper.insert(user) > 0;
    }

    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            return false;
        }
        // 如果密码不为空则更新密码
        if (StrUtil.isNotBlank(user.getPassword())) {
            if (user.getPassword().length() < MIN_PASSWORD_LENGTH) {
                return false;
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean deleteUser(Integer id) {
        if (id == null) {
            return false;
        }
        return userMapper.deleteById(id) > 0;
    }
}
