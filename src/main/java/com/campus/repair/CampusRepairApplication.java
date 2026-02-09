package com.campus.repair;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 校园报修系统启动类
 *
 * @SpringBootApplication：Spring Boot 的核心注解
 * @MapperScan：扫描 Mapper 接口（这一行非常重要，千万不能丢！）
 */
@SpringBootApplication
@MapperScan("com.campus.repair.mapper")
public class CampusRepairApplication
{
    // 定义日志记录器
    private static final Logger log = LoggerFactory.getLogger(CampusRepairApplication.class);

    public static void main(String[] args)
    {
        // 启动 Spring Boot 应用，并获取上下文对象
        ConfigurableApplicationContext application = SpringApplication.run(CampusRepairApplication.class, args);


        try
        {
            Environment env = application.getEnvironment();
            String ip = InetAddress.getLocalHost().getHostAddress();
            String port = env.getProperty("server.port");

            // 获取项目路径，如果没有配置则为空字符串
            String path = env.getProperty("server.servlet.context-path");
            if (!StringUtils.hasText(path))
            {
                path = "";
            }

            log.info("\n----------------------------------------------------------\n\t" +
                    "🎉 校园报修系统启动成功!!!🎉\n\t" +
                    "----------------------------------------------------------\n\t" +
                    "👉 本地访问: \thttp://localhost:" + port + path + "/login(优先使用这个)\n\t" +
                    "👉 局域网访问: \thttp://" + ip + ":" + port + path + "/login\n\t" +
                    "----------------------------------------------------------");
        }
        catch (UnknownHostException e)
        {
            e.printStackTrace();
        }
    }
}