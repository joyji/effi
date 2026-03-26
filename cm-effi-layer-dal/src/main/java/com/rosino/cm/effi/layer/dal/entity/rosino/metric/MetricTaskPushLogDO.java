package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("t_cmel_metric_task_push_log")
@KeySequence("t_cmel_metric_task_push_log_id_seq")
public class MetricTaskPushLogDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("period")
    private String period;

    @TableField("operator")
    private String operator;

    @TableField("trigger_time")
    private String triggerTime;

    @TableField("total_count")
    private Integer totalCount;

    @TableField("success_count")
    private Integer successCount;

    @TableField("fail_count")
    private Integer failCount;

    @TableField("fail_details")
    private String failDetails;
}
