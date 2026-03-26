package com.rosino.cm.effi.layer.dal.entity.rosino.issue;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 史诗需求表
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_epic_requirement")
@KeySequence("t_cmel_epic_requirement_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class EpicRequirementDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("task_code")
    private String taskCode;

    @TableField("project_id")
    private Long projectId;

    @TableField("iteration_id")
    private Long iterationId;

    @TableField("title")
    private String title;

    @TableField("status")
    private String status;

    @TableField("assignee")
    private String assignee;

    @TableField("assignee_id")
    private String assigneeId;

    @TableField("collaborator")
    private String collaborator;

    @TableField("collaborator_id")
    private String collaboratorId;

    @TableField("description")
    private String description;

    @TableField("description_html")
    private String descriptionHtml;

    @TableField("priority")
    private String priority;

    @TableField("proposer")
    private String proposer;

    @TableField("proposer_department")
    private String proposerDepartment;

    @TableField("related_department")
    private String relatedDepartment;

    @TableField("beneficiary_department")
    private String beneficiaryDepartment;

    @TableField("proposal_date")
    private LocalDateTime proposalDate;

    @TableField("confirmation_date")
    private LocalDateTime confirmationDate;

    @TableField("estimated_review_date")
    private LocalDateTime estimatedReviewDate;

    @TableField("estimated_output_type")
    private String estimatedOutputType;

    @TableField("estimated_output")
    private String estimatedOutput;

    @TableField("milestone_id")
    private Long milestoneId;

    @TableField("involved_system")
    private String involvedSystem;

    @TableField("plan_launch_time")
    private LocalDateTime planLaunchTime;

    @TableField("background")
    private String background;

    @TableField("actual_launch_time")
    private LocalDateTime actualLaunchTime;

    @TableField("expected_launch_time")
    private LocalDateTime expectedLaunchTime;

    @TableField("epic_code")
    private String epicCode;

    @TableField("product_manager")
    private String productManager;

    @TableField("product_manager_id")
    private String productManagerId;

    @TableField("development_manager")
    private String developmentManager;

    @TableField("development_manager_id")
    private String developmentManagerId;

    @TableField("test_manager")
    private String testManager;

    @TableField("test_manager_id")
    private String testManagerId;

    @TableField("product_estimated_workload")
    private BigDecimal productEstimatedWorkload;

    @TableField("product_actual_workload")
    private BigDecimal productActualWorkload;

    @TableField("development_estimated_workload")
    private BigDecimal developmentEstimatedWorkload;

    @TableField("development_actual_workload")
    private BigDecimal developmentActualWorkload;

    @TableField("test_estimated_workload")
    private BigDecimal testEstimatedWorkload;

    @TableField("test_actual_workload")
    private BigDecimal testActualWorkload;

    //自动计算产品实际工作量（人天）
    private BigDecimal productActualWorkloadAuto;

    //自动计算开发实际工作量（人天）
    private BigDecimal developmentActualWorkloadAuto;

    //自动计算测试实际工作量（人天）
    private BigDecimal testActualWorkloadAuto;

    /**
     * 需求书初版计划日期
     */
    @TableField("requirement_doc_planned_date")
    private LocalDateTime requirementDocPlannedDate;

    /**
     * 需求书初版实际日期
     */
    @TableField("requirement_doc_actual_date")
    private LocalDateTime requirementDocActualDate;

    /**
     * 计划需求确认日期
     */
    @TableField("planned_requirement_confirm_date")
    private LocalDateTime plannedRequirementConfirmDate;

    /**
     * 实际需求确认日期
     */
    @TableField("actual_requirement_confirm_date")
    private LocalDateTime actualRequirementConfirmDate;

    /**
     * 计划UAT日期
     */
    @TableField("planned_uat_date")
    private LocalDateTime plannedUatDate;

    /**
     * 实际UAT日期
     */
    @TableField("actual_uat_date")
    private LocalDateTime actualUatDate;

    /**
     * 功能主属部门
     */
    @TableField("functional_main_department")
    private String functionalMainDepartment;

}
