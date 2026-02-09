package com.campus.repair.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 加密工具类
 */
public class MD5Utils {

    /**
     * MD5 加密
     * @param str 需要加密的字符串
     * @return 加密后的字符串（32位小写）
     */
    public static String encode(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(str.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * MD5 加盐加密（更安全）
     * @param str 需要加密的字符串
     * @param salt 盐值
     * @return 加密后的字符串
     */
    public static String encodeWithSalt(String str, String salt) {
        if (str == null || str.isEmpty()) {
            return "";
        }

        // 拼接原始字符串和盐值
        String strWithSalt = str + salt;
        return encode(strWithSalt);
    }

    /**
     * 验证密码是否正确
     * @param password 输入的密码（明文）
     * @param encryptedPassword 数据库中的加密密码
     * @return 验证成功返回 true，失败返回 false
     */
    public static boolean verify(String password, String encryptedPassword) {
        if (password == null || encryptedPassword == null) {
            return false;
        }

        String encodedPassword = encode(password);
        return encodedPassword.equals(encryptedPassword);
    }

    /**
     * MD5 加密（别名方法）
     * @param str 需要加密的字符串
     * @return 加密后的字符串
     */
    public static String md5(String str) {
        return encode(str);
    }
}