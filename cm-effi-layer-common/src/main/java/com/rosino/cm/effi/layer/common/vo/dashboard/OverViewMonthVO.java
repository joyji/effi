package com.rosino.cm.effi.layer.common.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-09 20:53
 * @Description：
 */
@Schema(description = "移动端 - 上线总览（月度） Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OverViewMonthVO {
    @Schema(description = "各看板")
    private List<Board> boards;

    @Schema(description = "子公司部门统计")
    private List<Department> childrenDepartments;

    @Schema(description = "前台部门统计")
    private List<Department> frontDepartments;

    @Schema(description = "中台部门统计")
    private List<Department> midDepartments;

    @Schema(description = "后台部门统计")
    private List<Department> backDepartments;

    @Data
    public static class Board {
        @Schema(description = "看板ID")
        private String boardId;

        @Schema(description = "看板名称")
        private String boardName;

        @Schema(description = "上线数量")
        private Integer totalOnline;

        @Schema(description = "部门需求")
        private List<Department> department;
    }

    @Data
    public static class Department {
        @Schema(description = "部门id")
        private String departmentId;

        @Schema(description = "部门名称")
        private String proposerDepartment;

        @Schema(description = "看板ID")
        private String boardId;

        @Schema(description = "需求数量")
        private Integer demand;

        @Schema(description = "特性数量")
        private Integer feature;

        @Schema(description = "工作量")
        private BigDecimal workload;

        @Schema(description = "平均落地时效")
        private BigDecimal average;
    }

}
