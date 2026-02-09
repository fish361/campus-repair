package com.campus.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.repair.entity.User;
import com.campus.repair.mapper.UserMapper;
import com.campus.repair.utils.MD5Utils;
import com.campus.repair.utils.ValidateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务类
 * 处理用户注册、登录等业务逻辑（已添加格式验证）
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户注册（新增格式验证）
     * @param user 用户信息（包含 username, password, nickname, role）
     * @return 包含success和message的结果集
     */
    public Map<String, Object> register(User user) {
        Map<String, Object> result = new HashMap<>();

        // 1. 基础非空校验
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户信息不能为空");
            return result;
        }
        if (!StringUtils.hasText(user.getUsername())) {
            result.put("success", false);
            result.put("message", "用户名不能为空");
            return result;
        }
        if (!StringUtils.hasText(user.getPassword())) {
            result.put("success", false);
            result.put("message", "密码不能为空");
            return result;
        }
        if (!StringUtils.hasText(user.getNickname())) {
            result.put("success", false);
            result.put("message", "昵称不能为空");
            return result;
        }
        if (!StringUtils.hasText(user.getRole())) {
            result.put("success", false);
            result.put("message", "用户角色不能为空");
            return result;
        }

        // 2. 格式验证
        // 用户名格式校验
        if (!ValidateUtils.isValidUsername(user.getUsername())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getUsernameErrorMsg());
            return result;
        }
        // 密码格式校验
        if (!ValidateUtils.isValidPassword(user.getPassword())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getPasswordErrorMsg());
            return result;
        }
        // 手机号格式校验（非必填，但填了就要符合规则）
        if (!ValidateUtils.isValidPhone(user.getPhone())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getPhoneErrorMsg());
            return result;
        }
        // 邮箱格式校验（非必填，但填了就要符合规则）
        if (!ValidateUtils.isValidEmail(user.getEmail())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getEmailErrorMsg());
            return result;
        }

        // 3. 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "用户名已存在，请更换");
            return result;
        }

        // 4. 设置默认值并加密密码
        user.setStatus(1); // 默认状态为正常
        user.setPassword(MD5Utils.encode(user.getPassword())); // 密码加密

        // 5. 插入数据库
        int insertResult = userMapper.insert(user);
        if (insertResult > 0) {
            result.put("success", true);
            result.put("message", "注册成功");
        } else {
            result.put("success", false);
            result.put("message", "注册失败，请重试");
        }

        return result;
    }

    /**
     * 用户登录（新增格式验证）
     * @param username 用户名
     * @param password 密码（明文）
     * @return 包含success、message、user的结果集
     */
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        // 1. 基础非空校验
        if (!StringUtils.hasText(username)) {
            result.put("success", false);
            result.put("message", "用户名不能为空");
            return result;
        }
        if (!StringUtils.hasText(password)) {
            result.put("success", false);
            result.put("message", "密码不能为空");
            return result;
        }

        // 2. 格式验证（先校验格式，避免无效数据库查询）
        if (!ValidateUtils.isValidUsername(username)) {
            result.put("success", false);
            result.put("message", ValidateUtils.getUsernameErrorMsg());
            return result;
        }
        if (!ValidateUtils.isValidPassword(password)) {
            result.put("success", false);
            result.put("message", ValidateUtils.getPasswordErrorMsg());
            return result;
        }

        // 3. 加密密码并查询用户
        String encodedPassword = MD5Utils.encode(password);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .eq("password", encodedPassword)
                .eq("status", 1); // 只查询正常状态的用户
        User user = userMapper.selectOne(queryWrapper);

        // 4. 返回结果
        if (user != null) {
            user.setPassword(null); // 清空密码，避免泄露
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("user", user); // 返回用户信息（不含密码）
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误，或账号已禁用");
        }

        return result;
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息，不存在返回 null
     */
    public User getByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 更新个人资料（新增格式验证）
     * @param userId 用户ID
     * @param userForm 用户资料表单
     * @return 更新结果
     */
    public Map<String, Object> updateProfile(Long userId, User userForm) {
        Map<String, Object> result = new HashMap<>();

        // 1. 查询用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        // 2. 格式验证（仅验证非空的字段）
        if (StringUtils.hasText(userForm.getPhone()) && !ValidateUtils.isValidPhone(userForm.getPhone())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getPhoneErrorMsg());
            return result;
        }
        if (StringUtils.hasText(userForm.getEmail()) && !ValidateUtils.isValidEmail(userForm.getEmail())) {
            result.put("success", false);
            result.put("message", ValidateUtils.getEmailErrorMsg());
            return result;
        }

        // 3. 更新可修改的字段
        if (StringUtils.hasText(userForm.getNickname())) {
            user.setNickname(userForm.getNickname());
        }
        if (StringUtils.hasText(userForm.getPhone())) {
            user.setPhone(userForm.getPhone());
        }
        if (StringUtils.hasText(userForm.getEmail())) {
            user.setEmail(userForm.getEmail());
        }

        // 4. 更新数据库
        int updateResult = userMapper.updateById(user);
        if (updateResult > 0) {
            result.put("success", true);
            result.put("message", "个人资料更新成功");
        } else {
            result.put("success", false);
            result.put("message", "个人资料更新失败");
        }

        return result;
    }

    /**
     * 修改密码（新增格式验证）
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @param confirmPassword 确认密码
     * @return 修改结果
     */
    public Map<String, Object> changePassword(Long userId, String oldPassword, String newPassword, String confirmPassword) {
        Map<String, Object> result = new HashMap<>();

        // 1. 参数校验
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword) || !StringUtils.hasText(confirmPassword)) {
            result.put("success", false);
            result.put("message", "密码不能为空");
            return result;
        }

        // 2. 新密码格式验证
        if (!ValidateUtils.isValidPassword(newPassword)) {
            result.put("success", false);
            result.put("message", ValidateUtils.getPasswordErrorMsg());
            return result;
        }

        // 3. 检查新密码和确认密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            result.put("success", false);
            result.put("message", "两次输入的密码不一致");
            return result;
        }

        // 4. 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        // 5. 验证旧密码
        if (!user.getPassword().equals(MD5Utils.encode(oldPassword))) {
            result.put("success", false);
            result.put("message", "旧密码错误");
            return result;
        }

        // 6. 更新密码
        user.setPassword(MD5Utils.encode(newPassword));
        int updateResult = userMapper.updateById(user);
        if (updateResult > 0) {
            result.put("success", true);
            result.put("message", "密码修改成功，请重新登录");
        } else {
            result.put("success", false);
            result.put("message", "密码修改失败");
        }

        return result;
    }
}