package com.example.campusnotice.config;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ServerStartupManager {

    private static String startupId;
    private static LocalDateTime startupTime;

    public ServerStartupManager() {
        startupId = UUID.randomUUID().toString();
        startupTime = LocalDateTime.now();
    }

    public static String getStartupId() {
        return startupId;
    }

    public static LocalDateTime getStartupTime() {
        return startupTime;
    }
}