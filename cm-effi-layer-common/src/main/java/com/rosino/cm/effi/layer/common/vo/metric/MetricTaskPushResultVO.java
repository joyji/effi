package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MetricTaskPushResultVO {

    // ---- 任务创建统计 ----

    /** 新创建的任务数 */
    private Integer taskCreated = 0;

    /** 已存在（跳过）的任务数 */
    private Integer taskExisted = 0;

    /** 因缺少角色/方案而跳过的用户数 */
    private Integer taskSkipped = 0;

    // ---- 企微推送统计 ----

    /** 需推送的评分人总数 */
    private Integer total = 0;

    /** 推送成功数 */
    private Integer success = 0;

    /** 推送失败数 */
    private Integer fail = 0;

    /** 推送失败详情 */
    private List<String> failDetails = new ArrayList<>();
}
