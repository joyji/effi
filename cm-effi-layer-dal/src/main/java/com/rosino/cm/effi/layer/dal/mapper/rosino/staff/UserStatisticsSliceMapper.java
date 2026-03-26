package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserStatisticsSliceDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserStatisticsSliceMapper extends BaseMapper<UserStatisticsSliceDO> {
    default UserStatisticsSliceDO selectByUserIdAndDate(String userCode, LocalDateTime yesterday){
        return  selectOne(new LambdaQueryWrapper<UserStatisticsSliceDO>()
                .eq(UserStatisticsSliceDO::getOwnerId, userCode)
                .eq(UserStatisticsSliceDO::getRegisterTime, yesterday));
    }

    default List<UserStatisticsSliceDO> selectByUserIdBetweenDate(String userCode, LocalDateTime startTime , LocalDateTime endTime){
        return  selectList(new LambdaQueryWrapper<UserStatisticsSliceDO>()
                .eq(UserStatisticsSliceDO::getOwnerId, userCode)
                .ge(UserStatisticsSliceDO::getRegisterTime, startTime)
                .lt(UserStatisticsSliceDO::getRegisterTime, endTime));
    }
}
