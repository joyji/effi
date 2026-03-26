package com.rosino.cm.effi.layer.dal.mapper.rosino.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.TaskMetricScoreDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper // Use MyBatis annotation to define a mapper interface for database operations
public interface TaskMetricScoreMapper extends BaseMapper<TaskMetricScoreDO> {

    default List<TaskMetricScoreDO> selectByTaskId(Long taskId) {
        return selectList(new LambdaQueryWrapper<TaskMetricScoreDO>()
                .eq(TaskMetricScoreDO::getTaskId, taskId));
    }

    default void deleteByTaskId(Long taskId) {
        delete(new LambdaQueryWrapper<TaskMetricScoreDO>()
                .eq(TaskMetricScoreDO::getTaskId, taskId));
    }
}

