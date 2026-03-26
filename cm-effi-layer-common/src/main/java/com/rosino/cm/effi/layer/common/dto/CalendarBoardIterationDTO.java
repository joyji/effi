package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 *   需求日历看板请求参数
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class CalendarBoardIterationDTO {
    /**
     * 日历看板id
     */
    private String boardId;

    /**
     * 日历看板名称
     */
    private String boardName;

    /**
     * 迭代id
     */
    private String iterationId;

    /**
     * 发布日期
     */
    private Date endDate;
}
