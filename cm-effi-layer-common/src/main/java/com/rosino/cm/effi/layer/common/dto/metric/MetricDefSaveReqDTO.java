package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 指标定义新增/更新请求DTO
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricDefSaveReqDTO {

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

}
