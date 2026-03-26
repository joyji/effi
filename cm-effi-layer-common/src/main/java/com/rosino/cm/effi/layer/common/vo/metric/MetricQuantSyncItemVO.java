package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MetricQuantSyncItemVO {

    private String metricCode;

    private BigDecimal score;

    private String status;

    private String message;
}
