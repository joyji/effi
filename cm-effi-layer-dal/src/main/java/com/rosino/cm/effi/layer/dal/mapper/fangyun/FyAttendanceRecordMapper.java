package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyAttendanceRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

@Mapper
@DS("fangyun")
public interface FyAttendanceRecordMapper extends BaseMapper<FyAttendanceRecordDO> {

    default FyAttendanceRecordDO selectByUserIdAndDate(String userId, LocalDate attendanceDate){
        return selectOne(new LambdaQueryWrapper<FyAttendanceRecordDO>()
                .eq(FyAttendanceRecordDO::getUserId, userId)
                .eq(FyAttendanceRecordDO::getAttendanceDate, attendanceDate));
    }

}
