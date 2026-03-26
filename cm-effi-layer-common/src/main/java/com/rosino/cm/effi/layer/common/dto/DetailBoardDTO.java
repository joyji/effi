package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.util.List;

/**
 * <p>
 *  需求数据看板请求参数
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class DetailBoardDTO {
    /**
     * 快速搜索
     */
    private String quickParam;

    /**
     * 需求名称
     */
    private String requirementName;
    /**
     * 需求提出部门
     */
    private List<String> proposerDepartments;
    /**
     * 涉及系统
     */
    private List<String> involvedSystems;
    /**
     * 产品经理
     */
    private String productManager;
    /**
     * 项目名称
     */
    private List<String> projectNames;
    /**
     * 项目分级
     */
    private List<String> projectLevels;
    /**
     * 需求分组状态
     */
    private String requirementStatsGroup;
    /**
     * 需求状态
     */
    private List<String> statusList;
    /**
     * 当前部门名称
     */
    private String deptName;

    /**
     * 排序字段
     */
    private String sortField;
}
