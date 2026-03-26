package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class QualitativeSyncResultVO {

    /** 处理的任务总数 */
    private Integer total = 0;

    /** 同步成功数 */
    private Integer success = 0;

    /** 同步失败数 */
    private Integer fail = 0;

    /** 跳过数（如用户缺少 oneId） */
    private Integer skip = 0;

    /** 失败详情 */
    private List<String> failDetails = new ArrayList<>();
}
