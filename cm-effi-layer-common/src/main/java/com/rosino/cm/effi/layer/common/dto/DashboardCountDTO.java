package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-07 13:26
 * @Description：
 */
@Data
public class DashboardCountDTO {

    /**
     * 日历看板名称
     */
    private String boardName;

    /**
     * 日历看板ID
     */
    private String boardId;


    /**
     * 项目ID
     */
    private String projectIds;
}
