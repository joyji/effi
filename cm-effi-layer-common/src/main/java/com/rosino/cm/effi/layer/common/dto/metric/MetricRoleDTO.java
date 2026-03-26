package com.rosino.cm.effi.layer.common.dto.metric;

import lombok.Data;

/**
 * 指标角色 DTO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricRoleDTO {

    private Long id;

    private String roleType;

    private String roleName;

    private String status;

    private String remark;

}
