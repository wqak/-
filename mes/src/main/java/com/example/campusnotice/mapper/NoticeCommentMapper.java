package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.CommentVO;
import com.example.campusnotice.entity.NoticeComment;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoticeCommentMapper {
    List<NoticeComment> selectByNoticeId(Integer noticeId);
    NoticeComment selectById(Integer id);
    List<NoticeComment> selectAll();
    int insert(NoticeComment comment);
    int delete(Integer id);
    int deleteByParentId(Integer parentId);
    List<NoticeComment> selectByUserId(Integer userId);
    List<CommentVO> selectByUserIdWithNotice(Integer userId);
}
