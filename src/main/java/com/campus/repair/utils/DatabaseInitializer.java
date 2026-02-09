package com.campus.repair.utils;

import com.campus.repair.mapper.LocationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;

/**
 * 数据库初始化工具类
 * 负责初始化基础数据，不处理表结构修复
 */
@Component
public class DatabaseInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private LocationMapper locationMapper;

    /**
     * 项目启动时初始化基础数据
     */
    @PostConstruct
    public void initDatabase() {
        logger.info("开始初始化数据库基础数据...");

        try {
            // 这里可以添加基础数据初始化逻辑
            // 比如检查默认管理员账号等

            logger.info("数据库基础数据初始化完成！");
        } catch (Exception e) {
            logger.error("初始化数据库基础数据失败", e);
        }
    }
}