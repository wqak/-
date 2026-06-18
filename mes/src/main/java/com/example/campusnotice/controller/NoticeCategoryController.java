package com.example.campusnotice.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.example.campusnotice.entity.NoticeCategory;
import com.example.campusnotice.service.NoticeCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("${api.prefix}/category")
public class NoticeCategoryController {

    private static final Logger log = LoggerFactory.getLogger(NoticeCategoryController.class);

    private final NoticeCategoryService categoryService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public NoticeCategoryController(NoticeCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public Result<List<NoticeCategory>> getAllCategories() {
        try {
            String cacheKey = "category:list";
            String cachedList = redisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(cachedList)) {
                List<NoticeCategory> categories = JSON.parseArray(cachedList, NoticeCategory.class);
                return Result.success(categories);
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
        }

        List<NoticeCategory> categories = categoryService.getAllCategories();
        try {
            redisTemplate.opsForValue().set("category:list", JSON.toJSONString(categories), 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis不可用，跳过缓存写入: {}", e.getMessage());
        }
        return Result.success(categories);
    }

    @PostMapping("/add")
    public Result<Void> addCategory(@Validated @RequestBody NoticeCategory category) {
        boolean success = categoryService.addCategory(category);
        if (success) {
            try {
                redisTemplate.delete("category:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("添加成功");
        }
        return Result.error(ErrorCode.INTERNAL_ERROR, "添加失败");
    }

    @PutMapping("/update")
    public Result<Void> updateCategory(@Validated @RequestBody NoticeCategory category) {
        boolean success = categoryService.updateCategory(category);
        if (success) {
            try {
                redisTemplate.delete("category:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("修改成功");
        }
        return Result.error(ErrorCode.CATEGORY_NOT_FOUND);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        boolean success = categoryService.deleteCategory(id);
        if (success) {
            try {
                redisTemplate.delete("category:list");
            } catch (Exception e) {
                log.warn("Redis不可用: {}", e.getMessage());
            }
            return Result.successMessage("删除成功");
        }
        return Result.error(ErrorCode.CATEGORY_HAS_NOTICES);
    }
}
