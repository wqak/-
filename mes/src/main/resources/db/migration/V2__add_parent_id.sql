-- =====================================================
-- V2: 评论回复功能 - 为 notice_comment 表添加 parent_id 列
-- =====================================================

SET @stmt = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'notice_comment' AND COLUMN_NAME = 'parent_id'),
  'SELECT 1',
  'ALTER TABLE `notice_comment`
   ADD COLUMN `parent_id` int DEFAULT NULL COMMENT \'父评论ID\' AFTER `content`,
   ADD INDEX `idx_parent_id` (`parent_id`)'
));
PREPARE stmt FROM @stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
