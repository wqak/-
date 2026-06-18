package com.example.campusnotice.service;

import com.example.campusnotice.entity.CommentVO;
import com.example.campusnotice.entity.NoticeComment;
import java.util.List;

public interface NoticeCommentService {
    List<NoticeComment> getCommentsByNoticeId(Integer noticeId);
    List<NoticeComment> getAllComments();
    NoticeComment getCommentById(Integer id);
    boolean addComment(NoticeComment comment);
    boolean deleteComment(Integer id);
    List<NoticeComment> getCommentsByUserId(Integer userId);
    List<CommentVO> getCommentsByUserIdWithNotice(Integer userId);
}
