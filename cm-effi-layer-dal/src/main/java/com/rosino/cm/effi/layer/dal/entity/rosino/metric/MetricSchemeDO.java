package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * <p>
 * 指标方案版本表（发布后的只读版本）
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Getter
@Setter
@TableName("t_cmel_metric_scheme")
@KeySequence("t_cmel_metric_scheme_id_seq")
public class MetricSchemeDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 方案编码（如 RD_2026Q1_v1）
     */
    @TableField("scheme_code")
    private String schemeCode;

    /**
     * 方案名称（如"研发指标方案 2026Q1 版本1"）
     */
    @TableField("scheme_name")
    private String schemeName;

    /**
     * 角色类型编码（如 RD、QA、PM）
     */
    @TableField("role_type")
    private String roleType;

    /**
     * 版本号（同一角色下自增）
     */
    @TableField("version")
    private Integer version;

    /**
     * 状态：DRAFT（草稿）、PUBLISHED（已发布）、ARCHIVED（已归档）
     */
    @TableField("status")
    private String status;

    /**
     * 发布时间
     */
    @TableField("published_at")
    private LocalDateTime publishedAt;

    /**
     * 发布人
     */
    @TableField("published_by")
    private String publishedBy;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
