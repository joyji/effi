package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OARecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: OA打卡记录 Mapper 接口
 */
@Mapper
public interface OARecordMapper extends BaseMapper<OARecordDO> {
    
    /**
     * 查询用户一年内每天打卡时间最早的那一天（只比较时分秒）
     * 限制上班打卡时间大于5点
     *
     * @param oneId 用户ID
     * @return 一年内每天打卡时间最早的记录
     */
    default OARecordDO selectEarliestDailyClockInTimeInYear(String oneId) {
        // 按打卡时间的时分秒排序（只比较当天的时间部分），限制打卡时间大于5点
        return selectOne(new LambdaQueryWrapper<OARecordDO>()
                .eq(OARecordDO::getOneId, oneId)
                .isNotNull(OARecordDO::getClockInTime)
                // 限制上班打卡时间大于5点
                .apply("CAST(clock_in_time AS TIME) > '05:00:00'")
                // 按时间部分排序（时:分:秒）
                .last("ORDER BY CAST(clock_in_time AS TIME) ASC LIMIT 1"));
    }

    /**
     * 查询用户下班打卡时间最晚的那一天（只比较时分秒）
     * 隐藏逻辑：下班打卡时间可能是第二天凌晨（0点-5点），这种情况视为当天加班到很晚
     * 排序逻辑：凌晨0-5点的打卡时间视为最晚（加24小时处理），5点之后按正常时间排序
     *
     * @param oneId 用户ID
     * @return 下班打卡时间最晚的记录
     */
    default OARecordDO selectLatestDaily(String oneId) {
        // 使用CASE WHEN处理凌晨打卡的情况：
        // 如果打卡时间在0点-5点之间，视为第二天凌晨加班，时间上应该排在最后
        // 通过给凌晨时间加24小时来实现正确排序
        return selectOne(new LambdaQueryWrapper<OARecordDO>()
                .eq(OARecordDO::getOneId, oneId)
                .isNotNull(OARecordDO::getClockOutTime)
                // 限制上班打卡时间大于5点
                .apply("CAST(clock_out_time AS TIME) < '06:00:00'")
                // 按时间部分排序（时:分:秒）
                .last("ORDER BY CAST(clock_out_time AS TIME) DESC LIMIT 1"));
    }

    default OARecordDO selectLatestDaily1(String oneId) {
        // 使用CASE WHEN处理凌晨打卡的情况：
        // 如果打卡时间在0点-5点之间，视为第二天凌晨加班，时间上应该排在最后
        // 通过给凌晨时间加24小时来实现正确排序
        return selectOne(new LambdaQueryWrapper<OARecordDO>()
                .eq(OARecordDO::getOneId, oneId)
                .isNotNull(OARecordDO::getClockOutTime)
                // 限制上班打卡时间大于5点
                // 按时间部分排序（时:分:秒）
                .last("ORDER BY CAST(clock_out_time AS TIME) DESC LIMIT 1"));
    }

    /**
     * 查询用户指定时间段内的打卡次数
     */
    default int selectClockInCountInTimeRange(String oneId) {
        return Math.toIntExact(selectCount(new LambdaQueryWrapper<OARecordDO>()
                .eq(OARecordDO::getOneId, oneId)
                .isNotNull(OARecordDO::getClockInTime)
                .ge(OARecordDO::getAttendanceDate, LocalDate.of(2025, 1, 1))
                .le(OARecordDO::getAttendanceDate, LocalDate.of(2025, 12, 31))));
    }

    /**
     * 计算用户的加班次数
     * 加班定义：下班打卡时间在晚上20:00（8点）之后
     *
     * @param oneId 用户ID
     * @return 加班次数
     */
    default int selectOvertimeCount(String oneId) {
        return Math.toIntExact(selectCount(new LambdaQueryWrapper<OARecordDO>()
                .eq(OARecordDO::getOneId, oneId)
                .isNotNull(OARecordDO::getClockOutTime)
                // 下班打卡时间大于等于20:00:00
                .apply("CAST(clock_out_time AS TIME) >= '20:00:00'")));
    }

}
