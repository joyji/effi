package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 年度账单缓存表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_cmel_user_report_cache")
@KeySequence("t_cmel_user_report_cache_id_seq")
public class UserReportCacheDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * OneID
     */
    private String oneId;

    private String devopsId;

    // ========== 基础信息 ==========
    /**
     * 性别 (男/女)
     */
    private String gender;

    /**
     * 姓名
     */
    private String fullName;

    /**
     * 处理后的名字(2字)
     */
    private String name;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 岗位名称
     */
    private String postName;

    /**
     * 核心月度角色 (前台/中台/后台/信息部/经营班子)
     */
    private String role;

    // ========== 资产与概览 ==========
    /**
     * 入职日期
     */
    private LocalDate entryDate;

    /**
     * 入职天数
     */
    private Integer entryDays;

    /**
     * 年度企微消息总数
     */
    private Long qywxMsgNum;

    /**
     * 年度企微沟通人数
     */
    private Integer qywxChatNum;

    /**
     * 年度总群数
     */
    private Integer qywxGroupNum;

    /**
     * 平均每天发送企微消息数
     */
    private String qywxDailySendNum;

    /**
     * 企微内部群数
     */
    private Integer qywxInnerNum;

    /**
     * 企微外部群数
     */
    private Integer qywxOuterNum;

    /**
     * 企微最早发送时间
     */
    private String qywxEarliestSendTime;

    /**
     * 企微最晚发送时间
     */
    private LocalDateTime qywxLatestSendTime;

    // ========== 邮件统计 (新) ==========
    /**
     * 年度发送邮件总数
     */
    private Integer emailCount;

    /**
     * 最晚发送邮件时间 (格式: yyyy-MM-dd HH:mm:ss)
     */
    private LocalDateTime latestEmailTime;

    // ========== 打卡时刻 ==========
    /**
     * 打卡天数
     */
    private Integer clockDays;

    /**
     * 年度最早打卡时间 (格式: HH:mm:ss)
     */
    private String oaEarliestClockTime;

    /**
     * 年度最晚打卡时间 (格式: HH:mm:ss)
     */
    private LocalDateTime oaLatestClockTime;

    /**
     * 加班次数
     */
    private Integer oaOverTimeCount;

    // ========== 足迹与忙碌 ==========
    /**
     * 年度出差总次数
     */
    private Integer travelCount;

    /**
     * 年度出差总里程(公里)
     */
    private BigDecimal travelMileage;

    /**
     * 年度频率最高的出差城市
     */
    private String travelMostCity;

    /**
     * 年度到访城市总数
     */
    private Integer travelCityCount;

    /**
     * 城市列表 (顿号分隔)
     */
    private String travelAreaList;

    // ========== 审批汇总 ==========
    /**
     * 总待办数
     */
    private Integer approvalTodoNum;

    /**
     * 总处理流程数
     */
    private Integer approvalProcessNum;

    /**
     * 发起项目总数
     */
    private Integer approvalTotalProjectNum;

    /**
     * 发起合同总数
     */
    private Integer approvalTotalContractNum;

    /**
     * OA流程处理数
     */
    private Integer oaProcessCount;

    /**
     * OA申请数
     */
    private Integer oaApplyCount;

    /**
     * 新小微系统年度审批数
     */
    private Integer xwApprovalCount;

    /**
     * Eleasing系统年度审批数
     */
    private Integer elApprovalCount;

    // ========== 效率与高光 ==========
    /**
     * OA平均审批时效 (小时)
     */
    private String oaAvgApprovalTime;

    /**
     * 新小微平均审批时效 (小时)
     */
    private String xwAvgApprovalTime;

    /**
     * Eleasing平均审批时效 (小时)
     */
    private String elAvgApprovalTime;

    /**
     * 审批效率超越率
     */
    private String oaSurpassRate;

    /**
     * OneID系统登录次数
     */
    private Integer oaLoginCount;

    // ========== 峰值统计 ==========
    /**
     * 项目峰值数
     */
    private Integer approvalPeakProjectNum;

    /**
     * 项目峰值月份 (格式: 2025-XX)
     */
    private String approvalPeakProjectMonth;

    /**
     * 合同峰值数
     */
    private Integer approvalPeakContractNum;

    /**
     * 合同峰值月份 (格式: 2025-XX)
     */
    private String approvalPeakContractMonth;

    /**
     * OA审批最高峰月份 (格式: 2025-XX)
     */
    private String oaPeakApprovalMonth;

    /**
     * OA审批最高峰月份的处理数
     */
    private Integer oaPeakApprovalCount;

    /**
     * 新小微审批最高峰月份 (格式: 2025-XX)
     */
    private String xwPeakApprovalMonth;

    /**
     * 新小微审批最高峰月份的处理数
     */
    private Integer xwPeakApprovalCount;

    /**
     * 新小微最晚审批时刻
     */
    private LocalDateTime xwApprovalLatestTime;

    /**
     * Eleasing审批最高峰月份 (格式: 2025-XX)
     */
    private String elPeakApprovalMonth;

    /**
     * Eleasing审批最高峰月份的处理数
     */
    private Integer elPeakApprovalCount;

    /**
     * Eleasing最晚审批时刻
     */
    private LocalDateTime elApprovalLatestTime;

    /**
     * 最早审批时刻
     */
    private String approvalEarliestTime;

    /**
     * 最晚审批时刻
     */
    private LocalDateTime approvalLatestTime;

    // ========== 信息部专属 ==========
    /**
     * DevOps参与系统数
     */
    private Integer devopsSystemCount;

    /**
     * DevOps参与迭代数
     */
    private Integer devopsIterationCount;

    /**
     * DevOps系统正常运行时间/率
     */
    private String devopsUptime;

    /**
     * DevOps投入总工时
     */
    private String devopsWorkHours;

    // ========== 年度人设/寄语 ==========
    /**
     * P7 随机生成的年度寄语
     */
    private String randomWish;

    /**
     * P8 年度关键词
     */
    private String p8Keyword;

    /**
     * P8 年度荣誉称号
     */
    private String p8Honor;

    /**
     * P8 年度人设寄语
     */
    private String p8Wish;

    // ========== 元信息 ==========
    /**
     * 数据是否已计算生成标志 (false:未生成, true:已生成)
     */
    private Boolean reportGenerated;
}
