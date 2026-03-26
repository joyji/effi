package com.rosino.cm.effi.layer.common.vo.report;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 报表模块 创建/更新 Request VO
 *
 * @author qoder
 * @since 2026-03-26
 */
@Schema(description = "报表模块 创建/更新 Request VO")
@Data
public class ReportModuleSaveReqVO {

    @Schema(description = "模块ID（更新时必填）")
    private Long id;

    @Schema(description = "模块名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "外包工作量")
    @NotBlank(message = "模块名称不能为空")
    private String name;

    @Schema(description = "模块编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "outsource-workload")
    @NotBlank(message = "模块编码不能为空")
    private String code;

    @Schema(description = "图标", example = "ep:data-analysis")
    private String icon;

    @Schema(description = "模块描述", example = "外包人员工作量统计报表")
    private String description;

    @Schema(description = "路由路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "/performance/outsource-workload")
    @NotBlank(message = "路由路径不能为空")
    private String routePath;

    @Schema(description = "可见角色编码，逗号分隔", example = "effi-admin,effi-manager")
    private String roleCodes;

    @Schema(description = "排序值", example = "0")
    private Integer sort;

    @Schema(description = "状态（0-启用 1-禁用）", example = "0")
    private Integer status;

}
