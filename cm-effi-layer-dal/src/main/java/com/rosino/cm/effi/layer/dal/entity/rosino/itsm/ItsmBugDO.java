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
 * ITSM缺陷表
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_itsm_bug")
@KeySequence("t_cmel_itsm_bug_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class ItsmBugDO extends BaseDO {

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
     * 缺陷状态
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
     * 描述(支持富文本)
     */
    @TableField("description")
    private String description;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
     * 子分类 - 使用双引号转义关键字
     */
    @TableField(value = "\"template\"") // 使用双引号转义关键字
    private String template;

    /**
     * 子分类
     */
    @TableField(value = "subcategory") // 使用双引号转义关键字
    private String subcategory;

    /**
     * 问题类别
     */
    @TableField("issue_category")
    private String issueCategory;

    /**
     * 缺陷等级
     */
    @TableField("severity")
    private String severity;

    /**
     * 解决版本
     */
    @TableField("resolve_version")
    private String resolveVersion;

    /**
     * 业务系统
     */
    @TableField("business_system")
    private String businessSystem;

    /**
     * 缺陷引入版本
     */
    @TableField("introduce_version")
    private String introduceVersion;

    /**
     * 解决方法提交人
     */
    @TableField("submitted_by")
    private String submittedBy;

    /**
     * 解决方法提交时间
     */
    @TableField("submitted_time")
    private LocalDateTime submittedTime;

    /**
     * 问题产生原因和方案
     */
    @TableField("cause_and_solution")
    private String causeAndSolution;

}
