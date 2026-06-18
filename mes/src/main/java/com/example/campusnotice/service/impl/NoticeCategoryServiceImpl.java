package com.example.campusnotice.service.impl;

import cn.hutool.core.util.StrUtil;
import com.example.campusnotice.entity.NoticeCategory;
import com.example.campusnotice.mapper.NoticeCategoryMapper;
import com.example.campusnotice.service.NoticeCategoryService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeCategoryServiceImpl implements NoticeCategoryService {

    private final NoticeCategoryMapper categoryMapper;

    public NoticeCategoryServiceImpl(NoticeCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<NoticeCategory> getAllCategories() {
        return categoryMapper.selectAll();
    }

    @Override
    public NoticeCategory getCategoryById(Integer id) {
        if (id == null) {
            return null;
        }
        return categoryMapper.selectById(id);
    }

    @Override
    public boolean addCategory(NoticeCategory category) {
        if (category == null || StrUtil.isBlank(category.getCategoryName())) {
            return false;
        }
        try {
            return categoryMapper.insert(category) > 0;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    @Override
    public boolean updateCategory(NoticeCategory category) {
        if (category == null || category.getId() == null || StrUtil.isBlank(category.getCategoryName())) {
            return false;
        }
        return categoryMapper.update(category) > 0;
    }

    @Override
    public boolean deleteCategory(Integer id) {
        if (id == null) {
            return false;
        }
        return categoryMapper.delete(id) > 0;
    }
}
