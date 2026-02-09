package com.campus.repair.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.repair.entity.FaultType;
import com.campus.repair.mapper.FaultTypeMapper;
import com.campus.repair.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 数据库表结构自动修复工具
 * 自动检查和修复缺失的字段和表
 */
@Component
@Slf4j
public class DatabaseSchemaFixer {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FaultTypeMapper faultTypeMapper;

    @PostConstruct
    public void fixDatabaseSchema() {
        log.info("开始自动修复数据库表结构...");

        try {
            // 修复用户表字段
            fixUserTable();

            // 修复故障类型表
            fixFaultTypeTable();

            log.info("数据库表结构自动修复完成！");
        } catch (Exception e) {
            log.error("自动修复数据库表结构失败", e);
        }
    }

    /**
     * 修复用户表结构
     */
    private void fixUserTable() {
        log.info("检查并修复用户表字段...");

        try {
            // 检查并添加用户表字段
            checkAndAddColumn("department", "VARCHAR(100)", "所属部门（维修人员专用）");
            checkAndAddColumn("skills", "TEXT", "专业技能（维修人员专用，存储技能列表，多行文本）");
            checkAndAddColumn("work_area", "TEXT", "负责区域（维修人员专用，多行文本）");
            checkAndAddColumn("update_time", "DATETIME", "更新时间 DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP");

            log.info("用户表字段修复完成");
        } catch (Exception e) {
            log.error("修复用户表失败", e);
        }
    }

    /**
     * 修复故障类型表结构
     */
    private void fixFaultTypeTable() {
        log.info("检查并修复故障类型表...");

        try {
            // 检查 type_code 字段是否存在
            if (!columnExists("t_fault_type", "type_code")) {
                log.info("添加 type_code 字段到故障类型表");

                // 添加字段
                String alterSql = "ALTER TABLE `t_fault_type` ADD COLUMN `type_code` VARCHAR(50) COMMENT '故障类型编码' AFTER `type_name`";
                userMapper.executeSql(alterSql);

                // 更新现有记录的 type_code
                updateFaultTypeCodes();

                // 添加唯一约束
                String uniqueConstraintSql = "ALTER TABLE `t_fault_type` ADD UNIQUE KEY `uk_type_code` (`type_code`)";
                try {
                    userMapper.executeSql(uniqueConstraintSql);
                } catch (Exception e) {
                    log.warn("添加唯一约束失败（可能已存在）: {}", e.getMessage());
                }
            }

            log.info("故障类型表修复完成");
        } catch (Exception e) {
            log.error("修复故障类型表失败", e);
        }
    }

    /**
     * 检查字段是否存在，如果不存在则添加
     */
    private void checkAndAddColumn(String columnName, String columnType, String comment) {
        if (!columnExists("t_user", columnName)) {
            log.info("添加字段: {}", columnName);

            String alterSql;
            if ("update_time".equals(columnName)) {
                alterSql = String.format("ALTER TABLE `t_user` ADD COLUMN `%s` %s COMMENT '%s'",
                    columnName, columnType, comment);
            } else {
                // 对于普通字段，添加到 email 字段后面
                alterSql = String.format("ALTER TABLE `t_user` ADD COLUMN `%s` %s COMMENT '%s' AFTER `email`",
                    columnName, columnType, comment);
            }

            try {
                userMapper.executeSql(alterSql);
                log.info("添加字段成功: {}", columnName);
            } catch (Exception e) {
                log.warn("添加字段失败（可能已存在）: {} - {}", columnName, e.getMessage());
            }
        } else {
            log.info("字段已存在: {}", columnName);
        }
    }

    /**
     * 检查表字段是否存在
     */
    private boolean columnExists(String tableName, String columnName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.columns " +
                "WHERE table_schema = DATABASE() " +
                "AND table_name = '" + tableName + "' " +
                "AND column_name = '" + columnName + "'";

            Integer count = userMapper.checkColumnExists(sql);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查字段是否存在失败: {} - {}", columnName, e.getMessage());
            return false;
        }
    }

    /**
     * 更新故障类型表的 type_code 字段
     */
    private void updateFaultTypeCodes() {
        try {
            // 查询所有没有 type_code 的记录
            QueryWrapper<FaultType> queryWrapper = new QueryWrapper<>();
            queryWrapper.isNull("type_code");
            List<FaultType> faultTypes = faultTypeMapper.selectList(queryWrapper);

            if (!faultTypes.isEmpty()) {
                log.info("正在更新 {} 条故障类型的 type_code", faultTypes.size());

                for (FaultType faultType : faultTypes) {
                    // 根据 type_name 生成 type_code
                    String typeCode = generateTypeCode(faultType.getTypeName());

                    faultType.setTypeCode(typeCode);
                    faultTypeMapper.updateById(faultType);
                }

                log.info("故障类型 type_code 更新完成");
            }
        } catch (Exception e) {
            log.error("更新故障类型 type_code 失败", e);
        }
    }

    /**
     * 根据 type_name 生成 type_code
     */
    private String generateTypeCode(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            return "OTHER_TYPE";
        }

        // 将中文转换为拼音，这里使用简单的替换
        String code = typeName
            .replace("水电", "ELECTRICITY_WATER")
            .replace("电", "ELECTRICITY")
            .replace("水", "WATER")
            .replace("门窗", "DOOR_WINDOW")
            .replace("门", "DOOR")
            .replace("窗", "WINDOW")
            .replace("家具", "FURNITURE")
            .replace("空调", "AIR_CONDITIONER")
            .replace("网络", "NETWORK")
            .replace("电梯", "ELEVATOR")
            .replace("消防", "FIRE_SAFETY")
            .replace("其他", "OTHER")
            .replace(" ", "_");

        // 移除特殊字符，转换为大写
        code = code.replaceAll("[^a-zA-Z0-9_]", "_").toUpperCase();

        // 确保以 _TYPE 结尾
        if (!code.endsWith("_TYPE")) {
            code += "_TYPE";
        }

        return code;
    }
}