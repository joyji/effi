package com.rosino.cm.effi.layer.dal.entity.rosino.itsm;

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
 * ITSM工单记录表
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-08
 */
@Getter
@Setter
@TableName("t_cmel_itsm_record")
@KeySequence("t_cmel_itsm_record_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class ItsmRecordDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * 原请求id
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 任务标题
     */
    @TableField("title")
    private String title;

    /**
     * 状态
     */
    @TableField("status")
    private String status;

    /**
     * 请求人
     */
    @TableField("requester")
    private String requester;

    /**
     * 请求人ID
     */
    @TableField("requester_id")
    private String requesterId;

    /**
     * 请求人部门
     */
    @TableField("department")
    private String department;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
     * 模板 - 使用双引号转义关键字
     */
    @TableField(value = "\"template\"") // 使用双引号转义关键字
    private String template;

    /**
     * 子分类
     */
    @TableField(value = "subcategory") // 使用双引号转义关键字
    private String subcategory;

    /**
     * 优先级
     */
    @TableField("priority")
    private String priority;

    /**
     * 解决的日期
     */
    @TableField("resolved_time")
    private LocalDateTime resolvedTime;

    /**
     * 逾期时间
     */
    @TableField("due_by_time")
    private LocalDateTime dueByTime;

    /**
     * 完成时间
     */
    @TableField("completed_time")
    private LocalDateTime completedTime;

    /**
     * 响应逾期时间
     */
    @TableField("first_response_due_by_time")
    private LocalDateTime firstResponseDueByTime;

}
