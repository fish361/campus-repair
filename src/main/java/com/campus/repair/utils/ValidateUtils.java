package com.campus.repair.utils;

import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 格式验证工具类
 * 包含用户名、密码、手机号、邮箱等格式校验规则
 */
public class ValidateUtils {

    // 用户名正则：只能是字母、数字、下划线，长度6-20位（适配学号/工号场景）
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{6,20}$");

    // 密码正则：至少8位，包含字母+数字（可根据需求增强，比如加特殊字符）
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*\\d).{8,20}$");

    // 手机号正则：11位数字，以1开头
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    // 邮箱正则：通用邮箱格式
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");

    /**
     * 验证用户名格式
     * @param username 用户名
     * @return 验证通过返回true，否则false
     */
    public static boolean isValidUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * 验证密码格式
     * @param password 密码
     * @return 验证通过返回true，否则false
     */
    public static boolean isValidPassword(String password) {
        if (!StringUtils.hasText(password)) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * 验证手机号格式
     * @param phone 手机号
     * @return 验证通过返回true，否则false（空值返回true，因为手机号非必填）
     */
    public static boolean isValidPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return true; // 非必填字段，空值直接通过
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 验证邮箱格式
     * @param email 邮箱
     * @return 验证通过返回true，否则false（空值返回true，因为邮箱非必填）
     */
    public static boolean isValidEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return true; // 非必填字段，空值直接通过
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 获取用户名格式错误提示
     */
    public static String getUsernameErrorMsg() {
        return "用户名格式错误：只能包含字母、数字、下划线，长度6-20位";
    }

    /**
     * 获取密码格式错误提示
     */
    public static String getPasswordErrorMsg() {
        return "密码格式错误：至少8位，必须包含字母和数字";
    }

    /**
     * 获取手机号格式错误提示
     */
    public static String getPhoneErrorMsg() {
        return "手机号格式错误：请输入11位有效手机号(手机首位必须是 1 )";
    }

    /**
     * 获取邮箱格式错误提示
     */
    public static String getEmailErrorMsg() {
        return "邮箱格式错误：请输入有效邮箱地址";
    }
}