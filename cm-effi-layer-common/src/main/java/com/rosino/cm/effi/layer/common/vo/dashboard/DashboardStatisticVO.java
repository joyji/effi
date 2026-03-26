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
 * @CreateTime: 2025-11-09 17:57
 * @Description：
 */
@Schema(description = "移动端 - 需求统计详情（看板/部门） Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatisticVO {
    /**
     * - `status[]`: 指定维度下的状态分布（`status`, `count`, `ratio`）
     * - `throughput[]`: 月度吞吐量（`month`, `pool`, `online`）
     * - `workload[]`: 月度工作量（`month`, `workload`, `saturation`）
     * - `leadtime[]`: 月度平均交付时长（`month`, `avgLeadtime`, `demandCount`）
     */

    @Schema(description = "状态")
    private List<Status> status;

    @Schema(description = "吞吐量")
    private List<Throughput> throughput;

    @Schema(description = "工作量")
    private List<Workload> workload;

    @Schema(description = "平均交付时长")
    private List<Leadtime> leadtime;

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
    public static class Throughput {
        @Schema(description = "月份")
        private String month;

        @Schema(description = "入池数量")
        private Integer pool;

        @Schema(description = "已上线数")
        private Integer online;
    }

    @Data
    public static class Workload {
        @Schema(description = "月份")
        private String month;

        @Schema(description = "工作量")
        private BigDecimal workload;

        @Schema(description = "饱和度")
        private Double saturation;
    }

    @Data
    public static class Leadtime {
        @Schema(description = "月份")
        private String month;

        @Schema(description = "平均交付时长")
        private BigDecimal avgLeadtime;

        @Schema(description = "需求数")
        private Integer demandCount;
    }


}
