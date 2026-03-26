package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 指标方案详情 VO（含方案基本信息 + 指标明细列表）
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricSchemeDetailVO {

    private Long id;

    private String schemeCode;

    private String schemeName;

    private String roleType;

    private Integer version;

    private String status;

    private LocalDateTime publishedAt;

    private String publishedBy;

    private String remark;

    private List<MetricSchemeItemVO> items;

}
