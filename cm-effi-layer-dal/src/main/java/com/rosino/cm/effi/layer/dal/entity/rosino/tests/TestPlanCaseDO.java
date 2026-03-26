package com.rosino.cm.effi.layer.dal.entity.rosino.tests;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-17 15:14
 * @Description：
 */
@Data
@TableName("t_cmel_test_plan_case")
public class TestPlanCaseDO {
    private Long id;

    private String code;

    private String title;

    //前置条件
    private String precondition;

    private Long moduleId;

    private String remark;

    //用例类型
    private String caeType;

    //用例类型枚举值
    private int caseTypeCode;

    //优先级
    private int priority;

    //状态
    private String state;

    //状态枚举值
    private int stateCode;

    private Long programId;

    //维护人id
    private String maintainerId;

    //维护人
    private String maintainer;

    //创建人id
    private String creatorId;

    //创建人
    private String creator;

    private Long planId;

    //执行结果码值
    private int resultCode;

    //执行结果
    private String result;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private Long parentId;

    private Long versionId;

    private int version;

    //负责人id
    private String assigneeId;

    //负责人
    private String assignee;

    //执行者id
    private String executorId;

    //执行者
    private String executor;
}
