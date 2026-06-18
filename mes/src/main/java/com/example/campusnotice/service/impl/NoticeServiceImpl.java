package com.example.campusnotice.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.campusnotice.entity.Notice;
import com.example.campusnotice.mapper.NoticeMapper;
import com.example.campusnotice.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeServiceImpl(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public List<Notice> getAllNotices() {
        return noticeMapper.selectAll();
    }

    @Override
    public List<Notice> getAllNoticesForAdmin() {
        return noticeMapper.selectAllAdmin();
    }

    @Override
    public List<Notice> searchByTitle(String title) {
        if (StrUtil.isBlank(title)) {
            return getAllNotices();
        }
        return noticeMapper.selectByTitle(title);
    }

    @Override
    public Notice getNoticeById(Integer id) {
        return noticeMapper.selectById(id);
    }

    @Override
    public boolean addNotice(Notice notice) {
        if (notice == null || StrUtil.isBlank(notice.getTitle())) {
            return false;
        }
        return noticeMapper.insert(notice) > 0;
    }

    @Override
    public boolean updateNotice(Notice notice) {
        if (notice == null || notice.getId() == null) {
            return false;
        }
        return noticeMapper.update(notice) > 0;
    }

    @Override
    public boolean deleteNotice(Integer id) {
        if (id == null) {
            return false;
        }
        return noticeMapper.delete(id) > 0;
    }

    @Override
    public boolean updateTopStatus(Integer id, Integer isTop) {
        if (id == null || isTop == null) {
            return false;
        }
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return false;
        }
        notice.setIsTop(isTop);
        return noticeMapper.update(notice) > 0;
    }

    @Override
    public boolean updateNoticeStatus(Integer id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return false;
        }
        notice.setStatus(status);
        return noticeMapper.update(notice) > 0;
    }

    @Override
    public void incrementViewCount(Integer id) {
        if (id != null) {
            noticeMapper.updateViewCount(id);
        }
    }
}
