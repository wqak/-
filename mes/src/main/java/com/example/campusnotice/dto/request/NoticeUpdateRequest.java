package com.example.campusnotice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 公告更新请求 DTO
 */
public class NoticeUpdateRequest {

    @NotNull(message = "公告ID不能为空")
    private Integer id;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "公告标题不超过100个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 10000, message = "公告内容长度不能超过10000个字符")
    private String content;

    @NotNull(message = "分类不能为空")
    private Integer categoryId;

    private String status;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
