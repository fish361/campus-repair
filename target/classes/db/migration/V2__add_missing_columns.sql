-- ====================================
-- 数据库迁移 V2：添加缺失的报修单字段
-- 修复 t_repair_order 表缺少 repair_result 和 notes 字段的问题
-- ====================================

-- 添加 repair_result 字段
ALTER TABLE `t_repair_order` ADD COLUMN IF NOT EXISTS `repair_result` VARCHAR(20) COMMENT '处理结果：SUCCESS-维修成功，PARTIAL-部分解决，NEED_PARTS-需要零件，REPAIRED-已修复' AFTER `repair_content`;

-- 添加 notes 字段
ALTER TABLE `t_repair_order` ADD COLUMN IF NOT EXISTS `notes` VARCHAR(500) COMMENT '备注说明' AFTER `repair_result`;
