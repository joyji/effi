package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 方云 - 绩效方案计算明细表
 */
@Data
@TableName("m_basic_scheme_calculate_detail")
public class FyBasicSchemeCalculateDetailDO {

    @TableId
    private String id;

    /** 绩效方案id */
    @TableField("scheme_id")
    private String schemeId;

    /** 企业编号id */
    @TableField("org_id")
    private String orgId;

    /** 绩效方案计算记录id */
    @TableField("scheme_calculate_id")
    private String schemeCalculateId;

    /** 计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计） */
    @TableField("calculate_mode")
    private String calculateMode;

    /**
     * 数据id（计算数据是员工时为员工编号；计算数据是项目时为项目id；计算数据是节点时为节点id）
     */
    @TableField("data_id")
    private String dataId;

    /**
     * 数据名称（员工姓名 / 项目名称 / 节点名称）
     */
    @TableField("data_name")
    private String dataName;

    /** 统计数据父节点id */
    @TableField("parent_node_id")
    private String parentNodeId;

    /** 节点名称 */
    @TableField("parent_node_name")
    private String parentNodeName;

    /** 原始得分 */
    @TableField("original_score")
    private BigDecimal originalScore;

    /** 最终得分（原始得分*修正系数） */
    @TableField("final_score")
    private BigDecimal finalScore;

    /** 排名 */
    private Integer ranking;

    /** 修正系数（单位：%） */
    @TableField("adjust_coefficient")
    private BigDecimal adjustCoefficient;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
