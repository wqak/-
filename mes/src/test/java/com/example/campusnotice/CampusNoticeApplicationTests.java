package com.example.campusnotice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CampusNoticeApplicationTests {

    @Test
    void contextLoads() {
        // 验证 Spring 上下文可以正常加载
    }
}
