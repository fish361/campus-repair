package com.campus.repair.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：t_user
 * 存储所有用户信息（学生、教职工、维修人员、管理员）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID，主键，自动递增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户名（学号/工号），唯一，不能重复
     */
    private String username;

    /**
     * 密码（实际存储时会加密，如使用 BCrypt 加密）
     */
    private String password;

    /**
     * 昵称/姓名，用于显示
     */
    private String nickname;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 角色类型：
     * - student：学生/教职工
     * - repairman：维修人员
     * - admin：管理员
     */
    private String role;

    /**
     * 账号状态：
     * - 0：禁用
     * - 1：正常
     */
    private Integer status;

    /**
     * 创建时间，自动生成
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间，修改时自动更新
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 所属部门（维修人员专用）
     */
    private String department;

    /**
     * 专业技能（维修人员专用，存储技能列表，多行文本）
     */
    private String skills;

    /**
     * 负责区域（维修人员专用，多行文本）
     */
    private String workArea;

}