package com.campus.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.repair.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户数据访问层（Mapper）
 *
 * @Mapper：告诉 MyBatis 这是一个 Mapper 接口，会为其创建代理实现
 * BaseMapper<User>：继承 BaseMapper 获得强大的 CRUD 功能，如：
 * - save：保存
 * - getById：根据ID查询
 * - updateById：根据ID更新
 * - deleteById：根据ID删除
 * - list：查询所有
 * - page：分页查询
 * 等等30+种方法
 *
 * 这样你不需要写任何 SQL 语句，直接调用这些方法就能操作数据库
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 执行原生SQL
     */
    void executeSql(@Param("sql") String sql);

    /**
     * 查询测试字段（用于检查字段是否存在）
     */
    String selectTestColumn();

    /**
     * 检查字段是否存在
     */
    Integer checkColumnExists(@Param("sql") String sql);

    /**
     * 获取表名用于元数据查询
     */
    String selectTableNameForMetaData();
}