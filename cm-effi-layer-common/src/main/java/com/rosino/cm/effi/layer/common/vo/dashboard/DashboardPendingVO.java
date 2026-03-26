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
 * @CreateTime: 2025-11-07 10:18
 * @Description：
 */
@Schema(description = "移动端 - 看板接口 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardPendingVO {

    @Schema(description = "各看板的待交付数量")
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
    public static  class Board {

        @Schema(description = "看板ID")
        private String boardId;

        @Schema(description = "看板名称")
        private String boardName;

        @Schema(description = "待交付数量")
        private Integer pendingCount;

        @Schema(description = "各部门统计")
        private List<Department> boardDepartments;
    }

    @Data
    public static  class Department {

        @Schema(description = "部门id")
        private String departmentId;

        @Schema(description = "部门名称")
        private String proposerDepartment;

        @Schema(description = "看板ID")
        private String boardId;

        @Schema(description = "需求数")
        private Integer demand;

        @Schema(description = "特性数")
        private Integer feature;

        @Schema(description = "用户故事数")
        private Integer story;

        @Schema(description = "工作量")
        private Double workload;

        @Schema(description = "预估工作量")
        private BigDecimal estimated;
    }
}
