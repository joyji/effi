package com.rosino.cm.effi.layer.dal.entity.rosino.metric;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <p>
 * 角色-指标关联表（角色当前指标模板，可编辑）
 * </p>
 *
 * @author jiying
 * @since 2026-03-19
 */
@Getter
@Setter
@TableName("t_cmel_metric_role_item")
@KeySequence("t_cmel_metric_role_item_id_seq")
public class MetricRoleItemDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 角色ID
     */
    @TableField("role_id")
    private Long roleId;

    /**
     * 指标定义ID
     */
    @TableField("metric_def_id")
    private Long metricDefId;

    /**
     * 分类编码（如 basic、capability、additional）
     */
    @TableField("category_code")
    private String categoryCode;

    /**
     * 分类名称（如"基础指标"、"岗位能力指标"）
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 分类总权重描述（如"20%"、"+/-10%"）
     */
    @TableField("category_total_weight")
    private String categoryTotalWeight;

    /**
     * 权重（数值，附加项可为0）
     */
    @TableField("weight")
    private BigDecimal weight;

    /**
     * 展示顺序
     */
    @TableField("display_order")
    private Integer displayOrder;

    /**
     * 是否启用（0-否，1-是）
     */
    @TableField("enabled")
    private Integer enabled;

}
