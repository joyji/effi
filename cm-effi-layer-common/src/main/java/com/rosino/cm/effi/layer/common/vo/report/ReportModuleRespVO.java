package com.rosino.cm.effi.layer.common.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报表模块 Response VO
 *
 * @author qoder
 * @since 2026-03-26
 */
@Schema(description = "报表模块 Response VO")
@Data
public class ReportModuleRespVO {

    @Schema(description = "模块ID")
    private Long id;

    @Schema(description = "模块名称")
    private String name;

    @Schema(description = "模块编码")
    private String code;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "模块描述")
    private String description;

    @Schema(description = "路由路径")
    private String routePath;

    @Schema(description = "可见角色编码，逗号分隔")
    private String roleCodes;

    @Schema(description = "排序值")
    private Integer sort;

    @Schema(description = "状态（0-启用 1-禁用）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
