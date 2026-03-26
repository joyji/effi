package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

/**
 * H5端评分人看到的被考核人列表项
 */
@Data
public class MonthlyAssesseeVO {

    /** 月度评分任务 ID */
    private Long taskId;

    /** 被考核人编码 */
    private String assesseeCode;

    /** 被考核人姓名 */
    private String assesseeName;

    /** 被考核人所属科室（信息部下） */
    private String deptName;

    /** 岗位名称 */
    private String postName;

    /** 角色类型 */
    private String roleType;

    /** 状态：PENDING / SCORING / COMPLETED */
    private String scoringStatus;
}
