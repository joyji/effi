package com.rosino.cm.effi.layer.job.user;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.rosino.cm.effi.layer.client.infra.InfraHolidayClientService;
import com.rosino.cm.effi.layer.client.third.ThirdCheckInDataClientService;
import com.rosino.cm.effi.layer.dal.config.AttendanceRuleProperties;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyAttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.AttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyAttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.AttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserAttendanceDetailMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAttendanceDetailDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.spholdingfl.base.interf.facade.external.feign.dto.internal.checkin.ShrCheckInInfoDTO;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-18 18:10
 * @Description： 用户考勤数据跑批
 */
@Slf4j
@Component
public class UserAttendanceJob {

    @Autowired
    private ThirdCheckInDataClientService thirdCheckInDataClientService;

    @Autowired
    private AttendanceRuleProperties attendanceRuleProperties;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AttendanceRecordMapper attendanceRecordMapper;

    @Autowired
    private FyAttendanceRecordMapper fyAttendanceRecordMapper;

    @Autowired
    private InfraHolidayClientService infraHolidayClientService;

    @Autowired
    private UserAttendanceDetailMapper userAttendanceDetailMapper;

    @XxlJob("userAttendanceJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始考勤数据同步<<<<<");
        log.info(">>>>>开始考勤数据同步<<<<<---{}", new Date());

        //先获取人员
        String param = XxlJobHelper.getJobParam(); // 获取参数
        try {
            List<UserDO> users = userMapper.selectListByDeptId(attendanceRuleProperties.getDeptId());
            JSONObject jsonObject = null;
            String startTime = null;
            String endTime = null;

            // 判断参数是否为空
            if (param != null && !param.trim().isEmpty()) {
                try {
                    jsonObject = JSONObject.parseObject(param);
                } catch (Exception e) {
                    log.warn("参数解析失败，将使用默认时间范围: {}", e.getMessage());
                }
            }
            // 如果jsonObject为空或没有startTime/endTIme，则使用默认值
            if (jsonObject == null) {
                // 默认startTime为前1天
                startTime = LocalDate.now().minusDays(1).toString();
                // 默认endTime为今天
                endTime = LocalDate.now().toString();
            } else {
                startTime = jsonObject.getString("startTime");
                endTime = jsonObject.getString("endTime");
            }
            List<Long> oneIds = users.stream()
                    .map((user -> Long.valueOf(user.getOneId())))
                    .collect(Collectors.toList());
            // 替换原有的 shrCheckInInfoDTOS 相关代码
            LocalDate start = LocalDate.parse(startTime);
            LocalDate end = LocalDate.parse(endTime);
            int totalProcessed = 0;

            for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                String currentDate = date.toString();
                String startDate = date.minusDays(1).toString();
                String endDate = date.plusDays(1).toString();
                try {
                    List<ShrCheckInInfoDTO> dailyCheckInData = thirdCheckInDataClientService
                            .getUserCheckInDataByDate(oneIds, startDate, endDate);

                    Map<Long, ShrCheckInInfoDTO> map = dailyCheckInData.stream().collect(Collectors.toMap(
                            ShrCheckInInfoDTO::getUserId,
                            dto -> dto,
                            (existing, replacement) -> replacement // 若有重复key，保留后者
                    ));
                    for (Long oneId : oneIds) {
                        ShrCheckInInfoDTO shrCheckInInfoDTO = map.get(oneId);
                        processDailyAttendanceData(oneId, shrCheckInInfoDTO, currentDate);
                    }

                } catch (Exception e) {
                    log.error("处理{}的考勤数据异常：{}", currentDate, e.getMessage(), e);
                    // 可以选择继续处理其他日期或中断
                }
            }

            log.info(">>>>>考勤数据同步完成<<<<<, 共计处理{}条", totalProcessed);


            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束考勤数据同步<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束考勤数据同步<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("考勤数据同步异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }
    }

