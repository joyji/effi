package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.UserStoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserStoryMapper extends BaseMapper<UserStoryDO> {
    default List<UserStoryDO> selectByParntIdList(List<Long> featureIdList) {
        return selectList(new LambdaQueryWrapper<UserStoryDO>()
                .in(UserStoryDO::getParentId, featureIdList));
    }
}
