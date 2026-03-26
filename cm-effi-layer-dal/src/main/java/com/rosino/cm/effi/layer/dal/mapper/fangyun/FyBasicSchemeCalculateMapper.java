package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 方云 - 绩效方案计算记录 Mapper
 */
@Mapper
@DS("fangyun")
public interface FyBasicSchemeCalculateMapper extends BaseMapper<FyBasicSchemeCalculateDO> {

    /**
     * 按方案ID和月度周期查询最新一条已完成的计算记录
     * time_type=1 表示月份，time_cycle 格式如 202601
     */
    default FyBasicSchemeCalculateDO selectLatestBySchemeAndMonth(String schemeId, String timeCycle) {
        return selectOne(new LambdaQueryWrapper<FyBasicSchemeCalculateDO>()
                .eq(FyBasicSchemeCalculateDO::getSchemeId, schemeId)
                .eq(FyBasicSchemeCalculateDO::getTimeType, "1")
                .eq(FyBasicSchemeCalculateDO::getTimeCycle, timeCycle)
                .eq(FyBasicSchemeCalculateDO::getCalculateStatus, "2")
                .eq(FyBasicSchemeCalculateDO::getDeleteFlag, "1")
                .orderByDesc(FyBasicSchemeCalculateDO::getFinishTime)
                .last("LIMIT 1"));
    }

    /**
     * 按方案ID和月度周期查询所有已完成计算记录（可能有多个版本）
     */
    default List<FyBasicSchemeCalculateDO> selectBySchemeAndMonth(String schemeId, String timeCycle) {
        return selectList(new LambdaQueryWrapper<FyBasicSchemeCalculateDO>()
                .eq(FyBasicSchemeCalculateDO::getSchemeId, schemeId)
                .eq(FyBasicSchemeCalculateDO::getTimeType, "1")
                .eq(FyBasicSchemeCalculateDO::getTimeCycle, timeCycle)
                .eq(FyBasicSchemeCalculateDO::getCalculateStatus, "2")
                .eq(FyBasicSchemeCalculateDO::getDeleteFlag, "1")
                .orderByDesc(FyBasicSchemeCalculateDO::getFinishTime));
    }
}
