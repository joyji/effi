package com.rosino.cm.effi.layer.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  日历看板转换VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class CalendarBoardVO {
    /**
     * 看板ID
     */
    private String boardId;

    /**
     * 看板名称
     */
    private String boardName;

    /**
     * 最近发布日期
     */
    private Date endDate;

    /**
     * 发布日期合集
     */
    private List<Date> endDateList;

    /**
     * 最近发布需求
     */
    private List<CalendarBoardEpicVO> calendarBoardEpicVOList;
}
