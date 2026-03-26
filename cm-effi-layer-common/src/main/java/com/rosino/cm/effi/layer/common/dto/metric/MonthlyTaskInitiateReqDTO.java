package com.rosino.cm.effi.layer.common.dto.metric;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发起月度评分任务请求
 */
@Data
public class MonthlyTaskInitiateReqDTO {

    /** 考核月份，如 2026-02 */
    @NotBlank(message = "考核月份不能为空")
    private String scoringMonth;

    /** 是否强制触发（跳过时间窗口校验） */
    private Boolean forceTrigger = Boolean.FALSE;
}
