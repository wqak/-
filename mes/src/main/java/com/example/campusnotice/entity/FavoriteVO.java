package com.example.campusnotice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FavoriteVO {
    private Long id;
    private Long noticeId;
    private Long userId;
    private LocalDateTime createTime;       // 收藏时间

    private String noticeTitle;            // 公告标题
    private String noticeContent;          // 公告内容
    private String categoryName;           // 分类名称
    private LocalDateTime noticeCreateTime; // 公告发布时间
    private Integer viewCount;             // 阅读数
    private Boolean isTop;                 // 是否置顶
}
