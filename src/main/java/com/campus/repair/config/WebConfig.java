package com.campus.repair.config;

import com.campus.repair.interceptor.LoginInterceptor;
import com.campus.repair.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 配置拦截器、静态资源等
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录拦截器
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")  // 拦截所有路径
                .excludePathPatterns(
                        "/login",
                        "/register",
                        "/register-success",
                        "/logout",
                        "/check-username",
                        "/static/**",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                );

        // 权限拦截器
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns(
                        "/repair/**",
                        "/admin/**",
                        "/user/**"
                )
                .excludePathPatterns(
                        "/repair/submit",
                        "/repair/my-repairs/**",
                        "/repair/detail/**",
                        "/user/info",
                        "/user/update"
                );
    }
}