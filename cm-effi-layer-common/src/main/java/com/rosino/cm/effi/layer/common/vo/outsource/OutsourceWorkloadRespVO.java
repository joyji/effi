package com.rosino.cm.effi.layer.common.vo.outsource;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 外包人员工作量统计 Response VO
 */
@Schema(description = "外包人员工作量统计 Response VO")
@Data
public class OutsourceWorkloadRespVO {

    @Schema(description = "用户工号")
    private String userCode;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "执行的用例数")
    private Integer executedCaseCount;

    @Schema(description = "提交的缺陷数")
    private Integer submittedBugCount;

    @Schema(description = "验证的缺陷数")
    private Integer verifiedBugCount;

    @Schema(description = "编写的用例数")
    private Integer writtenCaseCount;
}
