package com.campus.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.repair.entity.RepairOrder;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报修服务接口
 */
public interface RepairOrderService {

    /**
     * 创建报修单
     */
    Map<String, Object> createRepairOrder(RepairOrder repairOrder, User user);

    /**
     * 获取报修单详情
     */
    RepairOrder getRepairOrderDetail(Long id, User user);

    /**
     * 获取用户的报修列表
     */
    IPage<RepairOrder> getUserRepairOrders(Page<RepairOrder> page, User user);

  /**
     * 获取用户的报修列表（带筛选参数）
     */
    IPage<RepairOrder> getUserRepairOrders(Page<RepairOrder> page, User user, Map<String, Object> params);

  /**
     * 获取维修人员的处理记录
     */
    IPage<RepairOrder> getRepairmanProcessedOrders(Page<RepairOrder> page, User repairman);

  /**
     * 获取维修人员的所有处理记录（包括已完成和已确认）
     */
    IPage<RepairOrder> getRepairmanAllProcessedOrders(Page<RepairOrder> page, User repairman);

    /**
     * 获取待处理的报修列表（维修人员使用）
     */
    IPage<RepairOrder> getPendingRepairOrders(Page<RepairOrder> page, User repairman);

    /**
     * 获取所有报修列表（管理员使用）
     */
    IPage<RepairOrder> getAllRepairOrders(Page<RepairOrder> page, Map<String, Object> params);

    /**
     * 维修人员接单
     */
    Map<String, Object> acceptOrder(Long id, User repairman);

    /**
     * 维修人员完成维修
     */
    Map<String, Object> completeRepair(Long id, User repairman, String repairContent, String repairResult, String notes);

    /**
     * 用户确认维修完成
     */
    Map<String, Object> confirmRepair(Long id, User user);

    /**
     * 更新报修单状态
     */
    void updateOrderStatus(Long id, String status);

    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics();

    /**
     * 获取当前用户的统计信息
     */
    Map<String, Object> getUserStatistics(User user);

    /**
     * 获取维修人员的统计信息
     */
    Map<String, Object> getRepairmanStatistics(User repairman);

    /**
     * 生成报修单号
     */
    String generateOrderNo();

    /**
     * 获取所有楼宇列表
     */
    List<Location> listLocations();

    /**
     * 获取所有故障类型列表
     */
    List<FaultType> listFaultTypes();
}