package com.rosino.cm.effi.layer.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 *  日历需求看板转换VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class CalendarBoardEpicVO {

    /**
     * 需求标题
     */
    private String epicTitle;

    /**
     * 提出人
     */
    private String proposer;

    /**
     * 提出部门
     */
    private String proposerDepartment;

    /**
     * 提出日期
     */
    @JsonFormat(pattern ="yyyy-MM-dd")
    private LocalDateTime proposalDate;

    /**
     * 需求优先级
     */
    private String priority;

    /**
     * 需求状态
     */
    private String status;

    /**
     * 项目分级
     */
    private String projectLevel;

    /**
     * 产品负责人
     */
    private String productManager;
}
