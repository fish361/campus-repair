package com.campus.repair.service;

import com.campus.repair.entity.Location;

import java.util.List;

/**
 * 楼宇服务接口
 */
public interface LocationService {

    /**
     * 获取所有楼宇列表
     */
    List<Location> getAllLocations();

    /**
     * 根据ID获取楼宇信息
     */
    Location getLocationById(Long id);

    /**
     * 根据楼宇编码获取楼宇信息
     */
    Location getLocationByCode(String buildingCode);

    /**
     * 添加楼宇
     */
    boolean addLocation(Location location);

    /**
     * 更新楼宇信息
     */
    boolean updateLocation(Location location);

    /**
     * 删除楼宇
     */
    boolean deleteLocation(Long id);

    /**
     * 启用/禁用楼宇
     */
    boolean toggleLocationStatus(Long id, Integer status);
}