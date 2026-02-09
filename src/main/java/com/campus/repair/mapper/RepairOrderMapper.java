package com.campus.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.repair.entity.RepairOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报修单数据访问层（Mapper）
 *
 * @Mapper：告诉 MyBatis 这是一个 Mapper 接口，会为其创建代理实现
 * BaseMapper<RepairOrder>：继承 BaseMapper 获得强大的 CRUD 功能
 * 可以直接调用 save、update、delete、select 等方法操作 t_repair_order 表
 */
@Mapper
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {

}