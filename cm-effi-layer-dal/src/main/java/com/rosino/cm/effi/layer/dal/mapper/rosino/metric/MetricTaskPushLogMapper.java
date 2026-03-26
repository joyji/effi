package com.rosino.cm.effi.layer.dal.mapper.rosino.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricTaskPushLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MetricTaskPushLogMapper extends BaseMapper<MetricTaskPushLogDO> {

    default MetricTaskPushLogDO selectByTaskIdAndPeriod(Long taskId, String period) {
        return selectOne(new LambdaQueryWrapper<MetricTaskPushLogDO>()
                .eq(MetricTaskPushLogDO::getTaskId, taskId)
                .eq(MetricTaskPushLogDO::getPeriod, period)
                .orderByDesc(MetricTaskPushLogDO::getId)
                .last("limit 1"));
    }
}
