package com.example.campusnotice.config;

import com.example.campusnotice.entity.User;
import com.example.campusnotice.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "prod"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataInitializer(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void run(String... args) {
        // 检查默认管理员是否存在
        if (userMapper.selectByStuNo("admin") == null) {
            log.info("默认管理员账号不存在，正在创建...");
            User admin = new User();
            admin.setStuNo("admin");
            admin.setName("系统管理员");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole(1);
            admin.setStatus(1);
            userMapper.insert(admin);
            log.info("管理员账号创建成功：admin / 123456");
        }
        // 检查默认学生是否存在
        if (userMapper.selectByStuNo("user") == null) {
            log.info("默认用户账号不存在，正在创建...");
            User student = new User();
            student.setStuNo("user");
            student.setName("普通用户");
            student.setPassword(passwordEncoder.encode("123456"));
            student.setRole(0);
            student.setStatus(1);
            userMapper.insert(student);
            log.info("用户账号创建成功：user / 123456");
        }
    }
}
