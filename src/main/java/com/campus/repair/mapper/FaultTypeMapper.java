package com.campus.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.repair.entity.FaultType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 故障类型Mapper接口
 */
@Mapper
public interface FaultTypeMapper extends BaseMapper<FaultType> {

    /**
     * 获取所有有效的故障类型
     */
    @Select("SELECT * FROM t_fault_type WHERE status = 1 ORDER BY sort_order ASC, id ASC")
    List<FaultType> selectAllValid();

    /**
     * 根据类型编码获取故障类型
     */
    @Select("SELECT * FROM t_fault_type WHERE type_code = #{typeCode} AND status = 1")
    FaultType selectByTypeCode(String typeCode);
}