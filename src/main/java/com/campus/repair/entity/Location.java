package com.campus.repair.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;

/**
 * 楼宇信息实体类
 * 对应数据库表：t_location
 * 存储校园内各个楼宇的基础信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_location")
public class Location implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 楼宇ID，主键，自动递增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 楼宇名称，如：一号教学楼、图书馆
     */
    private String buildingName;

    /**
     * 楼宇编号，唯一标识
     */
    private String buildingCode;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 负责人
     */
    private String manager;

    /**
     * 负责人电话
     */
    private String managerPhone;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

}