package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserJobDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserJobMapper extends BaseMapper<UserJobDO> {
    default int deleteByUserId(Long id) {
        return delete(new LambdaQueryWrapper<UserJobDO>()
                .eq(UserJobDO::getUserId, id));
    }
}
