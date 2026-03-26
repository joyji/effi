package com.rosino.cm.effi.layer.common.vo.metric;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MetricQuantSyncResultVO {

    private Integer total = 0;

    private Integer success = 0;

    private Integer fail = 0;

    private Integer miss = 0;

    private List<MetricQuantSyncItemVO> items = new ArrayList<>();
}
