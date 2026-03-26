package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserReportCacheDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 年度账单缓存表 Mapper
 */
@Mapper
public interface UserReportCacheMapper extends BaseMapper<UserReportCacheDO> {

    default UserReportCacheDO selectByOneId(String oneId) {
        return selectOne(new LambdaQueryWrapper<UserReportCacheDO>()
                .eq(UserReportCacheDO::getOneId, oneId));
    }
}
