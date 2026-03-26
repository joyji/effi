package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.staff.FyUserInfoDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
@DS("fangyun")
public interface FyUserInfoMapper extends BaseMapper<FyUserInfoDO> {

    @Select("truncate table  t_cmel_user")
    void deleteAll();
}
