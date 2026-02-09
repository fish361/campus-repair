-- 添加 type_code 字段到 t_fault_type 表
ALTER TABLE t_fault_type ADD COLUMN type_code VARCHAR(50) COMMENT '故障类型编码' AFTER type_name;

-- 更新现有记录的 type_code
UPDATE t_fault_type SET type_code = 'ELECTRICITY_WATER' WHERE type_code IS NULL AND type_name = '水电问题';
UPDATE t_fault_type SET type_code = 'DOOR_WINDOW' WHERE type_code IS NULL AND type_name = '门窗维修';
UPDATE t_fault_type SET type_code = 'FURNITURE' WHERE type_code IS NULL AND type_name = '家具损坏';
UPDATE t_fault_type SET type_code = 'AIR_CONDITIONER' WHERE type_code IS NULL AND type_name = '空调设备';
UPDATE t_fault_type SET type_code = 'NETWORK' WHERE type_code IS NULL AND type_name = '网络故障';
UPDATE t_fault_type SET type_code = 'ELEVATOR' WHERE type_code IS NULL AND type_name = '电梯故障';
UPDATE t_fault_type SET type_code = 'FIRE_SAFETY' WHERE type_code IS NULL AND type_name = '消防设施';
UPDATE t_fault_type SET type_code = 'OTHER' WHERE type_code IS NULL AND type_name = '其他';

-- 设置 type_code 字段为 NOT NULL
ALTER TABLE t_fault_type MODIFY COLUMN type_code VARCHAR(50) NOT NULL;

-- 添加唯一约束
ALTER TABLE t_fault_type ADD UNIQUE KEY uk_type_code (type_code);