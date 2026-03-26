package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 指标角色 VO
 *
 * @author jiying
 * @since 2026-03-19
 */
@Data
public class MetricRoleVO {

    private Long id;

    private String roleType;

    private String roleName;

    private String status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
