package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyAbsenceDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-06 13:38
 * @Description：
 */
@Mapper
@DS("fangyun")
public interface FyAbsenceMapper extends BaseMapper<FyAbsenceDO> {

    @Select("truncate table  t_cmel_user_absence")
    void truncateTable();
}
