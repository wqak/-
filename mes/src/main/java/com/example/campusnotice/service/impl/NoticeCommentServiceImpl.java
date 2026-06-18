package com.example.campusnotice.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.campusnotice.entity.CommentVO;
import com.example.campusnotice.entity.NoticeComment;
import com.example.campusnotice.mapper.NoticeCommentMapper;
import com.example.campusnotice.service.NoticeCommentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeCommentServiceImpl implements NoticeCommentService {

    private final NoticeCommentMapper commentMapper;

    public NoticeCommentServiceImpl(NoticeCommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    @Override
    public List<NoticeComment> getCommentsByNoticeId(Integer noticeId) {
        if (noticeId == null) {
            return List.of();
        }
        return commentMapper.selectByNoticeId(noticeId);
    }

    @Override
    public List<NoticeComment> getAllComments() {
        return commentMapper.selectAll();
    }

    @Override
    public boolean addComment(NoticeComment comment) {
        if (comment == null || comment.getNoticeId() == null || StrUtil.isBlank(comment.getContent())) {
            return false;
        }
        return commentMapper.insert(comment) > 0;
    }

    @Override
    public NoticeComment getCommentById(Integer id) {
        if (id == null) {
            return null;
        }
        return commentMapper.selectById(id);
    }

    @Override
    public boolean deleteComment(Integer id) {
        if (id == null) {
            return false;
        }
        commentMapper.deleteByParentId(id); // 级联删除子评论
        return commentMapper.delete(id) > 0;
    }

    @Override
    public List<NoticeComment> getCommentsByUserId(Integer userId) {
        if (userId == null) {
            return List.of();
        }
        return commentMapper.selectByUserId(userId);
    }

    @Override
    public List<CommentVO> getCommentsByUserIdWithNotice(Integer userId) {
        if (userId == null) {
            return List.of();
        }
        return commentMapper.selectByUserIdWithNotice(userId);
    }
}
