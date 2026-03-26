package com.rosino.cm.effi.layer.common.vo;

import lombok.Data;

import java.util.*;

/**
 * <p>
 * 需求状态统计分析VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class RequirementStatsDataVO {

    /**
     * 待评估需求数 包含状态: EVALUATING(需求评估), SUSPENDED(需求挂起)
     */
    private Integer pendingEvaluationCount;
    /**
     * 待评估需求数相较上月增减
     */
    private Integer pendingEvaluationMomChange;
    /**
     * 需求池数量 包含状态: IN_POOL(需求入池)
     */
    private Integer requirementPoolCount;
    /**
     * 需求池需求数相较上月增减
     */
    private Integer requirementPoolMomChange;
    /**
     * 分析中需求数 包含状态: ANALYZING(需求分析), TO_BE_CONFIRMED(需求待确认), CONFIRMED(需求已确认)
     */
    private Integer analyzingCount;
    /**
     * 待排期需求数 包含状态: CONFIRMED(需求已确认)
     */
    private Integer toBeScheduledCount;
    /**
     * 研发中需求数 包含状态: DEVELOPING(需求研发), PRODUCT_ACCEPTANCE(待产品验收)
     */
    private Integer developingCount;
    /**
     * 待验收需求数 包含状态: TO_BE_UAT(待用户验收), UAT_ACCEPTED(用户已验收)
     */
    private Integer toBeAcceptedCount;
    /**
     * 已投产需求数 包含状态: DEPLOYED(需求投产)且创建年份为当前年份"
     */
    private Integer releasedCount;
    /**
     * 已投产需求数相较上月增减
     */
    private Integer releasedMomChange;
}
