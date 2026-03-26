package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 领导报表文案实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_cmel_leader_report")
@KeySequence("t_cmel_leader_report_id_seq")
public class LeaderReportDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * 用户唯一OneID
     */
    private String oneId;

    /**
     * 姓名
     */
    private String name;

    /**
     * P1固定文案
     */
    private String p1;

    /**
     * P2固定文案
     */
    private String p2;

    /**
     * P3固定文案
     */
    private String p3;

    /**
     * P4固定文案
     */
    private String p4;

    /**
     * P5固定文案
     */
    private String p5;

    /**
     * P6固定文案
     */
    private String p6;

    /**
     * P7固定文案
     */
    private String p7;

    /**
     * P8固定文案
     */
    private String p8;

}
