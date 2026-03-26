package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-16 13:56
 * @Description：
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
@TableName("t_cmel_workloads_detail")
public class WorkLoadsDetailDO extends BaseDO {

    @TableId
    private Long id;

    private Long workloadId;

    private String creatorId;

    private String owner;

    private String ownerId;

    private BigDecimal duration;

    private String description;

    private LocalDateTime registerTime;

    private Long targetId;

    private String targetType;

    private String targetTitle;
}
