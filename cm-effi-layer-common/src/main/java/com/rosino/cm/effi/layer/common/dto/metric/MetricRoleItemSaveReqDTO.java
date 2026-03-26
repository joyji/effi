package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 角色指标配置批量保存请求DTO
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricRoleItemSaveReqDTO {

    /**
     * 角色类型编码（如 RD、QA、PM）
     */
    private String roleType;

    /**
     * 指标项列表
     */
    private List<RoleItemDTO> items;

    @Data
    public static class RoleItemDTO {
        private Long id;
        private Long metricDefId;
        private String categoryCode;
        private String categoryName;
        private String categoryTotalWeight;
        private BigDecimal weight;
        private Integer displayOrder;
        private Boolean enabled;
    }

}
