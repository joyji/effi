package com.rosino.cm.effi.layer.dal.entity.rosino.tests;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-20 13:35
 * @Description：
 */
@Data
@TableName("t_cmel_test_plan_case_executions")
public class TestPlanCaseExecutionDO {

    private Long id;

    private String title;

    private String result;

    private int resultCode;

    private Long testPlanId;

    private Long testPlanCaseId;

    private String creatorId;

    private String creator;

    private String executorId;

    private String executor;

    private Long programId;

    private LocalDateTime executedTime;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
