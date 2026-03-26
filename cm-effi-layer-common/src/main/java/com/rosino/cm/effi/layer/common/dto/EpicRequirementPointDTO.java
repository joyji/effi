package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 *  需求时点转换DTO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class EpicRequirementPointDTO {

    /**
     * 需求名称
     */
    private String title;
    /**
     * 需求状态
     */
    private String status;
    
    // 待评估阶段
    private LocalDateTime pendingEvaluationStart;
    private LocalDateTime pendingEvaluationEnd;

    // 需求入池阶段
    private LocalDateTime requirementPoolStart;
    private LocalDateTime requirementPoolEnd;

    // 需求分析阶段
    private LocalDateTime requirementAnalysisStart;
    private LocalDateTime requirementAnalysisEnd;

    // 需求待确认阶段
    private LocalDateTime requirementPendingConfirmStart;
    private LocalDateTime requirementPendingConfirmEnd;

    // 需求已确认阶段
    private LocalDateTime requirementConfirmedStart;
    private LocalDateTime requirementConfirmedEnd;

    // 需求研发阶段
    private LocalDateTime requirementDevStart;
    private LocalDateTime requirementDevEnd;

    // 待产品验收阶段
    private LocalDateTime pendingProductAcceptanceStart;
    private LocalDateTime pendingProductAcceptanceEnd;

    // 待用户验收阶段
    private LocalDateTime pendingUserAcceptanceStart;
    private LocalDateTime pendingUserAcceptanceEnd;

    // 用户已验收阶段
    private LocalDateTime userAcceptedStart;
    private LocalDateTime userAcceptedEnd;

    // 需求投产阶段
    private LocalDateTime requirementDeployStart;
    private LocalDateTime requirementDeployEnd;

    // 已上线阶段
    private LocalDateTime onlineStart;
    private LocalDateTime onlineEnd;
}