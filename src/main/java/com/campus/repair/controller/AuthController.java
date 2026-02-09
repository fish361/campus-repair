package com.campus.repair.controller;

import com.campus.repair.entity.User;
import com.campus.repair.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理登录、注册等页面跳转和请求
 */
@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 跳转到首页
     */
    @GetMapping("/")
    public String index(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login"; // 未登录跳转到登录页
        }
        return "index";
    }

    /**
     * 跳转到登录页
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /**
     * 跳转到注册页
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    /**
     * 处理登录请求（适配新的Service返回值）
     */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model,
                        @RequestParam(required = false) String success) {
        // 1. 处理注册成功提示
        if ("true".equals(success)) {
            model.addAttribute("success", "注册成功！请使用新账号登录。");
        }

        // 2. 调用改造后的login方法（返回Map）
        Map<String, Object> loginResult = userService.login(username, password);

        // 3. 处理登录结果
        if (!Boolean.TRUE.equals(loginResult.get("success"))) {
            // 格式错误/用户名密码错误，返回错误提示
            model.addAttribute("error", loginResult.get("message").toString());
            return "login";
        }

        // 4. 存储用户信息到 session
        User user = (User) loginResult.get("user");
        session.setAttribute("user", user);

        // 5. 跳转到首页
        return "redirect:/";
    }

    /**
     * 处理注册请求（适配新的Service返回值）
     */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute User user,
                           BindingResult bindingResult,
                           Model model) {
        // 1. 先处理JSR303表单验证错误（比如字段非空）
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // 2. 设置默认角色（如果未设置）
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("STUDENT"); // 默认为学生
        }

        // 3. 调用改造后的register方法（返回Map）
        Map<String, Object> registerResult = userService.register(user);

        // 4. 处理注册结果
        if (Boolean.TRUE.equals(registerResult.get("success"))) {
            // 注册成功，跳转到登录页并携带成功标识
            return "redirect:/login?success=true";
        } else {
            // 格式错误/用户名已存在，返回错误提示
            model.addAttribute("error", registerResult.get("message").toString());
            return "register";
        }
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // 清空 session
        return "redirect:/login";
    }

    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    @ResponseBody
    public String checkUsername(@RequestParam String username) {
        if (username == null || username.trim().isEmpty()) {
            return "error";
        }
        User user = userService.getByUsername(username);
        return user == null ? "available" : "exists";
    }

    /**
     * 跳转到个人资料页面
     */
    @GetMapping("/user/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "user/profile";
    }

    /**
     * 更新个人资料
     */
    @PostMapping("/user/profile")
    @ResponseBody
    public Map<String, Object> updateProfile(@RequestBody User userForm, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        return userService.updateProfile(user.getId(), userForm);
    }

    /**
     * 修改密码
     */
    @PostMapping("/user/change-password")
    @ResponseBody
    public Map<String, Object> changePassword(@RequestBody Map<String, String> passwordForm, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        String oldPassword = passwordForm.get("oldPassword");
        String newPassword = passwordForm.get("newPassword");
        String confirmPassword = passwordForm.get("confirmPassword");

        return userService.changePassword(user.getId(), oldPassword, newPassword, confirmPassword);
    }
}