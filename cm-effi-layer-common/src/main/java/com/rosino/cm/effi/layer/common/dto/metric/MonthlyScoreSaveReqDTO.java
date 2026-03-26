package com.rosino.cm.effi.layer.common.dto.metric;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * H5 提交定性评分请求
 */
@Data
public class MonthlyScoreSaveReqDTO {

    /** 月度评分任务 ID */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /** 评分项列表 */
    @Valid
    @NotEmpty(message = "评分项不能为空")
    private List<MetricScoreItemDTO> scores;
}
