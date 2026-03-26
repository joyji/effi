package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

/**
 * 指标定义分页查询 DTO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricDefPageDTO {

    private Integer pageNo = 1;

    private Integer pageSize = 10;

    private String code;

    private String name;

    private String metricType;

    private String status;

}
