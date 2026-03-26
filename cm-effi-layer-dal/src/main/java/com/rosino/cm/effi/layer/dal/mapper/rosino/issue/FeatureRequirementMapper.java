package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.FeatureRequirementDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 特性需求表 Mapper 接口
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Mapper
public interface FeatureRequirementMapper extends BaseMapper<FeatureRequirementDO> {

    default List<FeatureRequirementDO> selectByParntIdList(List<Long> epicIdList){
        return selectList(new LambdaQueryWrapper<FeatureRequirementDO>()
                .in(FeatureRequirementDO::getParentId, epicIdList));
    }
}
