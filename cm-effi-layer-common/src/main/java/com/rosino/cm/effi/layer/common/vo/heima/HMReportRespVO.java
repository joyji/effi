package com.rosino.cm.effi.layer.common.vo.heima;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "年度账单报文 Response VO")
@Data
public class HMReportRespVO {

    @Schema(description = "角色名称", example = "前台")
    private String roleName;

    @Schema(description = "分页内容")
    private List<PageBlock> pages;

    @Schema(description = "关键数值数据")
    private ReportValues values;

    @Data
    public static class PageBlock {
        @Schema(description = "页面标识", example = "P1")
        private String pageId;

        @Schema(description = "主标题")
        private String title;

        @Schema(description = "副标题")
        private String subTitle;

        @Schema(description = "主文案")
        private String content;

        @Schema(description = "注解")
        private String annotation;

        @Schema(description = "金句")
        private String goldenSentence;

        @Schema(description = "高光时刻")
        private String highlight;

        @Schema(description = "落款/寄语")
        private String footer;

        @Schema(description = "标签列表")
        private List<String> tags;
    }

    @Data
    public static class ReportValues {
        // ========== 标识信息 ==========
        @Schema(description = "用户唯一OneID")
        private String oneId;

        // ========== 用户基本信息 ==========
        @Schema(description = "用户姓名(全名)")
        private String fullName;

        @Schema(description = "性别(男/女)")
        private String gender;

        @Schema(description = "角色名称")
        private String role;

        // ========== P1：初见与陪伴 ==========
        @Schema(description = "[P1] 姓名(2字全名或末2字)")
        private String name;

        @Schema(description = "[P1] 入职日期 yyyy-MM-dd")
        private String entryDate;

        @Schema(description = "[P1] 入职天数")
        private Integer entryDays;

        @Schema(description = "[P1/信息部] 打卡天数")
        private Integer clockDays;

        // ========== P2：连接与协作 ==========
        @Schema(description = "[P2] 企微交互人数")
        private String interactNum;

        @Schema(description = "[P2/后台] 企微消息总数")
        private String msgNum;

        @Schema(description = "[P2] 企微群聊数")
        private String groupNum;

        @Schema(description = "[P2] OA流程处理数")
        private String oaNum;

        @Schema(description = "[P2/信息部] 技术支持/待办数")
        private String todoNum;

        @Schema(description = "[P4/P5] 流程/审批处理数")
        private String processNum;

        @Schema(description = "[P3/1228中后台] 业务系统审批数")
        private String bisNum;

        // ========== P3：奋斗与时刻 ==========
        @Schema(description = "[P3] 最早上班日期 yyyy-MM-dd")
        private String earliestDate;

        @Schema(description = "[P3] 最早上班时间 HH:mm:ss")
        private String earliestTime;

        @Schema(description = "[P3] 最晚下班/审批日期 yyyy-MM-dd")
        private String latestDate;

        @Schema(description = "[P3] 最晚下班/审批时间 HH:mm:ss")
        private String latestTime;

        @Schema(description = "[P4/1228] 最晚行为描述(打卡/邮件/流程)")
        private String latestActionName;

        // ========== P4：足迹与忙碌 ==========
        @Schema(description = "[P4/前台] 出差次数")
        private String travelNum;

        @Schema(description = "[P4/前台] 到访城市数量")
        private Integer cityCount;

        @Schema(description = "[P4/前台] 到访城市列表(顿号分隔)")
        private String areaList;

        @Schema(description = "[P3/1228前台] 出差里程")
        private String travelMileage;

        @Schema(description = "[P4/1228] 企微消息超越率展示话术")
        private String surpassMsg;

        @Schema(description = "[P3/1228] 出差超越率展示话术")
        private String surpassTravel;

        @Schema(description = "[P3/1228] 流程审批超越率展示话术")
        private String surpassApproval;

        // ========== P5：投入与专注 ==========
        @Schema(description = "[P3/P5] 高光月份(1-12)")
        private String peakMonth;

        @Schema(description = "[P3] 高光日期(1-31)")
        private String peakDay;

        @Schema(description = "[P5] 高光月流程发起数")
        private String peakCount;

        @Schema(description = "[P5/中后台] 平均审批时效(小时)")
        private String avgTime;

        @Schema(description = "[P5/中后台] 超越同事百分比")
        private String surpassRate;

        @Schema(description = "[P5/前台] 登录次数(暂无数据)")
        private Integer loginCount;

        @Schema(description = "[P5] 登录次数(暂无数据)")
        private String loginCountName;

        @Schema(description = "[P5/1228] 业务高峰超越率展示话术")
        private String surpassPeak;

        // ========== 信息部专属 ==========
        @Schema(description = "[P5/信息部] 系统运行小时数", example = "8760")
        private String uptime;

        @Schema(description = "[P4/信息部] 参与建设系统数")
        private String systemNum;

        @Schema(description = "[P4/信息部] 参与迭代次数")
        private String iterationNum;

        @Schema(description = "[P5/信息部] 开发工时(小时)")
        private String workTime;

        // ========== P7：年度寄语 ==========
        @Schema(description = "[P7] 随机祝福语(3条换行拼接)")
        private String randomWish;

        // ========== P8：年度人设 ==========
        @Schema(description = "[P8] 年度关键词")
        private String p8Keyword;

        @Schema(description = "[P8] 荣誉称号")
        private String p8Honor;

        @Schema(description = "[P8] 年度人设寄语")
        private String p8Wish;
    }
}
