package com.example.campusnotice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 评论创建请求 DTO
 */
public class CommentCreateRequest {

    @NotNull(message = "公告ID不能为空")
    private Integer noticeId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不超过500个字符")
    private String content;

    private Integer parentId;

    public Integer getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(Integer noticeId) {
        this.noticeId = noticeId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }
}
