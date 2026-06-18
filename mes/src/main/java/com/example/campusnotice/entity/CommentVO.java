package com.example.campusnotice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Integer id;
    private Integer noticeId;
    private Integer userId;
    private String content;
    private Integer isDelete;
    private LocalDateTime createTime;
    private String userName;
    private String userStuNo;
    private String avatar;

    private String noticeTitle;
    private String categoryName;
}
