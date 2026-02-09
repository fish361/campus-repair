package com.campus.repair.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * 数据库自动修复工具
 * 启动时自动检查并补充缺失字段
 */
@Component
public class SchemaAutoFixer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SchemaAutoFixer.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) {
        log.info(">>>>>> [自动修复] 开始检查数据库表结构...");

        try (Connection conn = dataSource.getConnection()) {
            // 1. 打印当前连接的数据库信息 (帮你确认有没有连错库)
            log.info(">>>>>> [自动修复] 当前连接数据库: {}", conn.getMetaData().getURL());

            // 2. 检查 repair_result 字段
            if (!checkColumnExists(conn, "t_repair_order", "repair_result")) {
                log.warn(">>>>>> [自动修复] 发现缺失 'repair_result' 字段，正在添加...");
                jdbcTemplate.execute("ALTER TABLE t_repair_order ADD COLUMN repair_result VARCHAR(255) DEFAULT NULL COMMENT '维修结果'");
                log.info(">>>>>> [自动修复] 'repair_result' 添加成功！");
            } else {
                log.info(">>>>>> [自动修复] 'repair_result' 字段已存在，无需操作。");
            }

            // 3. 检查 notes 字段
            if (!checkColumnExists(conn, "t_repair_order", "notes")) {
                log.warn(">>>>>> [自动修复] 发现缺失 'notes' 字段，正在添加...");
                jdbcTemplate.execute("ALTER TABLE t_repair_order ADD COLUMN notes VARCHAR(500) DEFAULT NULL COMMENT '备注说明'");
                log.info(">>>>>> [自动修复] 'notes' 添加成功！");
            } else {
                log.info(">>>>>> [自动修复] 'notes' 字段已存在，无需操作。");
            }

        } catch (Exception e) {
            log.error(">>>>>> [自动修复] 执行失败: ", e);
        }
    }

    // 检查字段是否存在的辅助方法
    private boolean checkColumnExists(Connection conn, String tableName, String columnName) throws Exception {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, tableName, columnName)) {
            return rs.next();
        }
    }
}