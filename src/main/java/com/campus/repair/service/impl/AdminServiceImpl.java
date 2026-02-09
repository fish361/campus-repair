package com.campus.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;
import com.campus.repair.entity.RepairOrder;
import com.campus.repair.mapper.UserMapper;
import com.campus.repair.mapper.LocationMapper;
import com.campus.repair.mapper.FaultTypeMapper;
import com.campus.repair.mapper.RepairOrderMapper;
import com.campus.repair.service.AdminService;
import com.campus.repair.utils.MD5Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LocationMapper locationMapper;

    @Autowired
    private FaultTypeMapper faultTypeMapper;

    @Autowired
    private RepairOrderMapper repairOrderMapper;

    @Override
    public IPage<User> getRepairmanList(Page<User> page, String nickname, String department) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRole, "REPAIRMAN");

        if (nickname != null && !nickname.trim().isEmpty()) {
            queryWrapper.like(User::getNickname, nickname);
        }

        queryWrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, queryWrapper);
    }

    @Override
    public IPage<User> getUserList(Page<User> page, String username, String role) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (username != null && !username.trim().isEmpty()) {
            queryWrapper.like(User::getUsername, username);
        }

        if (role != null && !role.trim().isEmpty()) {
            queryWrapper.eq(User::getRole, role);
        }

        queryWrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional
    public Map<String, Object> addUser(User user) {
        Map<String, Object> result = new HashMap<>();

        // 验证用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return result;
        }

        // 密码MD5加密
        user.setPassword(MD5Utils.md5(user.getPassword()));
        user.setStatus(1); // 默认启用
        user.setDepartment(""); // 设置默认空值
        user.setSkills(""); // 设置默认空值
        user.setWorkArea(""); // 设置默认空值

        boolean success = userMapper.insert(user) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "用户添加成功");
            result.put("userId", user.getId());
        } else {
            result.put("success", false);
            result.put("message", "用户添加失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> updateUser(User user) {
        Map<String, Object> result = new HashMap<>();

        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        // 如果修改了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            if (!user.getPassword().equals(existingUser.getPassword())) {
                user.setPassword(MD5Utils.md5(user.getPassword()));
            }
        } else {
            user.setPassword(existingUser.getPassword()); // 不修改密码
        }

        boolean success = userMapper.updateById(user) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "用户信息更新成功");
        } else {
            result.put("success", false);
            result.put("message", "用户信息更新失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> deleteUser(Long id) {
        Map<String, Object> result = new HashMap<>();

        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        // 不能删除管理员账号
        if ("ADMIN".equals(user.getRole())) {
            result.put("success", false);
            result.put("message", "不能删除管理员账号");
            return result;
        }

        // 管理员可以删除任何人（除了管理员）
        // 先删除相关的报修记录（解决外键约束）
        try {
            // 删除该用户所有的报修记录
            repairOrderMapper.delete(new QueryWrapper<RepairOrder>().eq("user_id", id));
        } catch (Exception e) {
            // 如果删除报修记录失败，记录日志但不影响删除用户
            logger.warn("删除用户关联的报修记录失败，可能是没有相关记录", e);
        }

        // 然后删除用户
        boolean success = userMapper.deleteById(id) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "用户删除成功");
        } else {
            result.put("success", false);
            result.put("message", "用户删除失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> toggleUserStatus(Long id, Integer status) {
        Map<String, Object> result = new HashMap<>();

        User user = userMapper.selectById(id);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        // 不能禁用管理员账号
        if ("ADMIN".equals(user.getRole()) && status == 0) {
            result.put("success", false);
            result.put("message", "不能禁用管理员账号");
            return result;
        }

        user.setStatus(status);
        boolean success = userMapper.updateById(user) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", status == 0 ? "用户已禁用" : "用户已启用");
        } else {
            result.put("success", false);
            result.put("message", "状态更新失败");
        }

        return result;
    }

    @Override
    public IPage<Location> getLocationList(Page<Location> page, String buildingName) {
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();

        if (buildingName != null && !buildingName.trim().isEmpty()) {
            queryWrapper.like(Location::getBuildingName, buildingName);
        }

        queryWrapper.orderByDesc(Location::getCreateTime);
        return locationMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional
    public Map<String, Object> addLocation(Location location) {
        Map<String, Object> result = new HashMap<>();

        // 验证楼宇编码是否已存在
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Location::getBuildingCode, location.getBuildingCode());
        if (locationMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "楼宇编码已存在");
            return result;
        }

        location.setStatus(1); // 默认启用

        boolean success = locationMapper.insert(location) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "楼宇添加成功");
            result.put("locationId", location.getId());
        } else {
            result.put("success", false);
            result.put("message", "楼宇添加失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> updateLocation(Location location) {
        Map<String, Object> result = new HashMap<>();

        Location existingLocation = locationMapper.selectById(location.getId());
        if (existingLocation == null) {
            result.put("success", false);
            result.put("message", "楼宇不存在");
            return result;
        }

        // 检查楼宇编码是否被其他楼宇使用
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Location::getBuildingCode, location.getBuildingCode())
                .ne(Location::getId, location.getId());
        if (locationMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "楼宇编码已被其他楼宇使用");
            return result;
        }

        boolean success = locationMapper.updateById(location) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "楼宇信息更新成功");
        } else {
            result.put("success", false);
            result.put("message", "楼宇信息更新失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> deleteLocation(Long id) {
        Map<String, Object> result = new HashMap<>();

        Location location = locationMapper.selectById(id);
        if (location == null) {
            result.put("success", false);
            result.put("message", "楼宇不存在");
            return result;
        }

        // 检查是否有相关的报修记录
        Long repairCount = repairOrderMapper.selectCount(
                new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getLocationId, id));
        if (repairCount > 0) {
            result.put("success", false);
            result.put("message", "该楼宇存在报修记录，不能删除");
            return result;
        }

        boolean success = locationMapper.deleteById(id) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "楼宇删除成功");
        } else {
            result.put("success", false);
            result.put("message", "楼宇删除失败");
        }

        return result;
    }

    @Override
    public IPage<FaultType> getFaultTypeList(Page<FaultType> page, String typeName) {
        LambdaQueryWrapper<FaultType> queryWrapper = new LambdaQueryWrapper<>();

        if (typeName != null && !typeName.trim().isEmpty()) {
            queryWrapper.like(FaultType::getTypeName, typeName);
        }

        queryWrapper.orderByAsc(FaultType::getSortOrder).orderByDesc(FaultType::getCreateTime);
        return faultTypeMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional
    public Map<String, Object> addFaultType(FaultType faultType) {
        Map<String, Object> result = new HashMap<>();

        // 验证类型编码是否已存在
        LambdaQueryWrapper<FaultType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FaultType::getTypeCode, faultType.getTypeCode());
        if (faultTypeMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "故障类型编码已存在");
            return result;
        }

        faultType.setStatus(1); // 默认启用

        boolean success = faultTypeMapper.insert(faultType) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "故障类型添加成功");
            result.put("faultTypeId", faultType.getId());
        } else {
            result.put("success", false);
            result.put("message", "故障类型添加失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> updateFaultType(FaultType faultType) {
        Map<String, Object> result = new HashMap<>();

        FaultType existingFaultType = faultTypeMapper.selectById(faultType.getId());
        if (existingFaultType == null) {
            result.put("success", false);
            result.put("message", "故障类型不存在");
            return result;
        }

        // 检查类型编码是否被其他类型使用
        LambdaQueryWrapper<FaultType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FaultType::getTypeCode, faultType.getTypeCode())
                .ne(FaultType::getId, faultType.getId());
        if (faultTypeMapper.selectCount(queryWrapper) > 0) {
            result.put("success", false);
            result.put("message", "故障类型编码已被其他类型使用");
            return result;
        }

        boolean success = faultTypeMapper.updateById(faultType) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "故障类型信息更新成功");
        } else {
            result.put("success", false);
            result.put("message", "故障类型信息更新失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> deleteFaultType(Long id) {
        Map<String, Object> result = new HashMap<>();

        FaultType faultType = faultTypeMapper.selectById(id);
        if (faultType == null) {
            result.put("success", false);
            result.put("message", "故障类型不存在");
            return result;
        }

        // 检查是否有相关的报修记录
        Long repairCount = repairOrderMapper.selectCount(
                new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getFaultTypeId, id));
        if (repairCount > 0) {
            result.put("success", false);
            result.put("message", "该故障类型存在报修记录，不能删除");
            return result;
        }

        boolean success = faultTypeMapper.deleteById(id) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "故障类型删除成功");
        } else {
            result.put("success", false);
            result.put("message", "故障类型删除失败");
        }

        return result;
    }

    @Override
    public Map<String, Object> getRepairStatistics(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);

        // 总报修数
        Long total = repairOrderMapper.selectCount(null);
        result.put("total", total);

        // 按状态统计 - 使用COUNT聚合避免GROUP BY问题
        List<Map<String, Object>> statusStats = new java.util.ArrayList<>();
        String[] statuses = {"PENDING", "PROCESSING", "COMPLETED", "CONFIRMED"};
        for (String status : statuses) {
            LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RepairOrder::getStatus, status);
            Long count = repairOrderMapper.selectCount(wrapper);
            Map<String, Object> stat = new HashMap<>();
            stat.put("status", status);
            stat.put("count", count);
            statusStats.add(stat);
        }
        result.put("statusStats", statusStats);

        // 按楼宇统计 - 先查询所有报修，然后按locationId分组
        LambdaQueryWrapper<RepairOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.isNotNull(RepairOrder::getLocationId);
        List<RepairOrder> allOrders = repairOrderMapper.selectList(orderWrapper);

        // 手动按楼宇分组统计
        Map<Long, Integer> buildingCountMap = new java.util.HashMap<>();
        Map<Long, String> buildingNameMap = new java.util.HashMap<>();
        for (RepairOrder order : allOrders) {
            if (order.getLocationId() != null) {
                buildingCountMap.put(order.getLocationId(), buildingCountMap.getOrDefault(order.getLocationId(), 0) + 1);
                if (order.getBuildingName() != null) {
                    buildingNameMap.put(order.getLocationId(), order.getBuildingName());
                }
            }
        }

        List<Map<String, Object>> buildingStats = new java.util.ArrayList<>();
        for (Map.Entry<Long, Integer> entry : buildingCountMap.entrySet()) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("locationId", entry.getKey());
            stat.put("buildingName", buildingNameMap.getOrDefault(entry.getKey(), "未知楼宇"));
            stat.put("count", entry.getValue());
            buildingStats.add(stat);
        }
        result.put("buildingStats", buildingStats);

        // 按故障类型统计 - 类似楼宇统计
        Map<Long, Integer> faultCountMap = new java.util.HashMap<>();
        Map<Long, String> faultNameMap = new java.util.HashMap<>();
        for (RepairOrder order : allOrders) {
            if (order.getFaultTypeId() != null) {
                faultCountMap.put(order.getFaultTypeId(), faultCountMap.getOrDefault(order.getFaultTypeId(), 0) + 1);
                if (order.getTypeName() != null) {
                    faultNameMap.put(order.getFaultTypeId(), order.getTypeName());
                }
            }
        }

        List<Map<String, Object>> faultStats = new java.util.ArrayList<>();
        for (Map.Entry<Long, Integer> entry : faultCountMap.entrySet()) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("faultTypeId", entry.getKey());
            stat.put("typeName", faultNameMap.getOrDefault(entry.getKey(), "未知类型"));
            stat.put("count", entry.getValue());
            faultStats.add(stat);
        }
        result.put("faultStats", faultStats);

        // 今日新增报修
        LambdaQueryWrapper<RepairOrder> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(RepairOrder::getSubmitTime, java.time.LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));
        Long todayCount = repairOrderMapper.selectCount(todayWrapper);
        result.put("todayOrders", todayCount);

        // 将数据包装在data对象中
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("statusStats", statusStats);
        data.put("buildingStats", buildingStats);
        data.put("faultStats", faultStats);
        data.put("todayOrders", todayCount);
        result.put("data", data);

        return result;
    }

    @Override
    public List<RepairOrder> exportRepairData(Map<String, Object> params) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();

        // 根据参数筛选
        if (params.containsKey("status")) {
            queryWrapper.eq(RepairOrder::getStatus, params.get("status"));
        }
        if (params.containsKey("startDate")) {
            queryWrapper.ge(RepairOrder::getSubmitTime, params.get("startDate"));
        }
        if (params.containsKey("endDate")) {
            queryWrapper.le(RepairOrder::getSubmitTime, params.get("endDate"));
        }

        queryWrapper.orderByDesc(RepairOrder::getSubmitTime);
        return repairOrderMapper.selectList(queryWrapper);
    }

    @Override
    public IPage<RepairOrder> getAllRepairOrders(Page<RepairOrder> page, Map<String, Object> params) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();

        // 根据参数筛选
        if (params.containsKey("status")) {
            String status = (String) params.get("status");
            if (status != null && !status.trim().isEmpty()) {
                queryWrapper.eq(RepairOrder::getStatus, status);
            }
        }
        if (params.containsKey("locationId")) {
            queryWrapper.eq(RepairOrder::getLocationId, params.get("locationId"));
        }
        if (params.containsKey("faultTypeId")) {
            queryWrapper.eq(RepairOrder::getFaultTypeId, params.get("faultTypeId"));
        }
        if (params.containsKey("repairmanId")) {
            queryWrapper.eq(RepairOrder::getRepairmanId, params.get("repairmanId"));
        }
        if (params.containsKey("search")) {
            String search = (String) params.get("search");
            if (search != null && !search.trim().isEmpty()) {
                queryWrapper.and(wrapper -> wrapper
                        .like(RepairOrder::getOrderNo, search)
                        .or()
                        .like(RepairOrder::getFaultDescription, search)
                );
            }
        }

        queryWrapper.orderByDesc(RepairOrder::getSubmitTime);

        IPage<RepairOrder> result = repairOrderMapper.selectPage(page, queryWrapper);

        // 填充关联数据
        fillRelationDataForAdmin(result.getRecords());

        return result;
    }

    @Override
    public Map<String, Object> getRepairmenStatistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);

        // 总人数
        LambdaQueryWrapper<User> totalWrapper = new LambdaQueryWrapper<>();
        totalWrapper.eq(User::getRole, "REPAIRMAN");
        Long totalCount = userMapper.selectCount(totalWrapper);
        result.put("total", totalCount);

        // 在职人数
        LambdaQueryWrapper<User> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(User::getRole, "REPAIRMAN").eq(User::getStatus, 1);
        Long activeCount = userMapper.selectCount(activeWrapper);
        result.put("active", activeCount);

        // 离职人数
        Long inactiveCount = totalCount - activeCount;
        result.put("inactive", inactiveCount);

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> assignRepairman(Long repairId, Long repairmanId) {
        Map<String, Object> result = new HashMap<>();

        // 验证报修单是否存在
        RepairOrder repairOrder = repairOrderMapper.selectById(repairId);
        if (repairOrder == null) {
            result.put("success", false);
            result.put("message", "报修单不存在");
            return result;
        }

        // 验证报修单状态
        if (!"PENDING".equals(repairOrder.getStatus())) {
            result.put("success", false);
            result.put("message", "只能分配待处理的报修单");
            return result;
        }

        // 验证维修人员是否存在
        User repairman = userMapper.selectById(repairmanId);
        if (repairman == null || !"REPAIRMAN".equals(repairman.getRole())) {
            result.put("success", false);
            result.put("message", "维修人员不存在或不是维修人员角色");
            return result;
        }

        // 分配维修人员
        repairOrder.setRepairmanId(repairmanId);
        repairOrder.setRepairmanName(repairman.getNickname());
        repairOrder.setStatus("PROCESSING");

        boolean success = repairOrderMapper.updateById(repairOrder) > 0;

        if (success) {
            result.put("success", true);
            result.put("message", "分配成功");
        } else {
            result.put("success", false);
            result.put("message", "分配失败");
        }

        return result;
    }

    /**
     * 填充报修单的关联数据（用于管理员查看所有报修）
     */
    private void fillRelationDataForAdmin(List<RepairOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        for (RepairOrder order : orders) {
            if (order.getLocationId() != null) {
                Location location = locationMapper.selectById(order.getLocationId());
                if (location != null) {
                    order.setBuildingName(location.getBuildingName());
                }
            }
            if (order.getFaultTypeId() != null) {
                FaultType faultType = faultTypeMapper.selectById(order.getFaultTypeId());
                if (faultType != null) {
                    order.setTypeName(faultType.getTypeName());
                    order.setTypeCode(faultType.getTypeCode());
                }
            }
        }
    }
}