package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateIndexDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 方云 - 绩效方案指标得分记录 Mapper
 */
@Mapper
@DS("fangyun")
public interface FyBasicSchemeCalculateIndexMapper extends BaseMapper<FyBasicSchemeCalculateIndexDO> {

    /**
     * 按计算明细ID查询该员工的所有指标得分
     */
    default List<FyBasicSchemeCalculateIndexDO> selectByCalculateDetailId(String calculateDetailId) {
        return selectList(new LambdaQueryWrapper<FyBasicSchemeCalculateIndexDO>()
                .eq(FyBasicSchemeCalculateIndexDO::getCalculateDetailId, calculateDetailId));
    }

    /**
     * 按计算明细ID和指标ID查询单条得分记录
     */
    default FyBasicSchemeCalculateIndexDO selectByDetailIdAndIndexId(String calculateDetailId, String indexId) {
        return selectOne(new LambdaQueryWrapper<FyBasicSchemeCalculateIndexDO>()
                .eq(FyBasicSchemeCalculateIndexDO::getCalculateDetailId, calculateDetailId)
                .eq(FyBasicSchemeCalculateIndexDO::getIndexId, indexId)
                .last("LIMIT 1"));
    }

    /**
     * 按计算记录ID查询所有指标得分（跨明细汇总用）
     */
    default List<FyBasicSchemeCalculateIndexDO> selectByCalculateId(String schemeCalculateId) {
        return selectList(new LambdaQueryWrapper<FyBasicSchemeCalculateIndexDO>()
                .eq(FyBasicSchemeCalculateIndexDO::getSchemeCalculateId, schemeCalculateId));
    }
}
