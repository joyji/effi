package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

/**
 * 月度评分任务列表项
 */
@Data
public class MonthlyScoreTaskVO {

    private Long id;

    /** 考核月份 */
    private String scoringMonth;

    /** 被考核人编码 */
    private String assesseeCode;

    /** 被考核人姓名 */
    private String assesseeName;

    /** 评分责任人编码 */
    private String scorerCode;

    /** 评分责任人姓名 */
    private String scorerName;

    /** 角色类型 */
    private String roleType;

    /** 状态：PENDING / SCORING / COMPLETED */
    private String scoringStatus;

    /** 推送时间 */
    private String pushedAt;

    /** 完成时间 */
    private String completedAt;
}
