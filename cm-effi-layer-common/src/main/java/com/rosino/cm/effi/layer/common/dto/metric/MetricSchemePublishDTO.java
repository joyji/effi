package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

/**
 * 指标方案发布 DTO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricSchemePublishDTO {

    private String roleType;

    private String schemeName;

    private String remark;

}
