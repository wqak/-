package com.example.campusnotice.service;

import com.example.campusnotice.entity.Notification;
import java.util.List;

public interface NotificationService {
    List<Notification> getNotificationsByUserId(Integer userId);
    boolean markAsRead(Integer id);
    boolean markAllAsRead(Integer userId);
    boolean deleteNotification(Integer id);
    boolean clearAll(Integer userId);
    int countUnread(Integer userId);
    void addNotification(Notification notification);
}
