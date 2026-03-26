package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 10:03
 * @Description：
 */
@Data
@TableName("t_cmel_user_data")
@KeySequence("t_cmel_user_data_id_seq")
public class UserDataDO {

    @TableId
    private Long id;

    private Long userId;

    private String oneId;

    //企微交流人数
    private String qywxNum;

    //企微内部群
    private String qywxInnerNum;

    //企微外部群
    private String qywxOuterNum;

    //企微总群数
    private String qywxTotalNum;

    //企微总聊天记录数
    private String qywxTotalRecordNum;

    //企微最早发送时间
    private String qywxEarliestSendTime;

    //企微最晚发送时间
    private String qywxLatestSendTime;

    //企微每天发送消息数
    private String qywxDailySendNum;

    //CRM创建法人客户数
    private String crmCreateLegalCustomerNum;

    //CRM创建渠道客户数
    private String crmCreateChannelCustomerNum;

    //DevOps创建需求数
    private String devOpsCreateIssueNum;

    //DevOps代码行数
    private String devOpsCodeLineNum;

    //DevOps代码提交次数
    private String devOpsCodeCommitNum;

    //DevOps参与开发系统数
    private String devOpsParticipateSystemNum;

    //DevOps参与迭代数
    private String devOpsParticipateIterationNum;

    //DevOps 工时
    private String devOpsWorkHours;

    //DevOps 缺陷数
    private String devOpsBugNum;

    //DevOps 任务数
    private String devOpsTaskNum;

    //Eleasing处理待办数
    private String eleasingHandleTodoNum;

    //Eleasing发起流程数
    private String eleasingStartProcessNum;

    //Eleasing项目经理项目数
    private String eleasingProjectManagerProjectNum;

    //Eleasing一年合同制作数
    private String eleasingOneYearContractNum;

    //ELeaisng起租合同数
    private String eleasingRentContractNum;

    //Eleasing投放金额
    private String eleasingPutMoney;

    //Eleasing最早审批时间
    private String eleasingEarliestApprovalTime;

    //Eleasing最晚审批时间
    private String eleasingLatestApprovalTime;

    //Eleasing处理最多的流程
    private String eleasingHandleMostProcess;

    //Eleasing处理最多流程的次数
    private String eleasingHandleMostProcessNum;

    //新小微处理待办数
    private String xwHandleTodoNum;

    //新小微发起流程数
    private String xwStartProcessNum;

    //新小微项目经理项目数
    private String xwProjectManagerProjectNum;

    //新小微一年合同制作数
    private String xwOneYearContractNum;

    //新小微起租合同数
    private String xwRentContractNum;

    //新小微投放金额
    private String xwPutMoney;

    //新小微最早审批时间
    private String xwEarliestApprovalTime;

    //新小微最晚审批时间
    private String xwLatestApprovalTime;

    //新小微处理最多的流程
    private String xwHandleMostProcess;

    //新小微处理最多流程的次数
    private String xwHandleMostProcessNum;

    // --- 年度账单持久化字段 ---

    /** 打卡天数 */
    private Integer oaClockDays;

    /** 出差次数 */
    private String oaTravelNum;

    /** 到访城市总数 */
    private Integer oaCityCount;

    /** 城市列表 (顿号分隔) */
    private String oaAreaList;

    /** 高光月份 */
    private String oaPeakMonth;

    /** 高光月份流程数 */
    private String oaPeakCount;

    /** 平均审批耗时 */
    private String oaAvgApprovalTime;

    /** 超越百分比 */
    private String oaSurpassRate;

    /** P7 随机抽取的年度寄语 */
    private String reportRandomWish;

    /** P8 年度关键词 */
    private String reportP8Keyword;

    /** P8 荣誉称号 */
    private String reportP8Honor;

    /** P8 年度人设寄语 */
    private String reportP8Wish;

    /** 用户姓名(全名) */
    private String reportFullName;

    /** 处理后的名字(2字) */
    private String reportName;

    /** 性别(男/女) */
    private String reportGender;

    /** 角色名称 */
    private String reportRole;

    /** 报文是否已生成并落库 */
    private Boolean reportGenerated;

    // --- getAllData OA 计算字段 ---

    /** 入职天数 */
    private Integer oaEntryDays;

    /** 最早打卡时间 */
    private String oaEarliestAttendance;

    /** 最晚打卡时间 */
    private String oaLatestAttendance;

    /** 出差总里程(公里) */
    private java.math.BigDecimal oaTravelMileage;

    /** OA流程处理数 */
    private Integer oaProcessCount;

    /** OA登录次数 */
    private Integer oaLoginCount;

    /** OA申请数 */
    private Integer oaApplyCount;

    // --- getAllData 审批计算字段 ---

    /** 处理流程数 */
    private String approvalProcessNum;

    /** 待办数 */
    private String approvalTodoNum;

    /** 发起项目总数 */
    private String approvalTotalProjectNum;

    /** 发起合同总数 */
    private String approvalTotalContractNum;

    /** 项目最高数 */
    private String approvalPeakProjectNum;

    /** 项目最高月份 */
    private String approvalPeakProjectMonth;

    /** 合同最高数 */
    private String approvalPeakContractNum;

    /** 合同最高月份 */
    private String approvalPeakContractMonth;

    /** 最早审批时间 */
    private String approvalEarliestTime;

    /** 最晚审批时间 */
    private String approvalLatestTime;

    // --- getAllData 角色信息 ---

    /** 部门名称 */
    private String reportDeptName;

    /** 岗位名称 */
    private String reportPostName;

    /** 经租系统平均审批时效 */
    private Double jzAvgApprovalTime;

    /** 经租发起流程总数 */
    private Integer jzStartProcessTotalNum;

    /** 经租最多发起月份 */
    private String jzMostStartMonth;

    /** 经租最多发起流程数 */
    private Integer jzMostStartProcessNum;

}
