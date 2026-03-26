package com.rosino.cm.effi.layer.dal.entity.rosino.issue;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * <p>
 * 特性需求表
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_feature_requirement")
@KeySequence("t_cmel_feature_requirement_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class FeatureRequirementDO extends BaseDO {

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

    @TableField("description")
    private String description;

    @TableField("milestone_id")
    private String milestoneId;

    @TableField("involved_system")
    private String involvedSystem;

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

    @TableField("plan_launch_time")
    private LocalDateTime planLaunchTime;

    @TableField("actual_launch_time")
    private LocalDateTime actualLaunchTime;

    @TableField("collaborator")
    private String collaborator;

    @TableField("collaborator_id")
    private String collaboratorId;

    private Long parentId;

}
