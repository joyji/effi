package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateDetailDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 方云 - 绩效方案计算明细 Mapper
 */
@Mapper
@DS("fangyun")
public interface FyBasicSchemeCalculateDetailMapper extends BaseMapper<FyBasicSchemeCalculateDetailDO> {

    /**
     * 按计算记录ID查询所有明细（按员工维度，calculate_mode=1）
     */
    default List<FyBasicSchemeCalculateDetailDO> selectByCalculateId(String schemeCalculateId) {
        return selectList(new LambdaQueryWrapper<FyBasicSchemeCalculateDetailDO>()
                .eq(FyBasicSchemeCalculateDetailDO::getSchemeCalculateId, schemeCalculateId)
                .eq(FyBasicSchemeCalculateDetailDO::getCalculateMode, "1"));
    }

    /**
     * 按计算记录ID和员工编号查询明细
     */
    default FyBasicSchemeCalculateDetailDO selectByCalculateIdAndDataId(String schemeCalculateId, String dataId) {
        return selectOne(new LambdaQueryWrapper<FyBasicSchemeCalculateDetailDO>()
                .eq(FyBasicSchemeCalculateDetailDO::getSchemeCalculateId, schemeCalculateId)
                .eq(FyBasicSchemeCalculateDetailDO::getDataId, dataId)
                .last("LIMIT 1"));
    }
}
