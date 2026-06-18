package com.example.campusnotice.mapper;

import com.example.campusnotice.entity.NoticeCategory;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoticeCategoryMapper {
    List<NoticeCategory> selectAll();
    NoticeCategory selectById(Integer id);
    int insert(NoticeCategory category);
    int update(NoticeCategory category);
    int delete(Integer id);
}
