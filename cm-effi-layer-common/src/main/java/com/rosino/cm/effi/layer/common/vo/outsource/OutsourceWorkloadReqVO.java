package com.rosino.cm.effi.layer.common.vo.outsource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 外包人员工作量查询 Request VO
 */
@Schema(description = "外包人员工作量查询 Request VO")
@Data
public class OutsourceWorkloadReqVO {

    @Schema(description = "开始日期, 格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-01-01")
    @NotNull(message = "开始日期不能为空")
    private String startDate;

    @Schema(description = "结束日期, 格式 yyyy-MM-dd", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-01-31")
    @NotNull(message = "结束日期不能为空")
    private String endDate;
}
