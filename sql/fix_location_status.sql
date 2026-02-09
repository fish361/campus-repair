-- 修复 t_location 表缺少 status 列的问题
-- 为 t_location 表添加 status 列

ALTER TABLE t_location
ADD COLUMN status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常';

-- 更新现有记录的 status 值为 1（正常状态）
UPDATE t_location SET status = 1 WHERE status IS NULL;

-- 验证列是否添加成功
DESCRIBE t_location;