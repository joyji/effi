package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 角色-指标关联 VO（含指标完整信息）
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricRoleItemVO {

    private Long id;

    private Long roleId;

    private Long metricDefId;

    private String categoryCode;

    private String categoryName;

    private String categoryTotalWeight;

    private BigDecimal weight;

    private Integer displayOrder;

    private Integer enabled;

    private String metricCode;

    private String metricName;

    private String metricType;

    private Integer editable;

    private String fieldKey;

    private BigDecimal inputRangeMin;

    private BigDecimal inputRangeMax;

    private BigDecimal inputRangeStep;

    private Integer allowNull;

    private String calcFormula;

    private String scoreStandard;

}
