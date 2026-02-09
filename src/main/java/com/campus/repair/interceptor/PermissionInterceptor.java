package com.campus.repair.interceptor;

import com.campus.repair.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;

/**
 * 权限拦截器
 * 根据用户角色控制访问权限
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    // 不需要登录的路径
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
        "/",
        "/login",
        "/register",
        "/register-success",
        "/static/**",
        "/css/**",
        "/js/**",
        "/images/**"
    );

    // 只有管理员可以访问的路径
    private static final List<String> ADMIN_ONLY_PATHS = Arrays.asList(
        "/admin/users",
        "/admin/users/**",
        "/admin/locations",
        "/admin/locations/**",
        "/admin/fault-types",
        "/admin/fault-types/**",
        "/admin/statistics",
        "/admin/statistics/**"
    );

    // 只有维修人员可以访问的路径
    private static final List<String> REPAIRMAN_ONLY_PATHS = Arrays.asList(
        "/repair/pending-tasks",
        "/repair/pending-tasks/**"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // 检查是否是公开路径
        if (isPublicPath(requestURI)) {
            return true;
        }

        // 检查用户是否登录
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }

        // 检查管理员权限
        if (isAdminPath(requestURI) && !"ADMIN".equals(user.getRole())) {
            response.sendRedirect("/error/403");
            return false;
        }

        // 检查维修人员权限
        if (isRepairmanPath(requestURI) && !"REPAIRMAN".equals(user.getRole())) {
            response.sendRedirect("/error/403");
            return false;
        }

        // 通过所有检查
        return true;
    }

    /**
     * 判断是否是公开路径
     */
    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath.replace("**", ""))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否是管理员专用路径
     */
    private boolean isAdminPath(String path) {
        for (String adminPath : ADMIN_ONLY_PATHS) {
            if (path.startsWith(adminPath.replace("**", ""))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否是维修人员专用路径
     */
    private boolean isRepairmanPath(String path) {
        for (String repairmanPath : REPAIRMAN_ONLY_PATHS) {
            if (path.startsWith(repairmanPath.replace("**", ""))) {
                return true;
            }
        }
        return false;
    }
}