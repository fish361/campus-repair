-- ====================================
-- 手动修复报修单表缺失字段的 SQL 语句
-- ====================================

-- 注意：请在 MySQL 客户端（如 Navicat、MySQL Workbench、DBeaver 等）中执行以下语句

-- 1. 添加 repair_result 字段
ALTER TABLE `t_repair_order` ADD COLUMN `repair_result` VARCHAR(20) COMMENT '处理结果：SUCCESS-维修成功，PARTIAL-部分解决，NEED_PARTS-需要零件，REPAIRED-已修复' AFTER `repair_content`;

-- 2. 添加 notes 字段
ALTER TABLE `t_repair_order` ADD COLUMN `notes` VARCHAR(500) COMMENT '备注说明' AFTER `repair_result`;

-- 3. 验证字段是否添加成功
SELECT
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_COMMENT,
    ORDINAL_POSITION
FROM
    INFORMATION_SCHEMA.COLUMNS
WHERE
    TABLE_SCHEMA = 'campus_repair'  -- 如果数据库名不是 campus_repair，请修改为实际数据库名
    AND TABLE_NAME = 't_repair_order'
    AND COLUMN_NAME IN ('repair_result', 'notes')
ORDER BY
    ORDINAL_POSITION;

-- 显示添加成功的字段
SELECT
    '字段修复完成！已添加 repair_result 和 notes 字段' as message;