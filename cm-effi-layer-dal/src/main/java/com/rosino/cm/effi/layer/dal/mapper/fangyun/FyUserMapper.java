package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyUserDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("fangyun")
public interface FyUserMapper extends BaseMapper<FyUserDO> {
    default FyUserDO selectByOneId(String accountId) {
        return selectOne(new LambdaQueryWrapper<FyUserDO>()
                .eq(FyUserDO::getId, accountId));
    }
}
