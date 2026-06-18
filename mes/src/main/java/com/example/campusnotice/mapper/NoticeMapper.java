package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoticeMapper {
    List<Notice> selectAll();
    List<Notice> selectAllAdmin();
    List<Notice> selectByTitle(String title);
    Notice selectById(Integer id);
    int insert(Notice notice);
    int update(Notice notice);
    int delete(Integer id);
    int updateViewCount(Integer id);
}
