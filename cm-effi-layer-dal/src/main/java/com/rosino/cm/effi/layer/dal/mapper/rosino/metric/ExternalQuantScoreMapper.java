package com.rosino.cm.effi.layer.dal.mapper.rosino.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.ExternalQuantScoreDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ExternalQuantScoreMapper extends BaseMapper<ExternalQuantScoreDO> {

    default List<ExternalQuantScoreDO> selectByTaskId(Long taskId) {
        return selectList(new LambdaQueryWrapper<ExternalQuantScoreDO>()
                .eq(ExternalQuantScoreDO::getTaskId, taskId)
                .orderByDesc(ExternalQuantScoreDO::getUpdatedAt));
    }
}
