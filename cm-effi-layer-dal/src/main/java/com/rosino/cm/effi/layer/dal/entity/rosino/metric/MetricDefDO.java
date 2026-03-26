package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <p>
 * 指标定义表（通用指标库）
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Getter
@Setter
@TableName("t_cmel_metric_def")
@KeySequence("t_cmel_metric_def_id_seq")
public class MetricDefDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 指标唯一编码（如 attendance、delivery_quality）
     */
    @TableField("code")
    private String code;

    /**
     * 指标名称
     */
    @TableField("name")
    private String name;

    /**
     * 指标类型：QUANTITATIVE（定量）、QUALITATIVE（定性）
     */
    @TableField("metric_type")
    private String metricType;

    /**
     * 是否可编辑（0-否，1-是）
     */
    @TableField("editable")
    private Integer editable;

    /**
     * 定性指标对应的字段key（如 delivery_quality_score），用于落库映射
     */
    @TableField("field_key")
    private String fieldKey;

    /**
     * 输入范围-最小值
     */
    @TableField("input_range_min")
    private BigDecimal inputRangeMin;

    /**
     * 输入范围-最大值
     */
    @TableField("input_range_max")
    private BigDecimal inputRangeMax;

    /**
     * 输入范围-步长（1表示整数，0.1表示一位小数）
     */
    @TableField("input_range_step")
    private BigDecimal inputRangeStep;

    /**
     * 是否允许空值（0-否，1-是）
     */
    @TableField("allow_null")
    private Integer allowNull;

    /**
     * 计算公式说明
     */
    @TableField("calc_formula")
    private String calcFormula;

    /**
     * 评分标准说明
     */
    @TableField("score_standard")
    private String scoreStandard;

    /**
     * 状态：ENABLED（启用）、DISABLED（禁用）
     */
    @TableField("status")
    private String status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
