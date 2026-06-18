package com.example.campusnotice.service;

import com.example.campusnotice.entity.User;
import java.util.List;

public interface UserService {
    User login(String stuNo, String password);
    boolean register(User user);
    boolean upgradeToAdmin(Integer userId, String inviteCode);
    boolean updatePassword(Integer id, String oldPassword, String newPassword);
    List<User> getAllUsers();
    boolean updateUserStatus(Integer id, Integer status);
    boolean resetPasswordByStuNo(String stuNo, String newPassword);
    boolean createUser(User user);
    boolean updateUser(User user);
    boolean deleteUser(Integer id);
}
