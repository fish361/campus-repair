-- ====================================
-- 为 t_user 表添加维修人员专用字段
-- ====================================

-- 1. 添加 department 字段
ALTER TABLE `t_user` ADD COLUMN `department` VARCHAR(100) COMMENT '所属部门（维修人员专用）' AFTER `email`;

-- 2. 添加 skills 字段
ALTER TABLE `t_user` ADD COLUMN `skills` TEXT COMMENT '专业技能（维修人员专用，存储技能列表，多行文本）' AFTER `department`;

-- 3. 添加 workArea 字段
ALTER TABLE `t_user` ADD COLUMN `work_area` TEXT COMMENT '负责区域（维修人员专用，多行文本）' AFTER `skills`;

-- 4. 添加 update_time 字段（如果不存在）
ALTER TABLE `t_user` ADD COLUMN `update_time` DATETIME COMMENT '更新时间' DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER `create_time`;

-- 5. 验证字段是否添加成功
SELECT
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_COMMENT,
    ORDINAL_POSITION
FROM
    INFORMATION_SCHEMA.COLUMNS
WHERE
    TABLE_SCHEMA = 'campus_repair'  -- 如果数据库名不是 campus_repair，请修改为实际数据库名
    AND TABLE_NAME = 't_user'
    AND COLUMN_NAME IN ('department', 'skills', 'work_area', 'update_time')
ORDER BY
    ORDINAL_POSITION;

-- 显示添加成功的字段
SELECT
    '字段修复完成！已添加 department、skills、work_area 和 update_time 字段' as message;