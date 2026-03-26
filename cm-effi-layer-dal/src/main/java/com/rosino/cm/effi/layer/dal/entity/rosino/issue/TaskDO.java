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
 * @CreateTime: 2025-09-10 09:12
 * @Description：
 */
@Data
@TableName("t_cmel_task")
public class TaskDO {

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

    private String classifier;

    private String priority;

    private LocalDateTime planStartTime;

    private LocalDateTime planEndTime;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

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
