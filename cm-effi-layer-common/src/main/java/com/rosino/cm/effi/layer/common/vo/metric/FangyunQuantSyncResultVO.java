package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 从方云同步定量指标分数的结果 VO
 */
@Data
public class FangyunQuantSyncResultVO {

    /** 处理的任务总数 */
    private Integer total = 0;

    /** 同步成功的指标项数 */
    private Integer success = 0;

    /** 同步失败的指标项数 */
    private Integer fail = 0;

    /**
     * 未命中数（方云无该员工/指标数据）
     */
    private Integer miss = 0;

    /** 跳过数（无方案映射等配置缺失导致整个任务跳过） */
    private Integer skip = 0;

    /** 失败/跳过详情 */
    private List<String> failDetails = new ArrayList<>();
}
