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
 * 指标方案明细表（快照，冗余存储完整指标配置）
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Getter
@Setter
@TableName("t_cmel_metric_scheme_item")
@KeySequence("t_cmel_metric_scheme_item_id_seq")
public class MetricSchemeItemDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 方案ID
     */
    @TableField("scheme_id")
    private Long schemeId;

    /**
     * 指标编码（快照）
     */
    @TableField("code")
    private String code;

    /**
     * 指标名称（快照）
     */
    @TableField("name")
    private String name;

    /**
     * 指标类型（快照）
     */
    @TableField("metric_type")
    private String metricType;

    /**
     * 是否可编辑（0-否，1-是，快照）
     */
    @TableField("editable")
    private Integer editable;

    /**
     * 字段key（快照）
     */
    @TableField("field_key")
    private String fieldKey;

    /**
     * 输入范围-最小值（快照）
     */
    @TableField("input_range_min")
    private BigDecimal inputRangeMin;

    /**
     * 输入范围-最大值（快照）
     */
    @TableField("input_range_max")
    private BigDecimal inputRangeMax;

    /**
     * 输入范围-步长（快照）
     */
    @TableField("input_range_step")
    private BigDecimal inputRangeStep;

    /**
     * 是否允许空值（0-否，1-是，快照）
     */
    @TableField("allow_null")
    private Integer allowNull;

    /**
     * 计算公式说明（快照）
     */
    @TableField("calc_formula")
    private String calcFormula;

    /**
     * 评分标准说明（快照）
     */
    @TableField("score_standard")
    private String scoreStandard;

    /**
     * 分类编码（快照）
     */
    @TableField("category_code")
    private String categoryCode;

    /**
     * 分类名称（快照）
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 分类总权重描述（快照）
     */
    @TableField("category_total_weight")
    private String categoryTotalWeight;

    /**
     * 权重（快照）
     */
    @TableField("weight")
    private BigDecimal weight;

    /**
     * 展示顺序（快照）
     */
    @TableField("display_order")
    private Integer displayOrder;

}
