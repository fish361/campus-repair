package com.campus.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.repair.entity.RepairOrder;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;
import com.campus.repair.mapper.RepairOrderMapper;
import com.campus.repair.mapper.UserMapper;
import com.campus.repair.mapper.LocationMapper;
import com.campus.repair.mapper.FaultTypeMapper;
import com.campus.repair.service.RepairOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修服务实现类
 */
@Service
public class RepairOrderServiceImpl extends ServiceImpl<RepairOrderMapper, RepairOrder> implements RepairOrderService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LocationMapper locationMapper;

    @Autowired
    private FaultTypeMapper faultTypeMapper;

    @Override
    @Transactional
    public Map<String, Object> createRepairOrder(RepairOrder repairOrder, User user) {
        Map<String, Object> result = new HashMap<>();

        // 验证楼宇是否存在
        Location location = locationMapper.selectById(repairOrder.getLocationId());
        if (location == null || location.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "所选楼宇不存在或已停用");
            return result;
        }

        // 验证故障类型是否存在
        FaultType faultType = faultTypeMapper.selectById(repairOrder.getFaultTypeId());
        if (faultType == null || faultType.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "所选故障类型不存在或已停用");
            return result;
        }

        // 生成报修单号
        String orderNo = generateOrderNo();
        repairOrder.setOrderNo(orderNo);

        // 设置用户信息
        repairOrder.setUserId(user.getId());
        repairOrder.setUserName(user.getNickname());
        repairOrder.setUserPhone(user.getPhone());
        repairOrder.setSubmitTime(LocalDateTime.now());
        repairOrder.setStatus("PENDING");

        // 保存报修单
        boolean success = save(repairOrder);

        if (success) {
            result.put("success", true);
            result.put("message", "报修单创建成功");
            result.put("orderNo", orderNo);
        } else {
            result.put("success", false);
            result.put("message", "报修单创建失败");
        }

        return result;
    }

    @Override
    public RepairOrder getRepairOrderDetail(Long id, User user) {
        RepairOrder repairOrder = getById(id);
        if (repairOrder == null) {
            return null;
        }

        // 检查权限：只有管理员、维修人员或报修单提交人可以查看
        if (!"ADMIN".equals(user.getRole()) &&
            !"REPAIRMAN".equals(user.getRole()) &&
            !repairOrder.getUserId().equals(user.getId())) {
            return null;
        }

        // 填充关联数据：楼宇名称和故障类型名称
        if (repairOrder.getLocationId() != null) {
            Location location = locationMapper.selectById(repairOrder.getLocationId());
            if (location != null) {
                repairOrder.setBuildingName(location.getBuildingName());
            }
        }

        if (repairOrder.getFaultTypeId() != null) {
            FaultType faultType = faultTypeMapper.selectById(repairOrder.getFaultTypeId());
            if (faultType != null) {
                repairOrder.setTypeName(faultType.getTypeName());
                repairOrder.setTypeCode(faultType.getTypeCode());
            }
        }

        return repairOrder;
    }

    @Override
    public IPage<RepairOrder> getUserRepairOrders(Page<RepairOrder> page, User user) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RepairOrder::getUserId, user.getId())
                   .orderByDesc(RepairOrder::getSubmitTime);

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        if (result != null && result.getRecords() != null) {
            for (RepairOrder order : result.getRecords()) {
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

        return result;
    }

    @Override
    public IPage<RepairOrder> getUserRepairOrders(Page<RepairOrder> page, User user, Map<String, Object> params) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RepairOrder::getUserId, user.getId())
                   .orderByDesc(RepairOrder::getSubmitTime);

        // 根据状态筛选
        if (params.containsKey("status")) {
            queryWrapper.eq(RepairOrder::getStatus, params.get("status"));
        }

        // 根据搜索内容筛选
        if (params.containsKey("search")) {
            String search = (String) params.get("search");
            queryWrapper.and(wrapper -> wrapper
                .like(RepairOrder::getOrderNo, search)
                .or()
                .like(RepairOrder::getFaultDescription, search)
            );
        }

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        if (result != null && result.getRecords() != null) {
            for (RepairOrder order : result.getRecords()) {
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

        return result;
    }

    @Override
    public IPage<RepairOrder> getRepairmanProcessedOrders(Page<RepairOrder> page, User repairman) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RepairOrder::getRepairmanId, repairman.getId())
                   .eq(RepairOrder::getStatus, "CONFIRMED")
                   .orderByDesc(RepairOrder::getRepairTime);

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        fillRelationData(result.getRecords());

        return result;
    }

    @Override
    public IPage<RepairOrder> getRepairmanAllProcessedOrders(Page<RepairOrder> page, User repairman) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();
        // 查询维修人员已处理的记录：包括已完成(COMPLETED)和已确认(CONFIRMED)的状态
        queryWrapper.eq(RepairOrder::getRepairmanId, repairman.getId())
                   .in(RepairOrder::getStatus, "COMPLETED", "CONFIRMED")
                   .orderByDesc(RepairOrder::getRepairTime);

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        fillRelationData(result.getRecords());

        return result;
    }

    @Override
    public IPage<RepairOrder> getPendingRepairOrders(Page<RepairOrder> page, User repairman) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();
        // 查询待处理(PENDING)和处理中(PROCESSING)的报修
        // PENDING: 未分配给任何维修人员，所有人可见
        // PROCESSING: 已分配给当前维修人员
        queryWrapper.and(wrapper -> wrapper
                .eq(RepairOrder::getStatus, "PENDING")
                .or(w -> w.eq(RepairOrder::getStatus, "PROCESSING")
                              .eq(RepairOrder::getRepairmanId, repairman.getId()))
        ).orderByAsc(RepairOrder::getSubmitTime);

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        fillRelationData(result.getRecords());

        return result;
    }

    /**
     * 填充报修单的关联数据（楼宇名称和故障类型名称）
     */
    private void fillRelationData(List<RepairOrder> orders) {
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

    @Override
    public IPage<RepairOrder> getAllRepairOrders(Page<RepairOrder> page, Map<String, Object> params) {
        LambdaQueryWrapper<RepairOrder> queryWrapper = new LambdaQueryWrapper<>();

        // 根据参数筛选
        if (params.containsKey("status")) {
            queryWrapper.eq(RepairOrder::getStatus, params.get("status"));
        }
        if (params.containsKey("userName")) {
            queryWrapper.like(RepairOrder::getUserName, params.get("userName"));
        }
        if (params.containsKey("locationId")) {
            queryWrapper.eq(RepairOrder::getLocationId, params.get("locationId"));
        }
        if (params.containsKey("faultTypeId")) {
            queryWrapper.eq(RepairOrder::getFaultTypeId, params.get("faultTypeId"));
        }

        // 默认按提交时间倒序
        queryWrapper.orderByDesc(RepairOrder::getSubmitTime);

        IPage<RepairOrder> result = page(page, queryWrapper);

        // 填充每条记录的关联数据
        fillRelationData(result.getRecords());

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> acceptOrder(Long id, User repairman) {
        Map<String, Object> result = new HashMap<>();

        RepairOrder repairOrder = getById(id);
        if (repairOrder == null) {
            result.put("success", false);
            result.put("message", "报修单不存在");
            return result;
        }

        // 检查状态是否为待处理
        if (!"PENDING".equals(repairOrder.getStatus())) {
            result.put("success", false);
            result.put("message", "该报修单当前状态不能接单");
            return result;
        }

        // 更新维修人员信息和状态
        repairOrder.setRepairmanId(repairman.getId());
        repairOrder.setRepairmanName(repairman.getNickname());
        repairOrder.setStatus("PROCESSING");

        boolean success = updateById(repairOrder);

        if (success) {
            result.put("success", true);
            result.put("message", "接单成功");
        } else {
            result.put("success", false);
            result.put("message", "接单失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> completeRepair(Long id, User repairman, String repairContent, String repairResult, String notes) {
        Map<String, Object> result = new HashMap<>();

        RepairOrder repairOrder = getById(id);
        if (repairOrder == null) {
            result.put("success", false);
            result.put("message", "报修单不存在");
            return result;
        }

        // 检查是否是该维修人员的报修单
        if (!repairOrder.getRepairmanId().equals(repairman.getId())) {
            result.put("success", false);
            result.put("message", "您没有权限处理此报修单");
            return result;
        }

        // 检查状态是否为处理中
        if (!"PROCESSING".equals(repairOrder.getStatus())) {
            result.put("success", false);
            result.put("message", "该报修单当前状态不能标记为完成");
            return result;
        }

        // 更新维修内容和状态
        repairOrder.setRepairContent(repairContent);
        repairOrder.setRepairResult(repairResult);
        repairOrder.setRepairTime(LocalDateTime.now());
        repairOrder.setStatus("COMPLETED");
        repairOrder.setNotes(notes);

        boolean success = updateById(repairOrder);

        if (success) {
            result.put("success", true);
            result.put("message", "维修完成，等待用户确认");
        } else {
            result.put("success", false);
            result.put("message", "更新失败");
        }

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> confirmRepair(Long id, User user) {
        Map<String, Object> result = new HashMap<>();

        RepairOrder repairOrder = getById(id);
        if (repairOrder == null) {
            result.put("success", false);
            result.put("message", "报修单不存在");
            return result;
        }

        // 检查是否是该用户的报修单
        if (!repairOrder.getUserId().equals(user.getId())) {
            result.put("success", false);
            result.put("message", "您只能确认自己的报修单");
            return result;
        }

        // 检查状态是否为已完成
        if (!"COMPLETED".equals(repairOrder.getStatus())) {
            result.put("success", false);
            result.put("message", "只有已完成的报修单才能确认");
            return result;
        }

        // 更新确认时间
        repairOrder.setConfirmTime(LocalDateTime.now());
        repairOrder.setStatus("CONFIRMED");

        boolean success = updateById(repairOrder);

        if (success) {
            result.put("success", true);
            result.put("message", "确认完成，感谢您的使用！");
        } else {
            result.put("success", false);
            result.put("message", "确认失败");
        }

        return result;
    }

    @Override
    public void updateOrderStatus(Long id, String status) {
        RepairOrder repairOrder = new RepairOrder();
        repairOrder.setId(id);
        repairOrder.setStatus(status);

        if ("COMPLETED".equals(status)) {
            repairOrder.setRepairTime(LocalDateTime.now());
        } else if ("CONFIRMED".equals(status)) {
            repairOrder.setConfirmTime(LocalDateTime.now());
        }

        updateById(repairOrder);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 总报修单数
        Integer totalOrders = (int) count();
        result.put("totalOrders", totalOrders);

        // 各状态报修单数
        Long pendingOrders = count(new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getStatus, "PENDING"));
        Long processingOrders = count(new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getStatus, "PROCESSING"));
        Long completedOrders = count(new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getStatus, "COMPLETED"));
        Long confirmedOrders = count(new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getStatus, "CONFIRMED"));

        result.put("pendingOrders", pendingOrders);
        result.put("processingOrders", processingOrders);
        result.put("completedOrders", completedOrders);
        result.put("confirmedOrders", confirmedOrders);

        // 今日新增报修单
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        Long todayOrders = count(new LambdaQueryWrapper<RepairOrder>().ge(RepairOrder::getCreateTime, todayStart));
        result.put("todayOrders", todayOrders);

        // 本月完成率
        if (totalOrders > 0) {
            double completionRate = (double) confirmedOrders / totalOrders * 100;
            result.put("completionRate", String.format("%.2f", completionRate));
        } else {
            result.put("completionRate", "0.00");
        }

        return result;
    }

    @Override
    public Map<String, Object> getUserStatistics(User user) {
        Map<String, Object> result = new HashMap<>();

        // 添加 success 标识
        result.put("success", true);

        // 总报修单数
        Long totalCount = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getUserId, user.getId()));
        result.put("totalRepairs", totalCount);

        // 各状态报修单数
        Long pendingCount = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getUserId, user.getId())
            .eq(RepairOrder::getStatus, "PENDING"));
        result.put("pendingRepairs", pendingCount);

        Long processingCount = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getUserId, user.getId())
            .eq(RepairOrder::getStatus, "PROCESSING"));
        result.put("processingRepairs", processingCount);

        Long completedCount = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getUserId, user.getId())
            .eq(RepairOrder::getStatus, "COMPLETED"));
        result.put("completedRepairs", completedCount);

        Long confirmedCount = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getUserId, user.getId())
            .eq(RepairOrder::getStatus, "CONFIRMED"));
        result.put("confirmedRepairs", confirmedCount);

        // 计算完成率
        if (totalCount != null && totalCount > 0) {
            double completionRate = (double) confirmedCount / totalCount * 100;
            result.put("completionRate", String.format("%.1f%%", completionRate));
        } else {
            result.put("completionRate", "0%");
        }

        return result;
    }

    @Override
    public Map<String, Object> getRepairmanStatistics(User repairman) {
        Map<String, Object> result = new HashMap<>();

        // 待处理任务数（未分配给任何人）
        Long pendingOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getStatus, "PENDING"));
        result.put("pendingOrders", pendingOrders);

        // 当前处理中任务数（分配给当前维修人员）
        Long processingOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getStatus, "PROCESSING")
            .eq(RepairOrder::getRepairmanId, repairman.getId()));
        result.put("processingOrders", processingOrders);

        // 已完成任务数（分配给当前维修人员）
        Long completedOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getStatus, "COMPLETED")
            .eq(RepairOrder::getRepairmanId, repairman.getId()));
        result.put("completedOrders", completedOrders);

        // 已确认任务数（分配给当前维修人员）
        Long confirmedOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getStatus, "CONFIRMED")
            .eq(RepairOrder::getRepairmanId, repairman.getId()));
        result.put("confirmedOrders", confirmedOrders);

        // 今日处理数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        Long todayOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getRepairmanId, repairman.getId())
            .ge(RepairOrder::getRepairTime, todayStart));
        result.put("todayOrders", todayOrders);

        // 总处理数
        Long totalOrders = count(new LambdaQueryWrapper<RepairOrder>()
            .eq(RepairOrder::getRepairmanId, repairman.getId())
            .in(RepairOrder::getStatus, "COMPLETED", "CONFIRMED"));
        result.put("totalOrders", totalOrders);

        // 完成率（已确认 / 已处理）
        if (totalOrders != null && totalOrders > 0) {
            double completionRate = (double) confirmedOrders / totalOrders * 100;
            result.put("completionRate", String.format("%.2f", completionRate));
        } else {
            result.put("completionRate", "0.00");
        }

        return result;
    }

    @Override
    public String generateOrderNo() {
        // 格式：XR + 年月日 + 5位随机数
        return "XR" + String.format("%1$tY%1$tm%1$td", LocalDateTime.now()) +
               String.format("%05d", (int)(Math.random() * 100000));
    }

    @Override
    public List<Location> listLocations() {
        QueryWrapper<Location> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).orderByAsc("id");
        return locationMapper.selectList(queryWrapper);
    }

    @Override
    public List<FaultType> listFaultTypes() {
        return faultTypeMapper.selectAllValid();
    }
}