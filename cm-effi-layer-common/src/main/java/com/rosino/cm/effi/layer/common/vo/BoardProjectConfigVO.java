package com.rosino.cm.effi.layer.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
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
public class BoardProjectConfigVO {

    /**
     * 日历看板ID
     */
    private String id;

    /**
     * 日历看板名称
     */
    private String boardName;

    /**
     * 项目ID
     */
    private String projectIds;

    /**
     * 项目名称
     */
    private String projectNames;
    /**
     * 项目ID
     */
    private List<String> projectIdList;

    /**
     * 项目名称
     */
    private List<String> projectNameList;

    /**
     * 展示顺序
     */
    private Integer displayOrder;

    /**
     * 修订时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime revisionDate;

    /**
     * 修订状态
     */
    private String revisionStatus;
}
