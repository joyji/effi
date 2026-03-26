package com.rosino.cm.effi.layer.common.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-09 21:32
 * @Description：
 */
@Schema(description = "移动端 - 需求列表 Response VO")
@Data
public class EpicPageRespVO {
    /*
    *     - `id`: 需求编号（示例：`#FLS-001`）
    - `title`: 需求标题
    - `status`: 状态枚举（见“通用约定”）
    - `proposer`: 发起人
    - `proposerDepartment`: 发起部门
    - `proposalDate`: 提案日期（毫秒级时间戳）
    - `description`: 文本描述
    - `descriptionHtml`: HTML 描述
    - `expectedLaunchTime`: 预期上线时间（毫秒级时间戳）
    - `planLaunchTime`: 计划上线时间（毫秒级时间戳）
    - `actualLaunchTime`: 实际上线时间（毫秒级时间戳，未上线为 `null`）
    - `productManager`: 产品经理
    - `projectName`: 项目名称
    - `projectLevel`: 项目级别（如“常规迭代”）
     */
    @Schema(description = "需求id")
    private String id;

    @Schema(description = "需求编号")
    private String taskCode;

    @Schema(description = "需求标题")
    private String title;

    @Schema(description = "需求状态")
    private String status;

    @Schema(description = "发起人")
    private String proposer;

    @Schema(description = "发起部门")
    private String proposerDepartment;

    @Schema(description = "提出日期")
    private String proposalDate;

    @Schema(description = "文本描述")
    private String description;

    @Schema(description = "HTML 描述")
    private String descriptionHtml;

    @Schema(description = "预期上线时间")
    private String expectedLaunchTime;

    @Schema(description = "计划上线时间")
    private String planLaunchTime;

    @Schema(description = "实际上线时间")
    private String actualLaunchTime;

    @Schema(description = "产品经理")
    private String productManager;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目级别")
    private String projectLevel;

}
