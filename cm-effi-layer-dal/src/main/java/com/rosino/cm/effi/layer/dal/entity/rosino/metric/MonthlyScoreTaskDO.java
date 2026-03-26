package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 月度评分任务表
 */
@Getter
@Setter
@TableName("t_cmel_monthly_score_task")
@KeySequence("t_cmel_monthly_score_task_id_seq")
public class MonthlyScoreTaskDO extends BaseDO {

    @TableId
    private Long id;

    /** 考核月份，如 2026-02 */
    @TableField("scoring_month")
    private String scoringMonth;

    /** 被考核人 user_code */
    @TableField("assessee_code")
    private String assesseeCode;

    /** 被考核人姓名（快照） */
    @TableField("assessee_name")
    private String assesseeName;

    /** 评分责任人 user_code */
    @TableField("scorer_code")
    private String scorerCode;

    /** 评分责任人姓名（快照） */
    @TableField("scorer_name")
    private String scorerName;

    /** 绑定的已发布方案 ID */
    @TableField("scheme_id")
    private Long schemeId;

    /** 角色类型快照 (RD/QA/PM) */
    @TableField("role_type")
    private String roleType;

    /** 状态：PENDING / SCORING / COMPLETED */
    @TableField("scoring_status")
    private String scoringStatus;

    /** 企微推送时间 */
    @TableField("pushed_at")
    private LocalDateTime pushedAt;

    /** 评分完成时间 */
    @TableField("completed_at")
    private LocalDateTime completedAt;
}
