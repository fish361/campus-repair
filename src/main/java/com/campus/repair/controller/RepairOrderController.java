package com.campus.repair.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.repair.entity.RepairOrder;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;
import com.campus.repair.service.RepairOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修控制器
 */
@Controller
@RequestMapping("/repair")
public class RepairOrderController {

    @Autowired
    private RepairOrderService repairOrderService;

    /**
     * 跳转到报修页面
     */
    @GetMapping("/submit")
    public String submitPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // 获取楼宇列表
        List<Location> locations = repairOrderService.listLocations();
        model.addAttribute("locations", locations);

        // 获取故障类型列表
        List<FaultType> faultTypes = repairOrderService.listFaultTypes();
        model.addAttribute("faultTypes", faultTypes);

        model.addAttribute("user", user);
        return "repair/submit";
    }

    /**
     * 提交报修单
     */
    @PostMapping("/submit")
    @ResponseBody
    public Map<String, Object> submitRepairOrder(@RequestBody RepairOrder repairOrder, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        repairOrder.setUserId(user.getId());
        repairOrder.setUserName(user.getNickname());
        repairOrder.setUserPhone(user.getPhone());

        return repairOrderService.createRepairOrder(repairOrder, user);
    }

    /**
     * 跳转到我的报修列表页面
     */
    @GetMapping("/my-repairs")
    public String myRepairsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "repair/my-repairs";
    }

    /**
     * 获取我的报修列表数据
     */
    @GetMapping("/my-repairs/data")
    @ResponseBody
    public IPage<RepairOrder> getMyRepairsData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return null;
        }

        Map<String, Object> params = new HashMap<>();
        if (status != null && !status.isEmpty()) {
            params.put("status", status);
        }
        if (search != null && !search.isEmpty()) {
            params.put("search", search);
        }

        Page<RepairOrder> page = new Page<>(current, size);
        return repairOrderService.getUserRepairOrders(page, user, params);
    }

    /**
     * 跳转到报修详情页面
     */
    @GetMapping("/detail/{id}")
    public String repairDetail(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        RepairOrder repairOrder = repairOrderService.getRepairOrderDetail(id, user);
        if (repairOrder == null) {
            return "redirect:/error/404";
        }

        // 添加状态文本映射
        Map<String, String> statusTextMap = new HashMap<>();
        statusTextMap.put("PENDING", "待处理");
        statusTextMap.put("PROCESSING", "处理中");
        statusTextMap.put("COMPLETED", "已完成");
        statusTextMap.put("CONFIRMED", "已确认");

        model.addAttribute("repairOrder", repairOrder);
        model.addAttribute("user", user);
        model.addAttribute("statusTextMap", statusTextMap);
        return "repair/detail";
    }

    /**
     * 维修人员查看待处理任务
     */
    @GetMapping("/pending-tasks")
    public String pendingTasksPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "repair/pending-tasks";
    }

    /**
     * 获取待处理任务列表数据
     */
    @GetMapping("/pending-tasks/data")
    @ResponseBody
    public IPage<RepairOrder> getPendingTasksData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            return null;
        }

        Page<RepairOrder> page = new Page<>(current, size);
        return repairOrderService.getPendingRepairOrders(page, user);
    }

    /**
     * 维修人员接单
     */
    @PostMapping("/accept/{id}")
    @ResponseBody
    public Map<String, Object> acceptOrder(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请以维修人员身份登录");
            return result;
        }

        return repairOrderService.acceptOrder(id, user);
    }

    /**
     * 维修人员完成维修
     */
    @PostMapping("/complete/{id}")
    @ResponseBody
    public Map<String, Object> completeRepair(@PathVariable Long id,
                                             @RequestBody Map<String, Object> requestBody,
                                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请以维修人员身份登录");
            return result;
        }

        String repairContent = (String) requestBody.get("repairContent");
        String repairResult = (String) requestBody.get("repairResult");
        String notes = (String) requestBody.get("notes");

        return repairOrderService.completeRepair(id, user, repairContent, repairResult, notes);
    }

    /**
     * 用户确认维修完成
     */
    @PostMapping("/confirm/{id}")
    @ResponseBody
    public Map<String, Object> confirmRepair(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        return repairOrderService.confirmRepair(id, user);
    }

    /**
     * 跳转到维修人员统计页面
     */
    @GetMapping("/statistics")
    public String repairmanStatisticsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "repair/statistics";
    }

    /**
     * 获取报修统计数据（API）
     */
    @GetMapping("/statistics/api")
    @ResponseBody
    public Map<String, Object> getStatisticsApi() {
        return repairOrderService.getStatistics();
    }

    /**
     * 获取维修人员统计数据（API）
     */
    @GetMapping("/statistics/data")
    @ResponseBody
    public Map<String, Object> getRepairmanStatisticsData(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        return repairOrderService.getRepairmanStatistics(user);
    }

    /**
     * 跳转到报修统计页面
     */
    @GetMapping("/my/statistics")
    public String myStatisticsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "repair/my-statistics";
    }

    /**
     * 获取当前用户的报修统计数据（API）
     */
    @GetMapping("/my/statistics/data")
    @ResponseBody
    public Map<String, Object> getMyStatisticsData(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        return repairOrderService.getUserStatistics(user);
    }

    /**
     * 维修人员查看处理记录
     */
    @GetMapping("/my/processed")
    public String myProcessedPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "repair/processed";
    }

    /**
     * 获取维修人员的处理记录
     */
    @GetMapping("/my/processed/data")
    @ResponseBody
    public IPage<RepairOrder> getProcessedRepairsData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"REPAIRMAN".equals(user.getRole())) {
            return null;
        }

        Page<RepairOrder> page = new Page<>(current, size);
        return repairOrderService.getRepairmanAllProcessedOrders(page, user);
    }
}