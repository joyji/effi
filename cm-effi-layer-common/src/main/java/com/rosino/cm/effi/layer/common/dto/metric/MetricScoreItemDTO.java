package com.rosino.cm.effi.layer.common.dto.metric;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 指标评分项
 */
@Data
public class MetricScoreItemDTO {

    @NotBlank(message = "metricCode不能为空")
    private String metricCode;

    private String fieldKey;

    @NotBlank(message = "metricType不能为空")
    private String metricType;

    @NotNull(message = "score不能为空")
    private BigDecimal score;

    private String comment;
}

