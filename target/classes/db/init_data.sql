-- ====================================
-- 校园报修系统 - 初始化数据脚本
-- ====================================

-- 插入用户数据（管理员账号）
INSERT INTO `t_user` (`username`, `password`, `nickname`, `phone`, `email`, `role`, `status`) VALUES
('admin', '21232f297a57a5a743894a0e4a801fc3', '系统管理员', '13800138000', 'admin@campus.com', 'ADMIN', 1),
('repair001', '6b349a4a52e52df8b3687cb99cb1a869', '张师傅', '13900139001', 'repairman1@campus.com', 'REPAIRMAN', 1),
('student001', '25d55ad283aa400af464c76d713c07ad', '张三', '13700137001', 'zhangsan@student.com', 'STUDENT', 1),
('teacher001', '486ea46224d1bb4fb680f34f7c9ad96a', '李老师', '13600136001', 'lishi@campus.com', 'TEACHER', 1);

-- 插入楼宇信息数据
INSERT INTO `t_location` (`building_name`, `building_code`, `address`, `manager`, `manager_phone`, `status`) VALUES
('教学楼A', 'BUILDING_A', '学院路123号', '王主任', '13500135001', 1),
('教学楼B', 'BUILDING_B', '学院路125号', '李主任', '13500135002', 1),
('实验楼C', 'BUILDING_C', '学院路127号', '张主任', '13500135003', 1),
('图书馆', 'BUILDING_LIBRARY', '学院路129号', '刘馆长', '13500135004', 1),
('学生宿舍1号楼', 'BUILDING_DORM_1', '学院路131号', '陈主任', '13500135005', 1),
('学生宿舍2号楼', 'BUILDING_DORM_2', '学院路133号', '刘主任', '13500135006', 1),
('办公楼', 'BUILDING_OFFICE', '学院路135号', '赵主任', '13500135007', 1),
('食堂', 'BUILDING_CAFETERIA', '学院路137号', '孙主任', '13500135008', 1);

-- 插入故障类型数据
INSERT INTO `t_fault_type` (`type_name`, `type_code`, `description`, `sort_order`) VALUES
('水电问题', 'ELECTRICITY_WATER', '电灯、插座、水龙头、水管等水电设施故障', 1),
('门窗维修', 'DOOR_WINDOW', '门锁、门框、窗户等门窗设施故障', 2),
('家具损坏', 'FURNITURE', '课桌椅、床铺、柜子等家具损坏', 3),
('空调设备', 'AIR_CONDITIONER', '空调不制冷、噪音大、漏水等故障', 4),
('网络故障', 'NETWORK', '网络不通、WiFi信号弱、网线接口等问题', 5),
('电梯故障', 'ELEVATOR', '电梯停运、故障、困人等紧急情况', 6),
('消防设施', 'FIRE_SAFETY', '灭火器、消防栓、报警器等消防设备问题', 7),
('其他', 'OTHER', '其他不属于以上类别的故障问题', 99);

-- 插入示例报修数据（模拟真实业务场景）
INSERT INTO `t_repair_order` (`order_no`, `user_id`, `user_name`, `user_phone`, `location_id`, `location_detail`, `fault_type_id`, `fault_description`, `status`, `submit_time`) VALUES
('XR20250126001', 4, '张三', '13700137001', 1, '302教室', 1, '教室后排的3号插座无法正常供电，电脑无法充电', 'COMPLETED', '2025-01-24 10:30:00'),
('XR20250126002', 4, '张三', '13700137001', 8, '食堂3楼', 7, '3楼西侧的灭火器即将过期，需要检查更换', 'COMPLETED', '2025-01-24 14:20:00'),
('XR20250126003', 5, '李老师', '13600136001', 2, '205办公室', 4, '办公室空调制冷效果差，噪音较大，影响办公', 'PROCESSING', '2025-01-25 09:15:00'),
('XR20250126004', 4, '张三', '13700137001', 3, '计算机机房1', 5, '机房10号电脑无法连接网络，端口灯不亮', 'COMPLETED', '2025-01-25 15:45:00'),
('XR20250126005', 4, '张三', '13700137001', 5, '301宿舍', 2, '宿舍房门锁芯损坏，钥匙插拔困难，无法正常开门', 'PENDING', '2025-01-26 08:00:00'),
('XR20250126006', 4, '张三', '13700137001', 6, '202宿舍', 3, '书桌中间抽屉拉手脱落，抽屉无法正常使用', 'PENDING', '2025-01-26 09:30:00'),
('XR20250126007', 5, '李老师', '13600136001', 1, '101教室', 6, '电梯运行时剧烈晃动，存在安全隐患', 'PROCESSING', '2025-01-26 10:00:00'),
('XR20250126008', 4, '张三', '13700137001', 7, '301办公室', 1, '打印机旁边的电源插座冒火花，存在安全风险', 'PENDING', '2025-01-26 11:00:00');

-- 已完成的报修记录补充维修信息
UPDATE `t_repair_order` SET
    `repairman_id` = 2,
    `repairman_name` = '张师傅',
    `repair_content` = '更换后排3号插座插座面板，检查线路正常，维修完成',
    `repair_time` = '2025-01-24 15:00:00',
    `confirm_time` = '2025-01-24 16:30:00'
WHERE `order_no` = 'XR20250126001';

UPDATE `t_repair_order` SET
    `repairman_id` = 2,
    `repairman_name` = '张师傅',
    `repair_content` = '检查灭火器状态正常，标签日期2026年1月更换，无需更换',
    `repair_time` = '2025-01-24 16:00:00',
    `confirm_time` = '2025-01-24 17:00:00'
WHERE `order_no` = 'XR20250126002';

UPDATE `t_repair_order` SET
    `repairman_id` = 2,
    `repairman_name` = '张师傅',
    `repair_content` = '清洗空调滤网，添加制冷剂，测试制冷效果恢复正常',
    `repair_time` = '2025-01-25 14:00:00'
WHERE `order_no` = 'XR20250126003';

UPDATE `t_repair_order` SET
    `repairman_id` = 2,
    `repairman_name` = '张师傅',
    `repair_content` = '更换网线，端口修复，网络连接恢复正常',
    `repair_time` = '2025-01-25 17:00:00',
    `confirm_time` = '2025-01-25 18:00:00'
WHERE `order_no` = 'XR20250126004';

-- 生成一个维修中的记录补充维修信息
UPDATE `t_repair_order` SET
    `repairman_id` = 2,
    `repairman_name` = '张师傅',
    `repair_content` = '已接单，正在准备维修工具，预计1小时内到达现场',
    `repair_time` = '2025-01-26 11:30:00'
WHERE `order_no` = 'XR20250126007';
