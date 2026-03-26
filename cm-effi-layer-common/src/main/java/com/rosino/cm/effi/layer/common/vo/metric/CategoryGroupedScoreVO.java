package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 按分类分组的评分项
 */
@Data
public class CategoryGroupedScoreVO {

    /** 分类编码 */
    private String categoryCode;

    /** 分类名称 */
    private String categoryName;

    /** 分类总权重描述（如 "20%"） */
    private String categoryTotalWeight;

    /** 该分类下的指标评分项列表（按 displayOrder 排序） */
    private List<MetricSchemeScoredItemVO> items = new ArrayList<>();
}
