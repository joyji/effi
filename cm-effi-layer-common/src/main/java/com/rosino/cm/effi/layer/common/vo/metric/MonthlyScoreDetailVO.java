package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.List;

/**
 * 月度评分详情（按分类分组）
 */
@Data
public class MonthlyScoreDetailVO {

    private Long taskId;

    private String assesseeName;

    private String assesseeCode;

    /** 被考核人所属科室（信息部下） */
    private String deptName;

    /** 岗位名称 */
    private String postName;

    private String scorerName;

    private String scoringMonth;

    private String schemeName;

    private String roleType;

    private String scoringStatus;

    /** 按分类分组的指标评分列表 */
    private List<CategoryGroupedScoreVO> categories;
}
