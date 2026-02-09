package com.campus.repair.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * 报修单实体类
 * 对应数据库表：t_repair_order
 * 存储所有报修申请的详细信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_repair_order")
public class RepairOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报修单ID，主键，自动递增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 报修单号，唯一标识，格式如：BX20250125001
     */
    private String orderNo;

    /**
     * 报修人ID，关联 t_user 表
     */
    private Long userId;

    /**
     * 报修人姓名（冗余字段，方便查询）
     */
    private String userName;

    /**
     * 报修人电话（冗余字段）
     */
    private String userPhone;

    /**
     * 楼宇ID，关联 t_location 表
     */
    private Long locationId;

    /**
     * 楼宇名称（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String buildingName;

    /**
     * 故障类型ID，关联 t_fault_type 表
     */
    private Long faultTypeId;

    /**
     * 故障类型名称（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String typeName;

    /**
     * 故障类型编码（冗余字段，方便查询）
     */
    @TableField(exist = false)
    private String typeCode;

    /**
     * 具体位置，如：302教室、走廊尽头
     */
    private String locationDetail;

    /**
     * 故障详细描述
     */
    private String faultDescription;

    /**
     * 故障图片，多个图片用逗号分隔
     */
    private String faultImages;

    /**
     * 报修状态：
     * - pending：待处理
     * - processing：处理中
     * - completed：已完成
     * - confirmed：已确认
     */
    private String status;

    /**
     * 维修人员ID，关联 t_user 表
     */
    private Long repairmanId;

    /**
     * 维修人员姓名（冗余字段）
     */
    private String repairmanName;

    /**
     * 维修内容记录
     */
    private String repairContent;

    /**
     * 处理结果：
     * - SUCCESS：维修成功
     * - PARTIAL：部分解决
     * - NEED_PARTS：需要零件
     * - REPAIRED：已修复
     */
    private String repairResult;

    /**
     * 备注说明
     */
    private String notes;

    /**
     * 维修完成时间
     */
    private LocalDateTime repairTime;

    /**
     * 用户确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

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