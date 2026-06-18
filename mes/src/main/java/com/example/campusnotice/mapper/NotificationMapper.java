package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NotificationMapper {
    List<Notification> selectByUserId(Integer userId);
    Notification selectById(Integer id);
    int insert(Notification notification);
    int updateIsRead(Integer id);
    int markAllAsRead(Integer userId);
    int deleteById(Integer id);
    int deleteAllByUserId(Integer userId);
    int countUnread(Integer userId);
}
