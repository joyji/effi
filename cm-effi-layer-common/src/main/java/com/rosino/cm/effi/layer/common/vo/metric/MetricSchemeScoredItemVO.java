package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 带回填分值的方案明细
 */
@Data
public class MetricSchemeScoredItemVO {

    private String metricCode;

    private String metricName;

    private String metricType;

    private String fieldKey;

    private String categoryCode;

    private String categoryName;

    private BigDecimal weight;

    private Integer displayOrder;

    /** 输入范围-最小值 */
    private BigDecimal inputRangeMin;

    /** 输入范围-最大值 */
    private BigDecimal inputRangeMax;

    /** 输入范围-步长 */
    private BigDecimal inputRangeStep;

    /** 是否允许空值 */
    private Integer allowNull;

    /** 评分标准说明 */
    private String scoreStandard;

    private BigDecimal score;

    private String comment;

    /**
     * MANUAL / EXTERNAL_SYNC
     */
    private String scoreSource;
}

