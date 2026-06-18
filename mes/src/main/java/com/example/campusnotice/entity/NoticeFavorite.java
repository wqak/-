package com.example.campusnotice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 公告收藏实体类 - 对应notice_favorite表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeFavorite {
    private Long id;
    private Long noticeId;
    private Long userId;
    private LocalDateTime createTime;
}
