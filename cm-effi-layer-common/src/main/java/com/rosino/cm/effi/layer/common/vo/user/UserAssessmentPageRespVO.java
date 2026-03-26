package com.rosino.cm.effi.layer.common.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 人员考核分页列表 Response VO
 *
 * @author qoder
 * @since 2026-03-17
 */
@Schema(description = "管理后台 - 人员考核分页列表 Response VO")
@Data
public class UserAssessmentPageRespVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "被考核人姓名", example = "张伟")
    private String userName;

    @Schema(description = "工号", example = "RD20210101")
    private String userCode;

    @Schema(description = "所属科室", example = "前端研发部")
    private String deptName;

    @Schema(description = "职能", example = "研发")
    private String jobFunction;

    @Schema(description = "岗位", example = "Java开发工程师")
    private String postName;

    @Schema(description = "评分负责人", example = "李明")
    private String scorerName;

    @Schema(description = "负责人工号", example = "RD20180301")
    private String scorerCode;
}
