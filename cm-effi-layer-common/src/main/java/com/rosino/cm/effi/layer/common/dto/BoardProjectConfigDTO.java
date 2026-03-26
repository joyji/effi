package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.util.List;

/**
 * <p>
 *   看板项目配置DTO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class BoardProjectConfigDTO {

    /**
     * 日历看板ID
     */
    private Long id;

    /**
     * 日历看板名称
     */
    private String boardName;

    /**
     * 项目ID
     */
    private List<Long> projectIdList;

    /**
     * 展示顺序
     */
    private Integer displayOrder;

    /**
     * 修订状态
     */
    private String revisionStatus;
}
