package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 15:04
 * @Description：OA打卡记录实体
 */
@Data
@TableName("t_cmel_oa_record")
@KeySequence("t_cmel_oa_record_id_seq")
public class OARecordDO {

    @TableId
    private Long id;

    // A列-考勤日期
    private LocalDate attendanceDate;

    // B列-上班卡
    private LocalDateTime clockInTime;

    // C列-下班卡
    private LocalDateTime clockOutTime;

    // D列-用户ID(OneID)
    private String oneId;

}
