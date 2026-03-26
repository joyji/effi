package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 指标方案明细 VO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricSchemeItemVO {

    private Long id;

    private Long schemeId;

    private String code;

    private String name;

    private String metricType;

    private Integer editable;

    private String fieldKey;

    private BigDecimal inputRangeMin;

    private BigDecimal inputRangeMax;

    private BigDecimal inputRangeStep;

    private Integer allowNull;

    private String calcFormula;

    private String scoreStandard;

    private String categoryCode;

    private String categoryName;

    private String categoryTotalWeight;

    private BigDecimal weight;

    private Integer displayOrder;

}
