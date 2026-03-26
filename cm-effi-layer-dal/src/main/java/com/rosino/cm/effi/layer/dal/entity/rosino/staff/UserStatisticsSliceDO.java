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
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-17 19:08
 * @Description：
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
@TableName("t_cmel_user_statistics")
@KeySequence("t_cmel_user_statistics_id_seq")
@EqualsAndHashCode(callSuper = true)
public class UserStatisticsSliceDO extends BaseDO {

    @TableId
    private Long id;

    private String owner;

    private String ownerId;

    //工时
    private BigDecimal duration;

    //新增代码行数
    private int addCodeLine;

    //提交次数
    private int commitCount;

    //审核次数
    private int reviewPrCount;

    //合并次数
    private int mergePrCount;

    //发起合并次数
    private int createPrCount;

    //删除代码行数
    private int removeCodeLine;

    private LocalDateTime registerTime;
}
