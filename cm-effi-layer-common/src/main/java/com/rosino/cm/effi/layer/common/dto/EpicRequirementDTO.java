package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 *  需求详情转换DTO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class EpicRequirementDTO {

    /**
     * 需求名称
     */
    private String title;
    /**
     * 提出人
     */
    private String proposer;
    /**
     * 提出部门
     */
    private String proposerDepartment;
    /**
     * 提出时间
     */
    private LocalDateTime proposalDate;
    /**
     * 需求状态
     */
    private String status;
    /**
     * 阶段停留时间（天）
     */
    private Integer phaseStayTime;
    /**
     *  涉及系统
     */
    private String involvedSystem;
    /**
     * 产品经理
     */
    private String productManager;
    /**
     * 需求书初版计划日期
     */
    private LocalDateTime requirementDocPlannedDate;
    /**
     * 需求书初版实际日期
     */
    private LocalDateTime requirementDocActualDate;
    /**
     * 计划需求确认日期
     */
    private LocalDateTime plannedRequirementConfirmDate;
    /**
     * 实际需求确认日期
     */
    private LocalDateTime actualRequirementConfirmDate;
    /**
     * 计划UAT日期
     */
    private LocalDateTime plannedUatDate;
    /**
     * 实际UAT日期
     */
    private LocalDateTime actualUatDate;
    /**
     * 期望上线时间
     */
    private LocalDateTime expectedLaunchTime;
    /**
     * 计划上线时间
     */
    private LocalDateTime planLaunchTime;
    /**
     * 实际上线时间
     */
    private LocalDateTime actualLaunchTime;
    /**
     * 需求描述
     */
    private String description;
    /**
     * 需求描述
     */
    private String descriptionHtml;
    /**
     * 关联项目名称
     */
    private String projectName;
    /**
     * 项目分级
     */
    private String projectLevel;
    /**
     * 功能主属部门
     */
    private String functionalMainDepartment;
    /**
     * 需求预计产出价值
     */
    private String estimatedOutput;
}