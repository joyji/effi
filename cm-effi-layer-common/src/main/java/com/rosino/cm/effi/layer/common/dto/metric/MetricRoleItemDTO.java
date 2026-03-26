package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 角色-指标关联 DTO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricRoleItemDTO {

    private Long id;

    private Long roleId;

    private Long metricDefId;

    private String categoryCode;

    private String categoryName;

    private String categoryTotalWeight;

    private BigDecimal weight;

    private Integer displayOrder;

    private Boolean enabled;

}
