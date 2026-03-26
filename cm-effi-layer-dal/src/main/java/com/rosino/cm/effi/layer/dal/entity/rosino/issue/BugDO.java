package com.rosino.cm.effi.layer.dal.entity.rosino.issue;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-10 11:10
 * @Description：
 */
@Data
@TableName("t_cmel_bug")
public class BugDO {
    @TableId
    private Long id;

    /**
     * 任务编号
     */
    @TableField("task_code")
    private String taskCode;

    /**
     * 关联项目ID
     */
    @TableField("project_id")
    private Long projectId;

    /**
     * 关联迭代ID
     */
    @TableField("iteration_id")
    private Long iterationId;

    /**
     * 任务标题
     */
    @TableField("title")
    private String title;

    /**
     * 特性需求状态
     */
    @TableField("status")
    private String status;

    /**
     * 责任人
     */
    @TableField("assignee")
    private String assignee;

    /**
     * 责任人ID
     */
    @TableField("assignee_id")
    private String assigneeId;

    /**
     * 关联里程碑
     */
    @TableField("milestone_id")
    private Long milestoneId;

    /**
     * 描述(支持富文本)
     */
    @TableField("description")
    private String description;

    private String type;

    private String priority;
    //缺陷类型
    private String classifier;

    //缺陷等级
    private String severity;

    //缺陷引入阶段
    private String stage;

    //解决人
    private String resolver;

    //解决人Id
    private String resolverId;

    //解决方案
    private String solution;

    //问题原因分类
    private String cause;

    //问题产生原因和方案
    private String causeAndSolution;

    //缺陷激活次数
    private Long reopenCount;

    //缺陷责任人
    private String coAuthor;

    //缺陷责任人id
    private String coAuthorId;

    //以下是生产缺陷字段
    //缺陷责任组
    private String responsibilityGroup;

    //缺陷提出人
    private String proposer;

    //缺陷提出时间
    private LocalDateTime proposalDate;


    private Long parentId;

    /**
     * 协作者
     */
    private String collaborator;

    /**
     * 协作者id
     */
    private String collaboratorId;


    @TableField(
            fill = FieldFill.INSERT
    )
    private LocalDateTime createTime;
    @TableField(
            fill = FieldFill.INSERT_UPDATE
    )
    private LocalDateTime updateTime;
    @TableField(
            fill = FieldFill.INSERT,
            jdbcType = JdbcType.VARCHAR
    )
    private String creator;
    @TableField(
            fill = FieldFill.INSERT_UPDATE,
            jdbcType = JdbcType.VARCHAR
    )
    private String updater;

    private int deleted;
}
