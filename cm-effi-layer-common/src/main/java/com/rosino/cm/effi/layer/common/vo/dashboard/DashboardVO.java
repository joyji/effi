package com.rosino.cm.effi.layer.common.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-07 16:46
 * @Description：
 */
@Schema(description = "移动端 - 需求统计 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardVO {

    @Schema(description = "各状态")
    private List<Status> status;

    @Schema(description = "各看板")
    private List<Board> boards;

    @Data
    public static class Status {

        @Schema(description = "状态")
        private String status;

        @Schema(description = "数量")
        private Integer count;

        @Schema(description = "占比")
        private Double ratio;
    }

    @Data
    public static class Board {
        @Schema(description = "看板ID")
        private String boardId;

        @Schema(description = "看板名称")
        private String boardName;

        @Schema(description = "需求数")
        private Integer total;

        @Schema(description = "已上线量")
        private Integer online;

        @Schema(description = "部门统计")
        private List<Department> departments;

        @Data
        public static class Department {
            @Schema(description = "部门id")
            private String departmentId;

            @Schema(description = "部门名称")
            private String proposerDepartment;

            @Schema(description = "需求数")
            private Integer total;

            @Schema(description = "已上线量")
            private Integer online;

        }

    }

}
