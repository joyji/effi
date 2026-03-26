package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.AttendanceRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecordDO> {
    default AttendanceRecordDO selectByUserIdAndDate(String userId, LocalDate attendanceDate) {
        return selectOne(new LambdaQueryWrapper<AttendanceRecordDO>()
                .eq(AttendanceRecordDO::getUserId, userId)
                .eq(AttendanceRecordDO::getAttendanceDate, attendanceDate));
    }

    default List<AttendanceRecordDO> selectWithDateRange(LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapper<AttendanceRecordDO>()
                .ne(AttendanceRecordDO::getAttendanceStatus, 0)
                .le(AttendanceRecordDO::getAttendanceDate, endDate)
                .ge(AttendanceRecordDO::getAttendanceDate, startDate));
    }

    default List<AttendanceRecordDO>  selectByUserIdBetweenDate(String userCode, LocalDateTime startDate, LocalDateTime endDate){
        return selectList(new LambdaQueryWrapper<AttendanceRecordDO>()
                .eq(AttendanceRecordDO::getUserId, userCode)
                .ge(AttendanceRecordDO::getAttendanceDate, startDate)
                .lt(AttendanceRecordDO::getAttendanceDate, endDate));
    }
}
