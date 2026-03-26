package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-22 16:13
 * @Description：
 */
@Data
@TableName("t_cmel_user_attendance_detail")
@KeySequence("t_cmel_user_attendance_detail_id_seq")
public class UserAttendanceDetailDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long oneId;

    private LocalDate recDate;

    private LocalDateTime checkinTime;

}
