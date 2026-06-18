package com.example.campusnotice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeComment {
    private Integer id;

    @NotNull(message = "公告ID不能为空")
    private Integer noticeId;

    // userId由后端从token中提取，客户端无需传
    private Integer userId;

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 500, message = "评论内容长度1-500位")
    private String content;

    // 父评论ID：回复评论时使用
    private Integer parentId;

    private Integer isDelete;
    private LocalDateTime createTime;

    // 扩展字段：用户信息
    private String userName;
    private String userStuNo;
    private String avatar;

    // 扩展字段：被回复的用户名（用于展示"回复 @xxx"）
    private String replyToUserName;

    // 子评论列表（前端嵌套展示用）
    private List<NoticeComment> replies;
}
