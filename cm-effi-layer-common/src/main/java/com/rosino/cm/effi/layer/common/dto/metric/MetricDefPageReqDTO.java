package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

/**
 * <p>
 * 指标定义分页查询请求DTO
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricDefPageReqDTO {

    private Integer pageNo = 1;

    private Integer pageSize = 10;

    /**
     * 指标编码（模糊搜索）
     */
    private String code;

    /**
     * 指标名称（模糊搜索）
     */
    private String name;

    /**
     * 指标类型：QUANTITATIVE、QUALITATIVE
     */
    private String metricType;

    /**
     * 状态：ENABLED、DISABLED
     */
    private String status;

}
