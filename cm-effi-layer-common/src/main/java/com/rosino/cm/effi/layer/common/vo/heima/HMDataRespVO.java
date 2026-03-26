package com.rosino.cm.effi.layer.common.vo.heima;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 16:05
 * @Description：
 */
@Schema(description = "黑马数据 Response VO")
@Data
public class HMDataRespVO {

    @Schema(description = "用户信息")
    private RoleData roleData;

    @Schema(description = "HR数据")
    private OA oa;

    @Schema(description = "企微数据")
    private Wecom wecom;

    //奋斗与时刻
    @Schema(description = "邮箱数据")
    private EmailData emailData;

    //审批数据
    @Schema(description = "新小微流程数据")
    private ApprovalData approval;

    //devops数据
    @Schema(description = "devops数据")
    private DevopsData devops;

    //关键词
    @Schema(description = "关键词")
    private List<String> keyword;


    @Data
    public static class RoleData {
        @Schema(description = "角色", example = "前台")
        private String role;

        @Schema(description = "部门信息", example = "1")
        private String deptName;

        @Schema(description = "性别", example = "男")
        private String sex;

        @Schema(description = "工号", example = "2025-12-19")
        private String workNo;

        @Schema(description = "证件照", example = "https://mzy-outernet-stg.rosino.com/out/file/biz-mit-stg1/public/heimaavatar/10001068.jpg")
        private String IDphoto;

        @Schema(description = "岗位名称", example = "Java开发工程师")
        private String postName;
    }

    @Data
    public static class DevopsData {
        //1 工时  2 任务
        @Schema(description = "1 工时", example = "1")
        private String workTime;

        @Schema(description = "2、任务数", example = "1")
        private String taskNum;

        //DevOps 缺陷数
        @Schema(description = "DevOps 缺陷数", example = "1")
        private String devOpsBugNum;

        //DevOps创建需求数
        @Schema(description = "DevOps 创建需求数", example = "1")
        private String devOpsCreateIssueNum;

        //DevOps代码行数
        @Schema(description = "DevOps 代码行数", example = "1")
        private String devOpsCodeLineNum;

        //DevOps代码提交次数
        @Schema(description = "DevOps 代码提交次数", example = "1")
        private String devOpsCodeCommitNum;

        //DevOps参与开发系统数
        @Schema(description = "DevOps参与开发系统数", example = "1")
        private String devOpsParticipateSystemNum;

        //DevOps参与迭代数
        @Schema(description = "DevOps参与迭代数", example = "1")
        private String devOpsParticipateIterationNum;
    }


    @Data
    public static class ApprovalData {
        // 1、业务系统平均审批时间  2、审批时间排名  3、处理流程数 4、发起项目数 5、发起合同数
        @Schema(description = "最早审批神剑", example = "1")
        private String earliestApprovalTime;

        @Schema(description = "最晚审批时间", example = "1")
        private String latestApprovalTime;

        @Schema(description = "待办数", example = "1")
        private String todoNum;

        @Schema(description = "审核数", example = "1")
        private String processNum;

        @Schema(description = "项目最高数", example = "1")
        private String initiateProjectNum;

        @Schema(description = "项目最高数月份", example = "1")
        private String monthProject;

        @Schema(description = "合同最高数", example = "1")
        private String initiateContractNum;

        @Schema(description = "合同最高数月份", example = "1")
        private String contractMonth;

        @Schema(description = "总合同数", example = "1")
        private String totalContractNum;

        @Schema(description = "总项目数", example = "1")
        private String totalProjectNum;
    }

    @Data
    public static class EmailData {

        @Schema(description = "总共发送邮件数", example = "2025-12-19  16:16:43")
        private String totalSendMailNum;

        @Schema(description = "平均发送邮件数", example = "1")
        private String avgSendMailNum;

        //1. 考勤最早  2、考勤最晚工作时间  3、企微最早时间 4、 企微最晚时间  5、邮件最早 6. 邮件最晚时间
        @Schema(description = "5、邮件最早", example = "2025-12-19  16:16:43")
        private String earliestEmail;

        @Schema(description = "6. 邮件最晚时间", example = "2025-12-19  16:16:43")
        private String latestEmail;

    }


    @Data
    public static class OA {

        //1. 入职日期 (人事)2. 入职天数 (计算)3. 累计打卡天数 (考勤)

        @Schema(description = "入职日期", example = "2025-12-19")
        private LocalDate entryDate;

        @Schema(description = "入职天数", example = "1")
        private Integer entryDays;

        @Schema(description = "累计打卡天数", example = "1")
        private Integer clockDays;

        @Schema(description = "1. 考勤最早", example = "2025-12-19 16:16:43")
        private String earliestAttendance;

        @Schema(description = "2、考勤最晚工作时间", example = "2025-12-19  16:16:43")
        private String latestAttendance;

        @Schema(description = "OA流程处理数", example = "1")
        private String oaNum;

        @Schema(description = "OA流程发起数", example = "1")
        private String oaApplyNum;

        @Schema(description = "OA出差次数", example = "1")
        private String travelNum;

        @Schema(description = "OA出差里程", example = "1")
        private Double travelMileage;

        @Schema(description = "平均审批时效", example = "1")
        private BigDecimal avgApprovalTime;

        @Schema(description = "OA登录次数", example = "1")
        private Integer oaLoginCount;

    }

    @Data
    public static class Wecom {
        //1. 企微收/发消息数2. 交互人数 3.群聊数 4. OA流程处理数
        @Schema(description = "企微收/发消息数", example = "1")
        private String msgNum;

        @Schema(description = "交互人数", example = "1")
        private String interactNum;

        @Schema(description = "群聊数", example = "1")
        private String groupNum;

        @Schema(description = "3、企微最早时间", example = "2025-12-19  16:16:43")
        private String earliestWecom;

        @Schema(description = "4、企微最晚时间", example = "2025-12-19  16:16:43")
        private String latestWecom;

    }


}
