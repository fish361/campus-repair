-- ====================================
-- 校园报修系统 - 数据库建表脚本 (最终交付版)
-- ====================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
                          `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                          `username` VARCHAR(50) NOT NULL COMMENT '用户名（学号/工号）',
                          `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
                          `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
                          `phone` VARCHAR(20) COMMENT '联系电话',
                          `email` VARCHAR(100) COMMENT '邮箱',
                          `role` VARCHAR(20) NOT NULL COMMENT '角色：STUDENT-学生，TEACHER-教职工，REPAIRMAN-维修人员，ADMIN-管理员',
                          `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 楼宇信息表
-- ----------------------------
DROP TABLE IF EXISTS `t_location`;
CREATE TABLE `t_location` (
                              `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                              `building_name` VARCHAR(100) NOT NULL COMMENT '楼宇名称',
                              `building_code` VARCHAR(20) NOT NULL COMMENT '楼宇编码',
                              `address` VARCHAR(200) COMMENT '详细地址',
                              `manager` VARCHAR(50) COMMENT '负责人',
                              `manager_phone` VARCHAR(20) COMMENT '负责人电话',
                              `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
                              `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `uk_building_code` (`building_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼宇信息表';

-- ----------------------------
-- 3. 故障类型表
-- ----------------------------
DROP TABLE IF EXISTS `t_fault_type`;
CREATE TABLE `t_fault_type` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                `type_name` VARCHAR(50) NOT NULL COMMENT '故障类型名称',
                                `type_code` VARCHAR(20) NOT NULL COMMENT '类型编码',
                                `description` VARCHAR(200) COMMENT '类型描述',
                                `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
                                `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
                                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='故障类型表';

-- ----------------------------
-- 4. 报修单表 (核心修改部分)
-- ----------------------------
DROP TABLE IF EXISTS `t_repair_order`;
CREATE TABLE `t_repair_order` (
                                  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `order_no` VARCHAR(50) NOT NULL COMMENT '报修单号',
                                  `user_id` BIGINT NOT NULL COMMENT '提交人ID',
                                  `user_name` VARCHAR(50) NOT NULL COMMENT '提交人姓名',
                                  `user_phone` VARCHAR(20) NOT NULL COMMENT '提交人电话',
                                  `location_id` BIGINT NOT NULL COMMENT '楼宇ID',
                                  `location_detail` VARCHAR(200) NOT NULL COMMENT '具体位置（如：302教室）',
                                  `fault_type_id` BIGINT NOT NULL COMMENT '故障类型ID',
                                  `fault_description` TEXT NOT NULL COMMENT '故障描述',
                                  `fault_images` VARCHAR(1000) COMMENT '故障图片（多个图片用逗号分隔，扩容至1000防止溢出）',
                                  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
                                  `repairman_id` BIGINT COMMENT '维修人员ID',
                                  `repairman_name` VARCHAR(50) COMMENT '维修人员姓名',
                                  `repair_content` TEXT COMMENT '维修内容',

    -- 【关键修改】扩容 repair_result，防止中文描述导致报错
                                  `repair_result` VARCHAR(255) COMMENT '处理结果',
                                  `notes` VARCHAR(500) COMMENT '备注说明',

                                  `repair_time` DATETIME COMMENT '维修完成时间',
                                  `confirm_time` DATETIME COMMENT '确认时间',
                                  `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
                                  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  UNIQUE KEY `uk_order_no` (`order_no`),
                                  KEY `idx_user_id` (`user_id`),
                                  KEY `idx_status` (`status`),
                                  KEY `idx_submit_time` (`submit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修单表';

-- ----------------------------
-- 5. 外键约束
-- ----------------------------
-- 注意：如果是在 Docker 或特殊环境中，有时候外键会引发导入顺序问题
-- 但作为作业，保留外键能体现数据一致性设计
ALTER TABLE `t_repair_order` ADD CONSTRAINT `fk_repair_user` FOREIGN KEY (`user_id`) REFERENCES `t_user`(`id`);
ALTER TABLE `t_repair_order` ADD CONSTRAINT `fk_repair_location` FOREIGN KEY (`location_id`) REFERENCES `t_location`(`id`);
ALTER TABLE `t_repair_order` ADD CONSTRAINT `fk_repair_fault_type` FOREIGN KEY (`fault_type_id`) REFERENCES `t_fault_type`(`id`);
ALTER TABLE `t_repair_order` ADD CONSTRAINT `fk_repair_repairman` FOREIGN KEY (`repairman_id`) REFERENCES `t_user`(`id`);

SET FOREIGN_KEY_CHECKS = 1;