package com.example.campusnotice.service;

import com.example.campusnotice.entity.NoticeCategory;
import java.util.List;

public interface NoticeCategoryService {
    List<NoticeCategory> getAllCategories();
    NoticeCategory getCategoryById(Integer id);
    boolean addCategory(NoticeCategory category);
    boolean updateCategory(NoticeCategory category);
    boolean deleteCategory(Integer id);
}
