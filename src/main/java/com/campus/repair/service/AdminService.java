package com.campus.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;
import com.campus.repair.entity.RepairOrder;

import java.util.List;
import java.util.Map;

/**
 * 管理员服务接口
 */
public interface AdminService {

    /**
     * 获取用户列表
     */
    IPage<User> getUserList(Page<User> page, String username, String role);

    /**
     * 获取维修人员列表
     */
    IPage<User> getRepairmanList(Page<User> page, String nickname, String department);

    /**
     * 添加用户
     */
    Map<String, Object> addUser(User user);

    /**
     * 更新用户信息
     */
    Map<String, Object> updateUser(User user);

    /**
     * 删除用户
     */
    Map<String, Object> deleteUser(Long id);

    /**
     * 禁用/启用用户
     */
    Map<String, Object> toggleUserStatus(Long id, Integer status);

    /**
     * 获取楼宇列表
     */
    IPage<Location> getLocationList(Page<Location> page, String buildingName);

    /**
     * 添加楼宇
     */
    Map<String, Object> addLocation(Location location);

    /**
     * 更新楼宇信息
     */
    Map<String, Object> updateLocation(Location location);

    /**
     * 删除楼宇
     */
    Map<String, Object> deleteLocation(Long id);

    /**
     * 获取故障类型列表
     */
    IPage<FaultType> getFaultTypeList(Page<FaultType> page, String typeName);

    /**
     * 添加故障类型
     */
    Map<String, Object> addFaultType(FaultType faultType);

    /**
     * 更新故障类型
     */
    Map<String, Object> updateFaultType(FaultType faultType);

    /**
     * 删除故障类型
     */
    Map<String, Object> deleteFaultType(Long id);

    /**
     * 获取报修统计信息
     */
    Map<String, Object> getRepairStatistics(Map<String, Object> params);

    /**
     * 导出报修数据
     */
    List<RepairOrder> exportRepairData(Map<String, Object> params);

    /**
     * 获取所有报修记录（分页）
     */
    IPage<RepairOrder> getAllRepairOrders(Page<RepairOrder> page, Map<String, Object> params);

    /**
     * 获取维修人员统计
     */
    Map<String, Object> getRepairmenStatistics();

    /**
     * 分配维修人员
     */
    Map<String, Object> assignRepairman(Long repairId, Long repairmanId);
}