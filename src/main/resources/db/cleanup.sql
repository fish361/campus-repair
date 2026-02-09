-- 清理数据库表结构的临时脚本
-- 删除可能存在的重复字段和约束

-- 检查并删除重复的约束
SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.table_constraints
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND constraint_name = 'uk_department') > 0,
  'ALTER TABLE `t_user` DROP INDEX `uk_department`',
  'SELECT "uk_department 约束不存在"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.table_constraints
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND constraint_name = 'uk_skills') > 0,
  'ALTER TABLE `t_user` DROP INDEX `uk_skills`',
  'SELECT "uk_skills 约束不存在"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.table_constraints
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND constraint_name = 'uk_work_area') > 0,
  'ALTER TABLE `t_user` DROP INDEX `uk_work_area`',
  'SELECT "uk_work_area 约束不存在"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并删除重复的字段（如果存在）
SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND column_name = 'department') > 1,
  'ALTER TABLE `t_user` DROP COLUMN `department`',
  'SELECT "department 字段不重复"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND column_name = 'skills') > 1,
  'ALTER TABLE `t_user` DROP COLUMN `skills`',
  'SELECT "skills 字段不重复"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND column_name = 'work_area') > 1,
  'ALTER TABLE `t_user` DROP COLUMN `work_area`',
  'SELECT "work_area 字段不重复"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 't_user' AND column_name = 'update_time') > 1,
  'ALTER TABLE `t_user` DROP COLUMN `update_time`',
  'SELECT "update_time 字段不重复"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查故障类型表的 type_code 字段
SET @sql = (SELECT IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE() AND table_name = 't_fault_type' AND column_name = 'type_code') = 0,
  'ALTER TABLE `t_fault_type` ADD COLUMN `type_code` VARCHAR(50) COMMENT ''故障类型编码'' AFTER `type_name`',
  'SELECT "type_code 字段已存在"')
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '清理完成';