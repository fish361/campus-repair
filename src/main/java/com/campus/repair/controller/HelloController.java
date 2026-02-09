package com.campus.repair.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 *
 * @RestController：相当于 @Controller + @ResponseBody 的组合
 * - 这个注解会把方法的返回值直接转换成 JSON 字符串返回
 * - 适合写 API 接口（返回数据而不是页面）
 */
@RestController
public class HelloController {

    /**
     * 测试接口
     * 访问地址：http://localhost:8080/hello
     * 返回：校园报修系统启动成功！
     */
    @GetMapping("/hello")
    public String hello() {
        return "校园报修系统启动成功！";
    }
}