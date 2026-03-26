package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 方云 - 绩效方案表
 */
@Data
@TableName("m_basic_scheme")
public class FyBasicSchemeDO {

    @TableId
    private String id;

    /** 绩效方案名称 */
    private String name;

    /** 归属企业id */
    @TableField("org_id")
    private String orgId;

    /** 动态统计结构id */
    @TableField("struct_id")
    private String structId;

    /** 方案状态（1：未发布；2：已发布） */
    @TableField("scheme_status")
    private String schemeStatus;

    /** 评价主体 */
    @TableField("evaluate_subject")
    private String evaluateSubject;

    /** 计算方式（1：基础方案；2：高级方案） */
    @TableField("calculate_mode")
    private String calculateMode;

    /** 权重算法 */
    @TableField("weight_algorithm")
    private String weightAlgorithm;

    /** 方案类型（ai：ai建模；expert：专家建模） */
    @TableField("scheme_type")
    private String schemeType;

    /** 默认加权 */
    private BigDecimal weight;

    /** 版本号 */
    private Integer version;

    /** 删除标识（1：正常；2：删除） */
    @TableField("delete_flag")
    private String deleteFlag;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
