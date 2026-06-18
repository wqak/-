-- =====================================================
-- V3: 种子数据 - 导入开发环境初始数据
-- =====================================================

-- 公告分类
INSERT IGNORE INTO `notice_category` (`id`, `category_name`, `create_time`, `update_time`) VALUES
(1, '校园通知', '2026-05-20 16:10:39', '2026-05-22 08:58:03'),
(2, '校园活动', '2026-05-20 16:10:39', '2026-05-20 16:10:39'),
(3, '校园新闻', '2026-05-20 16:10:39', '2026-05-20 16:10:39'),
(5, '测试分类', '2026-05-22 08:57:56', '2026-05-22 08:57:56');

-- 用户（密码见具体记录）
INSERT IGNORE INTO `user` (`id`, `stu_no`, `name`, `password`, `status`, `role`, `create_time`, `update_time`, `avatar`) VALUES
(1,  '2024001', '张三',    '123456',                                                            1, 1, '2026-05-20 17:22:00', '2026-05-23 15:00:03', NULL),
(2,  '2024002', '李四66',  '123456',                                                            1, 0, '2026-05-20 17:22:00', '2026-05-23 15:26:08', NULL),
(3,  '2024003', '王五',    '123456',                                                            1, 0, '2026-05-20 17:22:00', '2026-05-22 12:02:32', NULL),
(4,  '2024004', '赵六',    '123456',                                                            1, 0, '2026-05-20 17:22:00', '2026-05-22 12:02:35', NULL),
(5,  '2024005', '钱七',    '123456',                                                            1, 0, '2026-05-20 17:22:00', '2026-05-22 12:02:38', NULL),
(6,  '2024006', '孙八',    '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 0, '2026-05-20 17:22:00', '2026-05-22 08:54:52', NULL),
(7,  '2024007', '周九',    '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 0, '2026-05-20 17:22:00', '2026-05-22 08:54:52', NULL),
(8,  '2024008', '吴十',    '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 0, '2026-05-20 17:22:00', '2026-05-22 08:54:52', NULL),
(29, '2024009', '测试用户',  '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 0, '2026-05-20 20:45:19', '2026-05-22 08:54:52', NULL),
(30, '2024010', '升级测试',  '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 1, '2026-05-20 20:48:29', '2026-05-22 08:54:52', NULL),
(31, '2024999', '流程测试用户', '$2a$10$kO6CgiH1Ts5HO7LHPAsgTexV0Xgnu3gHOh1BtTBNFxLBtRYTuAtjO',  1, 0, '2026-05-20 20:51:59', '2026-05-22 08:54:52', NULL),
(32, '2024777', '流程测试用户', '$2a$10$EZLh0xCnQo5XSKoVb0P1H./3mg0OTFduIQoP/MzDGmaVz5GFWnAZ.', 1, 0, '2026-05-22 08:50:34', '2026-05-22 08:50:34', NULL),
(33, '2024666', '待升级用户',  '$2a$10$/xsUlDoLbWhqsfhwOT.DJejETajMWxFP9ogP7aUcqPqyb4MkAME1e', 1, 1, '2026-05-22 08:51:13', '2026-05-22 08:51:13', NULL),
(34, '2024888', '升级测试',   '$2a$10$fHGLZnZF5xcFJABZVVZNvOUl3drn3TGs9HzKW0TCF3Q1Z.eMUl5.S',  1, 1, '2026-05-22 09:02:55', '2026-05-22 23:04:06', NULL),
(36, 'user',    '普通用户',   '$2a$10$fS4bkuKMO98sQmRGy3WPoetPfW6A.nav5R.1WUxencD05bKkL35u.', 1, 1, '2026-05-22 22:46:03', '2026-05-23 15:02:58', NULL),
(37, '88888888', '多少是',   '$2a$10$F9OeK2W7SOFGPmdV6JJvfOGwhnzpSlxMF3grTMvFEtTipv5EioXJy', 1, 0, '2026-05-23 14:12:01', '2026-05-23 14:41:27', '/uploads/ef6cb554-4e81-41c6-b7d0-1283d749c70f.jpg'),
(38, 'admin',    'Admin',    '$2a$10$S3I/Sm2U0fUnQq3G0tgFBuMZqu1odz6SgK5tb9Hq5VebsvJMUHMPS',  1, 1, '2026-05-23 15:03:22', '2026-05-23 15:03:22', NULL),
(39, 'testup',   'testup',   '$2a$10$1.CwrqhNnlErUaUx3eMaDOGpHJtdVpnya.DHESefgrxePohLQQnhe', 1, 1, '2026-05-23 15:09:18', '2026-05-23 15:09:28', NULL),
(40, 'testup2',  'testup2',  '$2a$10$8MKNR.YUazj/px8dncF6ge.ahnJyGjR5IiHjVcqHoM42GULblBOyu', 1, 1, '2026-05-23 15:18:08', '2026-05-23 15:18:08', NULL),
(41, 'testup4',  'testup4',  '$2a$10$7v.HwPCGCZ4zFEm9u5ETB.fC1R4UDRsX/lxb1SikNwPoDKpY0zcYe', 1, 0, '2026-05-23 15:18:24', '2026-05-23 15:18:24', NULL),
(42, 'test5',    'test5',    '$2a$10$mOtATeAqAfT6UxDyMU8vPOLlGoDk2SzS/EPtzAK2M/8Ns.hxRgFBK', 1, 1, '2026-05-23 15:18:38', '2026-05-23 15:18:38', NULL),
(43, 'testrole', 'testrole', '$2a$10$OEROwccu/WS2AlDAlPao1eD6TylLHCjyP2hKh9YyXxJRD4toEj2tC', 1, 1, '2026-05-23 15:22:53', '2026-05-23 15:22:53', NULL),
(44, '222222',   '母老虎',   '$2a$10$G9ZSffNt9MXs5XW.ZQ2VRuDjGtE2bEYBuV6LsUco5BWa/lirAz.Hy', 1, 1, '2026-05-23 15:23:43', '2026-05-23 15:25:45', NULL),
(45, 'cachetest', 'cachetest', '$2a$10$lVYFM8i96F8Q5q2IwYZKLOYipWlDZ5jiypkYyr6WimnxPSXE1QkDu', 1, 1, '2026-05-23 15:24:16', '2026-05-23 15:24:17', NULL);

-- 公告
INSERT IGNORE INTO `notice` (`id`, `title`, `content`, `category_id`, `publisher_id`, `is_top`, `status`, `view_count`, `create_time`, `update_time`) VALUES
(1,  '2026春季学期开学报到通知', '各位同学请于2月17日返校报到，携带学生证到对应院系完成注册。',                                1, 9, 0, 1, 654, '2026-05-20 17:22:00', '2026-05-23 15:01:09'),
(2,  '校园文化节活动征集报名',   '3月举办校园文化节，面向全体学生征集节目、作品，欢迎积极参与！',                             2, 9, 0, 1, 356, '2026-05-20 17:22:00', '2026-05-20 20:51:10'),
(3,  '我校获评省级文明校园',     '近日，学校正式荣获省级文明校园称号，感谢全体师生的付出！',                                  3, 9, 0, 1, 514, '2026-05-20 17:22:00', '2026-05-23 14:58:56'),
(4,  '寒假安全注意事项提醒',     '寒假期间注意防火、防盗、出行安全，合理安排作息时间。',                                      1, 9, 0, 1, 210, '2026-05-20 17:22:00', '2026-05-22 09:01:32'),
(5,  '图书馆春季开放时间调整',   '2月20日起，图书馆恢复正常开放时间：8:00-22:00。',                                           1, 9, 0, 1, 289, '2026-05-20 17:22:00', '2026-05-20 17:22:00'),
(7,  '校园文化节活动征集报名',   '3月举办校园文化节，面向全体学生征集节目、作品，欢迎积极参与！',                             2, 9, 0, 1, 358, '2026-05-20 17:22:40', '2026-05-22 22:38:06'),
(8,  '我校获评省级文明校园',     '近日，学校正式荣获省级文明校园称号，感谢全体师生的付出！',                                  3, 9, 0, 1, 514, '2026-05-20 17:22:40', '2026-05-22 22:35:44'),
(9,  '寒假安全注意事项提醒',     '寒假期间注意防火、防盗、出行安全，合理安排作息时间。',                                      1, 9, 0, 0, 211, '2026-05-20 17:22:40', '2026-05-23 14:39:08'),
(10, '图书馆春季开放时间调整',   '2月20日起，图书馆恢复正常开放时间：8:00-22:00。',                                           1, 9, 0, 0, 290, '2026-05-20 17:22:40', '2026-05-22 23:45:27'),
(11, '测试公告',                '这是一条测试公告内容',                                                                      1, 9, 0, 1, 2,   '2026-05-20 20:50:42', '2026-05-22 23:34:03'),
(15, '测试公告2',               '这是一条测试公告内容我i后悔IC',                                                              1, 9, 0, 1, 21,  '2026-05-22 09:01:04', '2026-05-23 14:42:02'),
(17, '开怀大笑',                '和公司打工i广佛好时光热哦i后i哈巴',                                                          5, 2, NULL, 1, 0, '2026-05-23 15:19:56', '2026-05-23 15:20:25');

-- 评论
INSERT IGNORE INTO `notice_comment` (`id`, `notice_id`, `user_id`, `content`, `is_delete`, `create_time`) VALUES
(1,  1,  1,  '收到通知，按时返校！',                                                                                                                                            0, '2026-05-20 17:22:00'),
(2,  1,  2,  '开学安排很清晰',                                                                                                                                                  0, '2026-05-20 17:22:00'),
(3,  2,  3,  '文化节太期待了，已经报名',                                                                                                                                        0, '2026-05-20 17:22:00'),
(4,  3,  4,  '恭喜学校！为学校骄傲',                                                                                                                                            0, '2026-05-20 17:22:00'),
(5,  5,  5,  '知道啦，会按时去图书馆',                                                                                                                                          0, '2026-05-20 17:22:00'),
(6,  1,  1,  '收到通知，按时返校！',                                                                                                                                            1, '2026-05-20 17:23:03'),
(7,  1,  2,  '开学安排很清晰',                                                                                                                                                  1, '2026-05-20 17:23:03'),
(8,  2,  3,  '文化节太期待了，已经报名',                                                                                                                                        0, '2026-05-20 17:23:03'),
(9,  3,  4,  '恭喜学校！为学校骄傲',                                                                                                                                            0, '2026-05-20 17:23:03'),
(10, 5,  5,  '知道啦，会按时去图书馆',                                                                                                                                          0, '2026-05-20 17:23:03'),
(11, 1,  1,  '这是一条测试评论',                                                                                                                                                0, '2026-05-20 20:51:39'),
(12, 12, 31, '流程测试评论',                                                                                                                                                    0, '2026-05-20 20:51:59'),
(13, 13, 32, '流程测试评论',                                                                                                                                                    0, '2026-05-22 08:50:34'),
(14, 14, 2,  '用户B的评论',                                                                                                                                                     0, '2026-05-22 08:55:30'),
(15, 14, 3,  '用户C的评论',                                                                                                                                                     0, '2026-05-22 08:55:30'),
(16, 1,  1,  '这是一条测试评论',                                                                                                                                                1, '2026-05-22 08:59:47'),
(17, 1,  1,  '临时评论',                                                                                                                                                        1, '2026-05-22 08:59:53'),
(18, 1,  1,  'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', 1, '2026-05-22 09:00:07'),
(19, 15, 36, 'test comment',                                                                                                                                                    0, '2026-05-23 14:46:19'),
(20, 15, 36, '这是一条中文测试评论',                                                                                                                                            0, '2026-05-23 14:46:28'),
(21, 1,  1,  '好几个i哦都塞给',                                                                                                                                                 0, '2026-05-23 14:47:34');

-- 收藏
INSERT IGNORE INTO `notice_favorite` (`id`, `notice_id`, `user_id`, `create_time`) VALUES
(14, 15, 36, '2026-05-23 14:24:28');
