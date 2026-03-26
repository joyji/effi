package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

/**
 * <p>
 *   需求日历看板请求参数
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class CalendarBoardDTO {
    /**
     * 日历看板id
     */
    private String boardId;
    /**
     * 按天查询需求日历:2025-07-28
     */
    private String dayParam;
    /**
     * 按月查询需求日历:2025-07
     */
    private String monthParam;
    /**
     * 部门名称
     */
    private String deptName;
}
