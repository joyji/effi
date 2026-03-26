package com.rosino.cm.effi.layer.common.vo.user;

import com.rosino.biz.mit.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理后台 - 人员考核分页列表 Request VO
 *
 * @author qoder
 * @since 2026-03-17
 */
@Schema(description = "管理后台 - 人员考核分页列表 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserAssessmentPageReqVO extends PageParam {

    @Schema(description = "关键字（姓名/工号模糊搜索）", example = "张伟")
    private String keyword;

    @Schema(description = "被考核人姓名（模糊搜索）", example = "张伟")
    private String userName;

    @Schema(description = "工号（模糊搜索）", example = "RD2021")
    private String userCode;

    @Schema(description = "所属科室（精准搜索）", example = "前端研发部")
    private String deptName;

    @Schema(description = "职能（精准搜索）", example = "研发")
    private String jobFunction;

    @Schema(description = "用户类型（人力外包/项目外包）", example = "人力外包")
    private String userType;
}
