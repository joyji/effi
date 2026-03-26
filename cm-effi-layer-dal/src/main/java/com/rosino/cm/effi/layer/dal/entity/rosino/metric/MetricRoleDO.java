package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 指标角色表（研发/测试/产品等）
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Getter
@Setter
@TableName("t_cmel_metric_role")
@KeySequence("t_cmel_metric_role_id_seq")
public class MetricRoleDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 角色类型编码（如 RD、QA、PM）
     */
    @TableField("role_type")
    private String roleType;

    /**
     * 角色名称（如"研发"、"测试"、"产品"）
     */
    @TableField("role_name")
    private String roleName;

    /**
     * 状态：ENABLED（启用）、DISABLED（禁用）
     */
    @TableField("status")
    private String status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
