package com.campus.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.repair.entity.Location;
import com.campus.repair.mapper.LocationMapper;
import com.campus.repair.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 楼宇服务实现类
 */
@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private LocationMapper locationMapper;

    @Override
    public List<Location> getAllLocations() {
        QueryWrapper<Location> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).orderByAsc("id");
        return locationMapper.selectList(queryWrapper);
    }

    @Override
    public Location getLocationById(Long id) {
        return locationMapper.selectById(id);
    }

    @Override
    public Location getLocationByCode(String buildingCode) {
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Location::getBuildingCode, buildingCode);
        return locationMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional
    public boolean addLocation(Location location) {
        // 检查楼宇编码是否已存在
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Location::getBuildingCode, location.getBuildingCode());
        if (locationMapper.selectCount(queryWrapper) > 0) {
            return false;
        }

        location.setStatus(1); // 默认启用
        return locationMapper.insert(location) > 0;
    }

    @Override
    @Transactional
    public boolean updateLocation(Location location) {
        Location existingLocation = locationMapper.selectById(location.getId());
        if (existingLocation == null) {
            return false;
        }

        // 检查楼宇编码是否被其他楼宇使用
        LambdaQueryWrapper<Location> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Location::getBuildingCode, location.getBuildingCode())
                   .ne(Location::getId, location.getId());
        if (locationMapper.selectCount(queryWrapper) > 0) {
            return false;
        }

        return locationMapper.updateById(location) > 0;
    }

    @Override
    @Transactional
    public boolean deleteLocation(Long id) {
        return locationMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean toggleLocationStatus(Long id, Integer status) {
        Location location = new Location();
        location.setId(id);
        location.setStatus(status);
        return locationMapper.updateById(location) > 0;
    }
}