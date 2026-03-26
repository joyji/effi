package com.rosino.cm.effi.layer.common.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-10 16:12
 * @Description：
 */
@Schema(description = "移动端 - 需求详情 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpicProgressDetailVO {

    @Schema(description = "需求ID")
    private String epicId;

    @Schema(description = "需求名称")
    private String epicName;

    @Schema(description = "文本描述")
    private String description;

    @Schema(description = "HTML 描述")
    private String descriptionHtml;

    @Schema(description = "需求状态")
    private String status;

    @Schema(description = "需求提出人")
    private String proposer;

    @Schema(description = "需求提出部门")
    private String proposerDepartment;

    @Schema(description = "需求提出时间")
    private String proposalDate;

    @Schema(description = "需求期望上线时间")
    private String expectedLaunchTime;

    @Schema(description = "计划上线时间")
    private String planLaunchTime;

    @Schema(description = "产品经理")
    private String productManager;

    @Schema(description = "项目级别")
    private String projectLevel;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "处理历史")
    private List<History> histories;

    @Data
    public static class History {
        @Schema(description = "处理人")
        private String handler;

        @Schema(description = "处理时间")
        private String handleTime;

        @Schema(description = "简称")
        private String shortName;

        @Schema(description = "标题")
        private String title;

        @Schema(description = "处理结果")
        private LinkedHashMap<String,Object> result;

    }


}
