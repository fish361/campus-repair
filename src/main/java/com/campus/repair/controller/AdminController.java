package com.campus.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.repair.entity.User;
import com.campus.repair.entity.Location;
import com.campus.repair.entity.FaultType;
import com.campus.repair.entity.RepairOrder;
import com.campus.repair.service.AdminService;
import com.campus.repair.mapper.UserMapper;
import com.campus.repair.mapper.LocationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LocationMapper locationMapper;
    // 新增：注入故障类型Mapper（如果项目里没有这个Mapper，先确保创建了）
    @Autowired
    private com.campus.repair.mapper.FaultTypeMapper faultTypeMapper;

    /**
     * 管理员首页
     */
    @GetMapping("")
    public String adminIndex(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/index";
    }

    /**
     * 用户管理页面
     */
    @GetMapping("/users")
    public String userManagementPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/users";
    }

    /**
     * 获取用户列表数据
     */
    @GetMapping("/users/data")
    @ResponseBody
    public IPage<User> getUsersData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {

        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Page<User> page = new Page<>(current, size);
        return adminService.getUserList(page, username, role);
    }

    /**
     * 添加用户
     */
    @PostMapping("/user")
    @ResponseBody
    public Map<String, Object> addUser(@RequestBody User user, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.addUser(user);
    }

    /**
     * 更新用户
     */
    @PutMapping("/user")
    @ResponseBody
    public Map<String, Object> updateUser(@RequestBody User user, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    @ResponseBody
    public Map<String, Object> deleteUser(@PathVariable Long id, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.deleteUser(id);
    }

    /**
     * 禁用/启用用户
     */
    @PutMapping("/user/{id}/status")
    @ResponseBody
    public Map<String, Object> toggleUserStatus(@PathVariable Long id,
                                               @RequestParam Integer status,
                                               HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.toggleUserStatus(id, status);
    }

    /**
     * 楼宇管理页面
     */
    @GetMapping("/locations")
    public String locationManagementPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/locations";
    }

    /**
     * 获取楼宇列表数据
     */
    @GetMapping("/locations/data")
    @ResponseBody
    public IPage<Location> getLocationsData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String buildingName) {

        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Page<Location> page = new Page<>(current, size);
        return adminService.getLocationList(page, buildingName);
    }

    /**
     * 添加楼宇
     */
    @PostMapping("/locations")
    @ResponseBody
    public Map<String, Object> addLocation(@RequestBody Location location, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.addLocation(location);
    }

    /**
     * 更新楼宇
     */
    @PutMapping("/locations")
    @ResponseBody
    public Map<String, Object> updateLocation(@RequestBody Location location, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.updateLocation(location);
    }

    /**
     * 删除楼宇
     */
    @DeleteMapping("/locations/{id}")
    @ResponseBody
    public Map<String, Object> deleteLocation(@PathVariable Long id, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.deleteLocation(id);
    }


    /**
     * 获取楼宇信息
     */
    @GetMapping("/locations/{id}") // 单数改复数
    @ResponseBody
    public Map<String, Object> getLocation(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        Location location = locationMapper.selectById(id);
        Map<String, Object> result = new HashMap<>();
        if (location != null) {
            result.put("success", true);
            result.put("location", location);
        } else {
            result.put("success", false);
            result.put("message", "楼宇不存在");
        }
        return result;
    }

    /**
     * 故障类型管理页面
     */
    @GetMapping("/fault-types")
    public String faultTypeManagementPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/fault-types";
    }

    /**
     * 获取故障类型列表数据
     */
    @GetMapping("/fault-types/data")
    @ResponseBody
    public IPage<FaultType> getFaultTypeData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String typeName) {

        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Page<FaultType> page = new Page<>(current, size);
        return adminService.getFaultTypeList(page, typeName);
    }

    /**
     * 添加故障类型
     */
    @PostMapping("/fault-types")
    @ResponseBody
    public Map<String, Object> addFaultType(@RequestBody FaultType faultType, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.addFaultType(faultType);
    }

    /**
     * 更新故障类型
     */
    @PutMapping("/fault-types") // 核心修改：把/fault-type 改成 /fault-types（复数）
    @ResponseBody
    public Map<String, Object> updateFaultType(@RequestBody FaultType faultType, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.updateFaultType(faultType);
    }
    /**
     * 删除故障类型
     */
    @DeleteMapping("/fault-types/{id}")
    @ResponseBody
    public Map<String, Object> deleteFaultType(@PathVariable Long id, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.deleteFaultType(id);
    }
    /**
     * 根据ID查询单个故障类型（供前端编辑用）
     */
    @GetMapping("/fault-types/{id}")
    @ResponseBody
    public Map<String, Object> getFaultType(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        FaultType faultType = faultTypeMapper.selectById(id);
        Map<String, Object> result = new HashMap<>();
        if (faultType != null) {
            result.put("success", true);
            result.put("faultType", faultType);
        } else {
            result.put("success", false);
            result.put("message", "故障类型不存在");
        }
        return result;
    }
    /**
     * 报修统计页面
     */
    @GetMapping("/statistics")
    public String statisticsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/statistics";
    }

    /**
     * 获取报修统计数据
     */
    @GetMapping("/statistics/data")
    @ResponseBody
    public Map<String, Object> getStatisticsData(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Map<String, Object> params = new HashMap<>();
        return adminService.getRepairStatistics(params);
    }

    /**
     * 维修人员管理页面
     */
    @GetMapping("/repairmen")
    public String repairmanManagementPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/repairmen";
    }

    /**
     * 获取维修人员列表数据
     */
    @GetMapping("/repairmen/data")
    @ResponseBody
    public IPage<User> getRepairmenData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nickname) {

        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Page<User> page = new Page<>(current, size);
        return adminService.getRepairmanList(page, nickname, null);
    }

    /**
     * 添加维修人员
     */
    @PostMapping("/repairmen")
    @ResponseBody
    public Map<String, Object> addRepairman(@RequestBody User user, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        // 设置角色为维修人员
        user.setRole("REPAIRMAN");
        return adminService.addUser(user);
    }

    /**
     * 更新维修人员信息
     */
    @PutMapping("/repairmen") // 核心修改：把/repairman 改成 /repairmen（复数）
    @ResponseBody
    public Map<String, Object> updateRepairman(@RequestBody User user, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        // 确保角色是维修人员
        user.setRole("REPAIRMAN");
        return adminService.updateUser(user);
    }
    /**
     * 删除维修人员
     */
    @DeleteMapping("/repairmen/{id}")
    @ResponseBody
    public Map<String, Object> deleteRepairman(@PathVariable Long id, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.deleteUser(id);
    }

    /**
     * 获取维修人员信息
     */
    @GetMapping("/repairman/{id}")
    @ResponseBody
    public Map<String, Object> getRepairman(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        User repairman = userMapper.selectById(id);
        Map<String, Object> result = new HashMap<>();
        if (repairman != null && "REPAIRMAN".equals(repairman.getRole())) {
            result.put("success", true);
            result.put("repairman", repairman);
        } else {
            result.put("success", false);
            result.put("message", "维修人员不存在");
        }
        return result;
    }

    /**
     * 禁用/启用维修人员
     */
    @PutMapping("/repairman/{id}/status")
    @ResponseBody
    public Map<String, Object> toggleRepairmanStatus(@PathVariable Long id,
                                                     @RequestParam Integer status,
                                                     HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.toggleUserStatus(id, status);
    }

    /**
     * 导出报修数据
     */
    @GetMapping("/export")
    @ResponseBody
    public List<RepairOrder> exportRepairData(HttpSession session,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String startDate,
                                           @RequestParam(required = false) String endDate) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Map<String, Object> params = new HashMap<>();
        if (status != null) params.put("status", status);
        if (startDate != null) params.put("startDate", startDate);
        if (endDate != null) params.put("endDate", endDate);

        return adminService.exportRepairData(params);
    }

    /**
     * 全部报修页面
     */
    @GetMapping("/all-repairs")
    public String allRepairsPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "admin/all-repairs";
    }

    /**
     * 获取所有报修记录数据
     */
    @GetMapping("/all-repairs/data")
    @ResponseBody
    public IPage<RepairOrder> getAllRepairsData(
            HttpSession session,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) Long faultTypeId,
            @RequestParam(required = false) Long repairmanId,
            @RequestParam(required = false) String search) {

        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return null;
        }

        Map<String, Object> params = new HashMap<>();
        if (status != null) params.put("status", status);
        if (locationId != null) params.put("locationId", locationId);
        if (faultTypeId != null) params.put("faultTypeId", faultTypeId);
        if (repairmanId != null) params.put("repairmanId", repairmanId);
        if (search != null) params.put("search", search);

        Page<RepairOrder> page = new Page<>(current, size);
        return adminService.getAllRepairOrders(page, params);
    }

    /**
     * 获取维修人员统计
     */
    @GetMapping("/repairmen/count")
    @ResponseBody
    public Map<String, Object> getRepairmenCount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        return adminService.getRepairmenStatistics();
    }

    /**
     * 分配维修人员
     */
    @PostMapping("/repairs/{id}/assign")
    @ResponseBody
    public Map<String, Object> assignRepairman(@PathVariable Long id,
                                             @RequestBody Map<String, Object> requestBody,
                                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "权限不足");
            return result;
        }

        Long repairmanId = requestBody.get("repairmanId") != null ?
            Long.valueOf(requestBody.get("repairmanId").toString()) : null;

        return adminService.assignRepairman(id, repairmanId);
    }
}