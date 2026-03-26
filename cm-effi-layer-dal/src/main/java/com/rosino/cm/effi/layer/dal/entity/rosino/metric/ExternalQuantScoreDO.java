package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("t_cmel_external_quant_score")
@KeySequence("t_cmel_external_quant_score_id_seq")
public class ExternalQuantScoreDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("metric_code")
    private String metricCode;

    @TableField("score")
    private BigDecimal score;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
