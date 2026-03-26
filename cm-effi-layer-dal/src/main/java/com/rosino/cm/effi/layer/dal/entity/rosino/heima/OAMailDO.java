package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description：邮件数据实体
 */
@Data
@TableName("t_cmel_oa_mail")
@KeySequence("t_cmel_oa_mail_id_seq")
public class OAMailDO {

    @TableId
    private Long id;

    // A列-用户ID(OneID)
    private String oneId;

    // B列-截至12.16日总计发送邮件数
    private String totalSendMailNum;

    // C列-工作日平均发送邮件数
    private String avgSendMailNum;

    // D列-最晚发送邮件时间
    private LocalDateTime latestSendTime;

    // E列-最早发送邮件时间
    private LocalDateTime earliestSendTime;

}