    private void processDailyAttendanceData(Long oneId, ShrCheckInInfoDTO dto, String currentDate) {
        AttendanceRecordDO recordDO = new AttendanceRecordDO();
        LocalDate today = LocalDate.parse(currentDate);
        UserDO userDO = userMapper.selectByOneId(oneId);
        //判断是否入职或者是否离职
        // 判断是否在入职日期之后（包含入职当天）以及在离职日期之前（包含离职日期当天）
        LocalDate joinDate = userDO.getJoinDate();
        LocalDate leaveDate = userDO.getLeaveDate();

        boolean isAfterJoinDate = joinDate != null && today.compareTo(joinDate) >= 0;
        boolean isBeforeLeaveDate = leaveDate == null || today.compareTo(leaveDate) <= 0;

        if (!isAfterJoinDate || !isBeforeLeaveDate) {
            return;
        }

        // 1. 先保存考勤明细数据到数据库，确保明细表是最新的
        if (dto != null && CollectionUtil.isNotEmpty(dto.getCheckDetailDTOList())) {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (ShrCheckInInfoDTO.CheckDetailDTO detailDTO : dto.getCheckDetailDTOList()) {
                if (detailDTO == null || StringUtils.isBlank(detailDTO.getCheckinTime())) {
                    continue;
                }

                UserAttendanceDetailDO detailDO = new UserAttendanceDetailDO();
                detailDO.setOneId(detailDTO.getUserId());

                // 解析日期
                if (StringUtils.isNotBlank(detailDTO.getRecDate())) {
                    detailDO.setRecDate(LocalDate.parse(detailDTO.getRecDate(), dateFormatter));
                }

                // 解析打卡时间
                LocalDateTime checkinTime = LocalDateTime.parse(detailDTO.getCheckinTime(), dateTimeFormatter);
                detailDO.setCheckinTime(checkinTime);

                // 根据 oneId、日期、打卡时间判断是否已存在，避免重复插入
                UserAttendanceDetailDO existingDetail = userAttendanceDetailMapper.selectByOneIdAndDateAndTime(
                        detailDO.getOneId(), detailDO.getRecDate(), detailDO.getCheckinTime());

                if (existingDetail == null) {
                    userAttendanceDetailMapper.insert(detailDO);
                }
            }
        }

        // 2. 根据 03:00 逻辑确定上班卡和下班卡
        LocalDateTime clockInTime = null;
        LocalDateTime clockOutTime = null;

        if (dto != null && CollectionUtil.isNotEmpty(dto.getCheckDetailDTOList())) {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime rangeStart = today.atTime(3, 0, 0);
            LocalDateTime rangeEnd = today.plusDays(1).atTime(3, 0, 0);

            List<LocalDateTime> validTimes = dto.getCheckDetailDTOList().stream()
                    .filter(detail -> {
                        // 过滤条件1: 确保打卡时间在当天03:00到次日03:00之间
                        if (StringUtils.isBlank(detail.getCheckinTime())) {
                            return false;
                        }
                        LocalDateTime checkinTime = LocalDateTime.parse(detail.getCheckinTime(), dateTimeFormatter);
                        return !checkinTime.isBefore(rangeStart) && checkinTime.isBefore(rangeEnd);
                    })
                    .map(detail -> LocalDateTime.parse(detail.getCheckinTime(), dateTimeFormatter))
                    .sorted()
                    .collect(Collectors.toList());

            if (!validTimes.isEmpty()) {
                clockInTime = validTimes.get(0);
                clockOutTime = validTimes.get(validTimes.size() - 1);
            }
        }

        // 3. 处理考勤主表逻辑
        recordDO.setUserId(userDO.getUserCode());
        recordDO.setOneId(oneId);
        recordDO.setUserName(userDO.getUserName());
        recordDO.setAttendanceDate(today);
        boolean isWorkDay = infraHolidayClientService.isWorkday(today.atStartOfDay());

        if (isWorkDay) {
            recordDO.setAttendanceType(0);
            recordDO.setPlanDuration(BigDecimal.valueOf(7.5));
            recordDO.setBillingDays(BigDecimal.valueOf(1));
            recordDO.setAttendanceDays(BigDecimal.valueOf(1));
        } else {
            recordDO.setAttendanceType(1);
            recordDO.setPlanDuration(BigDecimal.valueOf(0));
            recordDO.setBillingDays(BigDecimal.valueOf(0));
            recordDO.setAttendanceDays(BigDecimal.valueOf(0));
            recordDO.setAttendanceStatus(0);
        }

        if (clockInTime == null && isWorkDay) {
            // 没有有效打卡且是工作日
            recordDO.setAttendanceStatus(-1);
        } else if (clockInTime != null) {
            recordDO.setClockInTime(clockInTime);
            recordDO.setActualClockInTime(clockInTime);
            recordDO.setClockOutTime(clockOutTime);
            recordDO.setActualClockOutTime(clockOutTime);

            if (!isWorkDay) {
                // 非工作日有打卡
                long workNanos = clockOutTime.toLocalTime().toNanoOfDay() - clockInTime.toLocalTime().toNanoOfDay();
                // 跨天处理：如果是跨天，不能简单用 toLocalTime().toNanoOfDay()
                long seconds = java.time.Duration.between(clockInTime, clockOutTime).getSeconds();
                double workHours = (double) seconds / 3600.0 - 1.0;
                recordDO.setActualDuration(BigDecimal.valueOf(Math.max(0, workHours)));
                recordDO.setAttendanceStatus(0);
            } else {
                // 工作日有打卡
                // 定义标准上班时间和下班时间 (基于 today，因为考勤日期是 today)
                LocalDateTime standardStartTime = today.atTime(9, 0);
                LocalDateTime standardStartTimeBefore16 = today.atTime(9, 10);
                LocalDateTime lateThreshold = today.atTime(10, 0);
                LocalDateTime standardEndTime = today.atTime(17, 30);
                LocalDateTime earlyThreshold = today.atTime(16, 30);

                LocalDate changeDate = LocalDate.of(2025, 9, 15);

                // 迟到判断
                boolean isLate = false;
                if (today.isAfter(changeDate)) {
                    if (clockInTime.isAfter(standardStartTime) && clockInTime.isBefore(lateThreshold) && clockOutTime.isAfter(standardEndTime)) {
                        isLate = true;
                    }
                } else {
                    if (clockInTime.isAfter(standardStartTimeBefore16) && clockInTime.isBefore(lateThreshold) && clockOutTime.isAfter(standardEndTime)) {
                        isLate = true;
                    }
                }

                if (isLate) {
                    recordDO.setAttendanceStatus(1); // 迟到
                } else if (clockInTime.isBefore(standardStartTime) && clockOutTime.isBefore(standardEndTime) && clockOutTime.isAfter(earlyThreshold)) {
                    // 早退判断
                    recordDO.setAttendanceStatus(2); // 早退
                } else if ((today.isAfter(changeDate) && clockInTime.isBefore(standardStartTime) && clockOutTime.isAfter(standardEndTime))
                        || (!today.isAfter(changeDate) && clockInTime.isBefore(standardStartTimeBefore16) && clockOutTime.isAfter(standardEndTime))) {
                    // 正常情况
                    recordDO.setAttendanceStatus(0); // 正常
                } else {
                    recordDO.setAttendanceStatus(-1); // 异常数据
                }

                // 计算时长
                long seconds = java.time.Duration.between(clockInTime, clockOutTime).getSeconds();
                double workHours = (double) seconds / 3600.0 - 1.0;
                recordDO.setActualDuration(BigDecimal.valueOf(Math.max(0, workHours)));
            }
        }

        // 4. 持久化到主表
        recordDO.setRecordType(0);
        AttendanceRecordDO dbRecord = attendanceRecordMapper.selectByUserIdAndDate(recordDO.getUserId(), recordDO.getAttendanceDate());
        if (dbRecord != null) {
            recordDO.setId(dbRecord.getId());
            attendanceRecordMapper.updateById(recordDO);
        } else {
            attendanceRecordMapper.insert(recordDO);
        }

        FyAttendanceRecordDO fyRecordDO = new FyAttendanceRecordDO();
        BeanUtils.copyProperties(recordDO, fyRecordDO);
        FyAttendanceRecordDO fyDbRecord = fyAttendanceRecordMapper.selectByUserIdAndDate(recordDO.getUserId(), recordDO.getAttendanceDate());
        if (fyDbRecord != null) {
            fyRecordDO.setId(fyDbRecord.getId());
            fyAttendanceRecordMapper.updateById(fyRecordDO);
        } else {
            fyRecordDO.setId(null);
            fyAttendanceRecordMapper.insert(fyRecordDO);
        }
    }


    public static void main1(String[] args) {
        LocalDate date = LocalDate.of(2025, 9, 15);
        LocalDate today = LocalDate.of(2025, 5, 06);

        LocalDateTime clockInTime = LocalDateTime.of(2025, 5, 6, 8, 56, 26);
        LocalDateTime clockOutTime = LocalDateTime.of(2025, 5, 6, 9, 15, 27);

        //2025-05-06 08:56:26	2025-05-06 09:15:27
        LocalDateTime standardStartTime = clockInTime.toLocalDate().atTime(9, 0);  // 上午9点
        LocalDateTime standardStartTime1 = clockInTime.toLocalDate().atTime(9, 10);  // 上午9点10分 2025.09.16之前
        LocalDateTime lateThreshold = clockInTime.toLocalDate().atTime(10, 0);    // 上午10点
        LocalDateTime standardEndTime = clockOutTime.toLocalDate().atTime(17, 30); // 下午5点半
        LocalDateTime earlyThreshold = clockOutTime.toLocalDate().atTime(16, 30);

        boolean before = clockInTime.isBefore(standardStartTime1);// 9:00前打卡
        boolean after = clockOutTime.isAfter(standardEndTime);
        boolean after1 = today.isAfter(date);
    }


}
