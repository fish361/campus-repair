-- ====================================
-- 修复报修单表缺失字段
-- 用于修复 t_repair_order 表缺少 repair_result 和 notes 字段的问题
-- ====================================

USE campus_repair;

-- 添加 repair_result 字段
ALTER TABLE `t_repair_order` ADD COLUMN IF NOT EXISTS `repair_result` VARCHAR(20) COMMENT '处理结果：SUCCESS-维修成功，PARTIAL-部分解决，NEED_PARTS-需要零件，REPAIRED-已修复' AFTER `repair_content`;

-- 添加 notes 字段
ALTER TABLE `t_repair_order` ADD COLUMN IF NOT EXISTS `notes` VARCHAR(500) COMMENT '备注说明' AFTER `repair_result`;

-- 验证字段是否添加成功
SELECT
    COLUMN_NAME,
    DATA_TYPE,
    COLUMN_COMMENT
FROM
    INFORMATION_SCHEMA.COLUMNS
WHERE
    TABLE_SCHEMA = 'campus_repair'
    AND TABLE_NAME = 't_repair_order'
ORDER BY
    ORDINAL_POSITION;
