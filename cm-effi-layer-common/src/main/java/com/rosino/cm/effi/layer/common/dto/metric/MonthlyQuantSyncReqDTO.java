package com.rosino.cm.effi.layer.common.dto.metric;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 同步月度定量分数请求
 */
@Data
public class MonthlyQuantSyncReqDTO {

    /** 考核月份，如 2026-02 */
    @NotBlank(message = "考核月份不能为空")
    private String scoringMonth;
}
