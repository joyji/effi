package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyDeptDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("fangyun")
public interface FyDeptMapper extends BaseMapper<FyDeptDO> {
    default FyDeptDO selectByDeptId(String id){
        return selectOne(new LambdaQueryWrapper<FyDeptDO>()
                .eq(FyDeptDO::getId, id));
    }
}
