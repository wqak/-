package com.example.campusnotice.service;

import com.example.campusnotice.entity.Notice;
import java.util.List;

public interface NoticeService {
    List<Notice> getAllNotices();
    List<Notice> getAllNoticesForAdmin();
    List<Notice> searchByTitle(String title);
    Notice getNoticeById(Integer id);
    boolean addNotice(Notice notice);
    boolean updateNotice(Notice notice);
    boolean deleteNotice(Integer id);
    boolean updateTopStatus(Integer id, Integer isTop);
    boolean updateNoticeStatus(Integer id, Integer status);
    void incrementViewCount(Integer id);
}
