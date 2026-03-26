package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 指标方案版本 VO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricSchemeVO {

    private Long id;

    private String schemeCode;

    private String schemeName;

    private String roleType;

    private Integer version;

    private String status;

    private LocalDateTime publishedAt;

    private String publishedBy;

    private String remark;

    private LocalDateTime createTime;

}
