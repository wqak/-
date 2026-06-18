package com.example.campusnotice.service.impl;

import com.example.campusnotice.entity.Notification;
import com.example.campusnotice.mapper.NotificationMapper;
import com.example.campusnotice.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    public List<Notification> getNotificationsByUserId(Integer userId) {
        return notificationMapper.selectByUserId(userId);
    }

    @Override
    public boolean markAsRead(Integer id) {
        return notificationMapper.updateIsRead(id) > 0;
    }

    @Override
    public boolean markAllAsRead(Integer userId) {
        notificationMapper.markAllAsRead(userId);
        return true;
    }

    @Override
    public boolean deleteNotification(Integer id) {
        return notificationMapper.deleteById(id) > 0;
    }

    @Override
    public boolean clearAll(Integer userId) {
        notificationMapper.deleteAllByUserId(userId);
        return true;
    }

    @Override
    public int countUnread(Integer userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    public void addNotification(Notification notification) {
        if (notification.getIsRead() == null) {
            notification.setIsRead(0);
        }
        notificationMapper.insert(notification);
    }
}
