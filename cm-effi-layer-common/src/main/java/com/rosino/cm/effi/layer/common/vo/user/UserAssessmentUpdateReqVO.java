package com.rosino.cm.effi.layer.common.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台 - 人员考核更新 Request VO
 *
 * @author qoder
 * @since 2026-03-17
 */
@Schema(description = "管理后台 - 人员考核更新 Request VO")
@Data
public class UserAssessmentUpdateReqVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4801")
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @Schema(description = "职能（研发/测试/其他）", example = "研发")
    private String jobFunction;

    @Schema(description = "评分负责人姓名", example = "李明")
    private String scorerName;

    @Schema(description = "负责人工号", example = "RD20180301")
    private String scorerCode;
}
