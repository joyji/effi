package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 指标定义 VO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricDefVO {

    private Long id;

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

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
