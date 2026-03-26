package com.rosino.cm.effi.layer.common.vo.dashboard;

import com.rosino.biz.mit.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-09 21:29
 * @Description：
 */
@Schema(description = "管理后台 - 字典类型分页列表 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class EpicPageReqVO extends PageParam {
    //  - `status`: 需求状态枚举（如 `DEVELOPMENT`）
    //  - `proposerDepartments[]`: 发起部门名称列表
    //  - `projectNames[]`: 项目名称列表
    //  - `title`: 标题关键字
    //  - `submitStart`: 提交日期（`YYYY-MM-DD`）
    //  - `page`: 页码（从 1 开始）
    //  - `pageSize`: 每页大小
    @Schema(description = "需求状态")
    private String status;

    @Schema(description = "发起部门名称列表")
    private String proposerDepartments;

    @Schema(description = "项目名称列表")
    private String projectNames;

    @Schema(description = "标题关键字")
    private String title;

    @Schema(description = "提交日期开始")
    private String submitStart;

    @Schema(description = "提交日期结束")
    private String submitEnd;

    @Schema(hidden = true)
    private List<String> statusList;

    @Schema(hidden = true)
    private List<String> projectNameList;

    @Schema(hidden = true)
    private List<String> proposerDepartmentList;
}
