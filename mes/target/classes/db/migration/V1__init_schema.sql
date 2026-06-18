-- =====================================================
-- V1: 初始数据库结构
-- =====================================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '用户编号',
  `stu_no` varchar(30) NOT NULL COMMENT '登录学号（账号）',
  `name` varchar(20) NOT NULL COMMENT '用户姓名',
  `password` varchar(100) NOT NULL COMMENT '加密登录密码',
  `status` tinyint DEFAULT 1 COMMENT '账号状态：0-禁用 1-正常',
  `role` tinyint DEFAULT 0 COMMENT '用户角色：0-普通学生 1-管理员',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '信息修改时间',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stu_no` (`stu_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 公告分类表
CREATE TABLE IF NOT EXISTS `notice_category` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类编号',
  `category_name` varchar(30) NOT NULL COMMENT '分类名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告分类表';

-- 公告表
CREATE TABLE IF NOT EXISTS `notice` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '公告编号',
  `title` varchar(100) NOT NULL COMMENT '公告标题',
  `content` text NOT NULL COMMENT '公告正文内容',
  `category_id` int NOT NULL COMMENT '关联分类ID',
  `publisher_id` int NOT NULL COMMENT '发布人用户ID',
  `is_top` tinyint DEFAULT 0 COMMENT '是否置顶：0-普通 1-置顶',
  `status` tinyint DEFAULT 1 COMMENT '公告状态：0-下架 1-上架',
  `view_count` int DEFAULT 0 COMMENT '浏览量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- 公告评论表
CREATE TABLE IF NOT EXISTS `notice_comment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '评论编号',
  `notice_id` int NOT NULL COMMENT '关联公告ID',
  `user_id` int NOT NULL COMMENT '关联用户ID',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `is_delete` tinyint DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_notice_id` (`notice_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告评论表';

-- 公告收藏表
CREATE TABLE IF NOT EXISTS `notice_favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏编号',
  `notice_id` bigint NOT NULL COMMENT '关联公告ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_notice` (`user_id`, `notice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告收藏表';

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
