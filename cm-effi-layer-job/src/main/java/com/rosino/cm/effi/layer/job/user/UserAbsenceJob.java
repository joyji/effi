package com.rosino.cm.effi.layer.job.user;

import com.alibaba.fastjson.JSONObject;
import com.rosino.cm.effi.layer.dal.config.AttendanceRuleProperties;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyAttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.AttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAbsenceDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyAttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.AttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserAbsenceMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-04 17:55
 * @Description：
 */
@Slf4j
@Component
public class UserAbsenceJob {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AttendanceRuleProperties attendanceRuleProperties;

    @Autowired
    private AttendanceRecordMapper attendanceRecordMapper;

    @Autowired
    private UserAbsenceMapper userAbsenceMapper;

    @Autowired
    private FyAttendanceRecordMapper fyAttendanceRecordMapper;

    @XxlJob("userAbsenceJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始处理假单数据<<<<<");
        log.info(">>>>>开始处理假单数据<<<<<---{}", new Date());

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
                // 默认startTime为前30天
                startTime = LocalDate.now().minusDays(30).toString();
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

            List<AttendanceRecordDO> attendanceRecordDOS = attendanceRecordMapper.selectWithDateRange(start, end);

            for (AttendanceRecordDO attendanceRecordDO : attendanceRecordDOS) {

                String userId = attendanceRecordDO.getUserId();
                LocalDate attendanceDate = attendanceRecordDO.getAttendanceDate();

                //假单数据
                List<UserAbsenceDO> absenceList = userAbsenceMapper.selectWithUserIdAndDate(userId, attendanceDate);
                if (absenceList != null && !absenceList.isEmpty()) {
                    LocalDateTime standardStartTime = attendanceDate.atTime(9, 0);  // 上午9点
                    LocalDateTime standardEndTime = attendanceDate.atTime(17, 30);
                    LocalDateTime standardEndTime1 = attendanceDate.atTime(18, 00);

                    LocalDateTime afterStartTime = attendanceDate.atTime(13, 00);
                    LocalDateTime morningEndTime = attendanceDate.atTime(12, 00);

                    for (UserAbsenceDO absence : absenceList) {
                        attendanceRecordDO.setLeaveType(absence.getAbsenceType());
                        if (absence.getAbsenceType().equals("补签卡")) {
                            //有一种是放假我请假了但是又统一补卡了，这种不算，
                            if (attendanceRecordDO.getActualClockInTime() != null && attendanceRecordDO.getActualClockOutTime() != null) {
                                if (absence.getEndTime().compareTo(standardStartTime) == 0) {
                                    attendanceRecordDO.setClockInTime(absence.getStartTime());
                                }
                                if (absence.getEndTime().compareTo(standardEndTime) == 0 || absence.getEndTime().compareTo(standardEndTime1) == 0) {
                                    attendanceRecordDO.setClockOutTime(absence.getEndTime());
                                }
                                attendanceRecordDO.setRecordType(2);
                                attendanceRecordDO.setAttendanceStatus(0);

                                long workNanos = java.time.Duration.between(attendanceRecordDO.getClockInTime(), attendanceRecordDO.getClockOutTime()).getSeconds();
                                // 转换为小时并减去1小时休息时间
                                double workHours = (double) workNanos / 3600.0 - 1.0;
                                // 确保不会出现负数
                                attendanceRecordDO.setActualDuration(BigDecimal.valueOf(Math.max(0, workHours)));
                                
                                // 补卡视为全天在岗
                                attendanceRecordDO.setBillingDays(BigDecimal.valueOf(1));
                                attendanceRecordDO.setAttendanceDays(BigDecimal.valueOf(1));
                            }
                        } else {
                            if (absence.getAbsenceType().equals("调休")){
                                attendanceRecordDO.setRecordType(3);
                            }else{
                                attendanceRecordDO.setRecordType(1);
                            }
                            //全天请假
                            if (absence.getStartTime().compareTo(standardStartTime) <= 0 && absence.getEndTime().compareTo(standardEndTime) >= 0) {
                                attendanceRecordDO.setPlanDuration(BigDecimal.valueOf(0));
                                attendanceRecordDO.setAttendanceDays(BigDecimal.valueOf(0));
                                attendanceRecordDO.setAttendanceStatus(0);
                                attendanceRecordDO.setActualDuration(BigDecimal.valueOf(0));
                                // 调休计费天数为1，普通请假为0
                                if (absence.getAbsenceType().equals("调休")) {
                                    attendanceRecordDO.setBillingDays(BigDecimal.valueOf(1));
                                } else {
                                    attendanceRecordDO.setBillingDays(BigDecimal.valueOf(0));
                                }
                            } else {
                                //下午请假
                                if (absence.getStartTime().compareTo(standardStartTime) > 0) {
                                    attendanceRecordDO.setPlanDuration(BigDecimal.valueOf(3));
                                } else {
                                    //上午请假
                                    attendanceRecordDO.setPlanDuration(BigDecimal.valueOf(4.5));
                                }
                                attendanceRecordDO.setAttendanceDays(BigDecimal.valueOf(0.5));
                                
                                // 调休计费天数为1，半天请假为0.5
                                if (absence.getAbsenceType().equals("调休")) {
                                    attendanceRecordDO.setBillingDays(BigDecimal.valueOf(1));
                                } else {
                                    attendanceRecordDO.setBillingDays(BigDecimal.valueOf(0.5));
                                }

                                //特殊场景 有人一天分了两个假单
                                if (attendanceRecordDO.getClockOutTime() != null && attendanceRecordDO.getClockInTime() != null) {
                                    long workNanos = java.time.Duration.between(attendanceRecordDO.getClockInTime(), attendanceRecordDO.getClockOutTime()).getSeconds();
                                    // 请假半天不用减去一小时
                                    double workHours = (double) workNanos / 3600.0;
                                    // 确保不会出现负数
                                    attendanceRecordDO.setActualDuration(BigDecimal.valueOf(Math.max(0, workHours)));
                                    attendanceRecordDO.setAttendanceStatus(0);
                                }

                            }

                        }

                    }

                }


                FyAttendanceRecordDO fyRecordDO = new FyAttendanceRecordDO();

                BeanUtils.copyProperties(attendanceRecordDO, fyRecordDO);

                AttendanceRecordDO dbRecord = attendanceRecordMapper.selectByUserIdAndDate(attendanceRecordDO.getUserId(), attendanceRecordDO.getAttendanceDate());
                FyAttendanceRecordDO fyDbRecord = fyAttendanceRecordMapper.selectByUserIdAndDate(attendanceRecordDO.getUserId(), attendanceRecordDO.getAttendanceDate());

                if (dbRecord != null) {
                    attendanceRecordDO.setId(dbRecord.getId());
                    attendanceRecordMapper.updateById(attendanceRecordDO);
                } else {
                    attendanceRecordMapper.insert(attendanceRecordDO);
                }

                if (fyDbRecord != null) {
                    fyRecordDO.setId(fyDbRecord.getId());
                    fyAttendanceRecordMapper.updateById(fyRecordDO);
                } else {
                    fyRecordDO.setId(null);
                    fyAttendanceRecordMapper.insert(fyRecordDO);
                }
            }
            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束处理假单数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束处理假单数据<<<<<");
            XxlJobHelper.handleSuccess();

        } catch (Exception e) {
            log.error("处理假单数据异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }


}

