package com.rosino.cm.effi.layer.common.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 需求状态统计分析VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class RequirementStatsGroupVO {

    /**
     * 需求分组状态
     */
    private String requirementStatsGroup;
    /**
     * 需求数提示语
     */
    private String requirementStatsGroupTip;
    /**
     * 需求数
     */
    private Integer requirementStatsGroupCount;
    /**
     * 需求数相较上月增减
     */
    private Integer requirementStatsGroupMomChange;
}
