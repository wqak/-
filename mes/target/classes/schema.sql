-- 用户通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '接收通知的用户ID',
  `type` varchar(20) NOT NULL DEFAULT 'system' COMMENT '通知类型：system/notice/comment/remind',
  `title` varchar(200) NOT NULL COMMENT '通知标题',
  `content` varchar(1000) DEFAULT NULL COMMENT '通知内容',
  `related_id` int DEFAULT NULL COMMENT '关联ID（公告ID/评论ID）',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读 0未读 1已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_read` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户通知表';

-- 评论回复功能：为 notice_comment 表添加 parent_id 列（已存在则忽略错误）
ALTER TABLE `notice_comment`
ADD COLUMN `parent_id` int DEFAULT NULL COMMENT '父评论ID' AFTER `content`,
ADD INDEX `idx_parent_id` (`parent_id`);
