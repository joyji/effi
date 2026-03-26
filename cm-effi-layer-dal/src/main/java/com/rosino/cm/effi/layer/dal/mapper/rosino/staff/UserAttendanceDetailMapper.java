package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAttendanceDetailDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-22
 * @Description: 用户考勤明细 Mapper 接口
 */
@Mapper
public interface UserAttendanceDetailMapper extends BaseMapper<UserAttendanceDetailDO> {

    /**
     * 根据 oneId、日期和打卡时间查询记录
     */
    default UserAttendanceDetailDO selectByOneIdAndDateAndTime(Long oneId, LocalDate recDate, LocalDateTime checkinTime) {
        return selectOne(new LambdaQueryWrapper<UserAttendanceDetailDO>()
                .eq(UserAttendanceDetailDO::getOneId, oneId)
                .eq(UserAttendanceDetailDO::getRecDate, recDate)
                .eq(UserAttendanceDetailDO::getCheckinTime, checkinTime));
    }
}
