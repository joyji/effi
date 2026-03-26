package com.rosino.cm.effi.layer.dal.mapper.rosino.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 指标方案版本表 Mapper 接口
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Mapper
public interface MetricSchemeMapper extends BaseMapper<MetricSchemeDO> {

    /**
     * 查询指定角色类型的最新已发布方案
     */
    default MetricSchemeDO selectLatestPublished(String roleType) {
        return selectOne(new LambdaQueryWrapper<MetricSchemeDO>()
                .eq(MetricSchemeDO::getRoleType, roleType)
                .eq(MetricSchemeDO::getStatus, "PUBLISHED")
                .orderByDesc(MetricSchemeDO::getVersion)
                .last("LIMIT 1"));
    }
}
