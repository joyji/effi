package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 任务指标评分
 */
@Getter
@Setter
@TableName("t_cmel_task_metric_score")
@KeySequence("t_cmel_task_metric_score_id_seq")
public class TaskMetricScoreDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("scheme_id")
    private Long schemeId;

    @TableField("metric_code")
    private String metricCode;

    @TableField("field_key")
    private String fieldKey;

    @TableField("metric_type")
    private String metricType;

    @TableField("score")
    private BigDecimal score;

    @TableField("comment")
    private String comment;

    @TableField("score_source")
    private String scoreSource;
}

