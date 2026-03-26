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
 * ITSM历史操作记录表
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_itsm_history")
@KeySequence("t_cmel_itsm_history_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class ItsmHistoryDO extends BaseDO {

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
     * 变更信息
     */
    @TableField("change_item")
    private String changeItem;

    /**
     * 变更时间
     */
    @TableField("change_time")
    private LocalDateTime changeTime;

    /**
     * 原操作id
     */
    @TableField("operation_id")
    private String operationId;

    /**
     * 操作名称
     */
    @TableField("operation_name")
    private String operationName;

    /**
     * 变更前状态
     */
    @TableField("previous_value")
    private String previousValue;

    /**
     * 变更后状态
     */
    @TableField("current_value")
    private String currentValue;

    /**
     * 变更人
     */
    @TableField("change_by")
    private String changeBy;

    /**
     * 分类，record工单 bug缺陷
     */
    @TableField("category")
    private String category;

}
