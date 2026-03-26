package com.rosino.cm.effi.layer.dal.entity.rosino.issue;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-05 15:03
 * @Description：用户故事
 */
@Data
@TableName("t_cmel_user_story")
public class UserStoryDO {

    /**
     * 主键ID
     */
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
     * 预计提测时间
     */
    private LocalDateTime planTestTime;

    /**
     * 实际提测时间
     */
    private LocalDateTime actualTestTime;

    private int smokeTestCount;

    private Long parentId;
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

    /**
     * 协作者
     */
    private String collaborator;

    /**
     * 协作者id
     */
    private String collaboratorId;

    /**
     * 开发人员
     */
    private String development;

    /**
     * 开发人员id
     */
    private String developmentId;

    /**
     * 测试人员
     */
    private String test;

    /**
     * 测试人员id
     */
    private String testId;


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
