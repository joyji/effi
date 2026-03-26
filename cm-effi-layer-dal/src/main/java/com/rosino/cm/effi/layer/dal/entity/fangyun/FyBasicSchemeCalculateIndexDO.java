package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 方云 - 绩效方案指标得分记录表
 */
@Data
@TableName("m_basic_scheme_calculate_index")
public class FyBasicSchemeCalculateIndexDO {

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

    /** 绩效方案计算明细id */
    @TableField("calculate_detail_id")
    private String calculateDetailId;

    /** 计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计） */
    @TableField("calculate_mode")
    private String calculateMode;

    /** 指标id */
    @TableField("index_id")
    private String indexId;

    /** 指标值（原始字符串） */
    @TableField("index_score")
    private String indexScore;

    /** 指标归一化得分 */
    @TableField("index_normalization_score")
    private BigDecimal indexNormalizationScore;

    /** 指标原始得分 */
    @TableField("index_original_score")
    private BigDecimal indexOriginalScore;

    /** 指标权重 */
    @TableField("index_weight")
    private BigDecimal indexWeight;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
