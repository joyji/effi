package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-18
 * @Description：考勤数据表实体类
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
@TableName("t_cmel_attendance_record")
@KeySequence("t_cmel_attendance_record_id_seq")
@EqualsAndHashCode(callSuper = true)
public class AttendanceRecordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户ID
     */
    private Long oneId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 考勤日期
     */
    private LocalDate attendanceDate;

    /**
     * 实际出勤工时 单位为h
     */
    private BigDecimal actualDuration;

    /**
     * 应出勤工时 单位为h 默认为7.5
     */
    private BigDecimal planDuration;

    /**
     * 考勤状态
     * 0: 正常, 1: 迟到, 2: 早退,  -1:异常数据
     */
    private Integer attendanceStatus;

    //请假类型
    private String leaveType;

    /**
     * 考勤类型
     * 0: 工作日, 1:  节假日
     */
    private Integer attendanceType;

    /**
     * 上班打卡时间
     */
    private LocalDateTime clockInTime;

    /**
     * 下班打卡时间
     */
    private LocalDateTime clockOutTime;


    /**
     * 上班打卡时间
     */
    private LocalDateTime actualClockInTime;

    /**
     * 下班打卡时间
     */
    private LocalDateTime actualClockOutTime;

    /**
     * 类型
     * 0: 正常打卡, 1: 请假  2：补卡 3: 调休 4：公出
     */
    private Integer recordType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 计费天数
     */
    private BigDecimal billingDays;

    /**
     * 应出勤天数
     */
    private BigDecimal attendanceDays;

}

