package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAProcessNodeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: OA流程节点数据 Mapper 接口
 */
@Mapper
public interface OAProcessNodeMapper extends BaseMapper<OAProcessNodeDO> {


    /**
     * 计算指定用户的平均审批时间（小时）
     * @param oneId 用户唯一标识
     * @return 平均审批时间（小时），如果没有符合条件的记录返回null
     */
    @Select("SELECT AVG(EXTRACT(EPOCH FROM (operate_time - receive_time))/3600) " +
            "FROM t_cmel_oa_process_node " +
            "WHERE one_id = #{oneId} " +
            "AND receive_time IS NOT NULL " +
            "AND operate_time IS NOT NULL")
    BigDecimal selectAverageApprovalTimeByOneId(@Param("oneId") String oneId);

    /**
     * 获取所有人的平均审批时间列表 (用于动态排名)
     */
    @Select("SELECT AVG(EXTRACT(EPOCH FROM (operate_time - receive_time))/3600) " +
            "FROM t_cmel_oa_process_node " +
            "WHERE receive_time IS NOT NULL AND operate_time IS NOT NULL " +
            "GROUP BY one_id")
    List<BigDecimal> selectAllUserAverageApprovalTimes();

}
