package com.rosino.cm.effi.layer.common.vo;

import lombok.Data;

/**
 * <p>
 *  项目分级分布结果VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class ProjectLevelCountVO {
    /**
     * 项目分级名称
     */
    private String projectLevel;
    /**
     * 项目数
     */
    private Integer projectCount;
    /**
     * 需求数
     */
    private Integer requirementCount;

    public ProjectLevelCountVO(String projectLevel, Integer projectCount, Integer requirementCount) {
        this.projectLevel = projectLevel;
        this.projectCount = projectCount == null ? 0 : projectCount;
        this.requirementCount = requirementCount == null ? 0 : requirementCount;
    }
}