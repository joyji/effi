package com.rosino.cm.effi.layer.common.vo.pmo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-17 14:07
 * @Description：
 */
@Schema(description = "管理后台 - 登录日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MonthExcelRespVO {

    @Schema(description = "姓名", example = "张三")
    @ExcelProperty("姓名")
    private String userName;

    //科室
    @Schema(description = "科室", example = "产品室")
    @ExcelProperty("科室")
    private String deptName;

    //人员类型
    @Schema(description = "人员类型", example = "人力外包")
    @ExcelProperty("人员类型")
    private String userType;

    //岗位名称
    @Schema(description = "岗位名称", example = "产品经理")
    @ExcelProperty("岗位名称")
    private String postName;

    //域账号
    @Schema(description = "域账号", example = "zhangsan")
    @ExcelProperty("域账号")
    private String userCode;

    //入职日期
    @Schema(description = "入职日期", example="2025-08-05")
    @ExcelProperty("入职日期")
    private LocalDate entryDate;

    //离职日期
    @Schema(description = "离职日期", example="2025-08-05")
    @ExcelProperty("离职日期")
    private LocalDate leaveDate;

    //基准工时
    @Schema(description = "基准工时", example = "180")
    @ExcelProperty("基准工时")
    private BigDecimal baseHours;

    //实际工时
    @Schema(description = "实际工时", example = "180")
    @ExcelProperty("实际工时")
    private BigDecimal actualHours;

    //任务工时
    @Schema(description = "任务工时", example = "180")
    @ExcelProperty("任务工时")
    private BigDecimal taskHours;

    //应出勤天数
    @Schema(description = "应出勤天数", example="23")
    @ExcelProperty("应出勤天数")
    private BigDecimal attendDays;

    //打卡天数
    @Schema(description = "打卡天数", example="22.5")
    @ExcelProperty("打卡天数")
    private BigDecimal checkDays;

    //计费出勤天数
    @Schema(description = "计费出勤天数", example="22.5")
    @ExcelProperty("计费出勤天数")
    private BigDecimal billingDays;

    //代码数据
    @Schema(description = "新增代码行数", example="23")
    @ExcelProperty("新增代码行数")
    private Integer addCodeLint;

    @Schema(description = "删除代码行数", example="23")
    @ExcelProperty("删除代码行数")
    private Integer delCodeLint;

    //总任务数
    @Schema(description = "总任务数", example="23")
    @ExcelProperty("总任务数")
    private Integer totalTaskNum;

    //未按计划完成任务数
    @Schema(description = "未按计划完成任务数", example="23")
    @ExcelProperty("未按计划完成任务数")
    private Integer completeTaskNum;

    //缺陷
    @Schema(description = "缺陷总数", example="23")
    @ExcelProperty("缺陷总数")
    private Integer defectNum;

    //L1缺陷数
    @Schema(description = "L1缺陷数", example="23")
    @ExcelProperty("L1缺陷数")
    private Integer l1DefectNum;

    //L1缺陷 修复时长
    @Schema(description = "L1缺陷 修复时长", example="23")
    @ExcelProperty("L1缺陷 修复时长")
    private BigDecimal l1DefectFixTime;

    //L1缺陷 开发修复时长
    @Schema(description = "L1缺陷 测试修复时长", example="23")
    @ExcelProperty("L1缺陷 测试修复时长")
    private BigDecimal l1DefectTestFixTime;

    //L2缺陷数
    @Schema(description = "L2缺陷数", example="23")
    @ExcelProperty("L2缺陷数")
    private Integer l2DefectNum;

    //L2缺陷 开发修复时长
    @Schema(description = "L2缺陷 修复时长", example="23")
    @ExcelProperty("L2缺陷 修复时长")
    private BigDecimal l2DefectFixTime;

    //L1缺陷 测试修复时长
    @Schema(description = "L2缺陷 测试修复时长", example="23")
    @ExcelProperty("L2缺陷 测试修复时长")
    private BigDecimal l2DefectTestFixTime;

    //L3缺陷数
    @Schema(description = "L3缺陷数", example="23")
    @ExcelProperty("L3缺陷数")
    private Integer l3DefectNum;

    //L3缺陷 修复时长
    @Schema(description = "L3缺陷 修复时长", example="23")
    @ExcelProperty("L3缺陷 修复时长")
    private BigDecimal l3DefectFixTime;

    //L3缺陷 测试修复时长
    @Schema(description = "L3缺陷 测试修复时长", example="23")
    @ExcelProperty("L3缺陷 测试修复时长")
    private BigDecimal l3DefectTestFixTime;

    //L4缺陷数
    @Schema(description = "L4缺陷数", example="23")
    @ExcelProperty("L4缺陷数")
    private Integer l4DefectNum;

    //L4缺陷 修复时长
    @Schema(description = "L4缺陷 修复时长", example="23")
    @ExcelProperty("L4缺陷 修复时长")
    private BigDecimal l4DefectFixTime;

    //L4缺陷 测试修复时长
    @Schema(description = "L4缺陷 测试修复时长", example="23")
    @ExcelProperty("L4缺陷 测试修复时长")
    private BigDecimal l4DefectTestFixTime;

    //Reopen缺陷数
    @Schema(description = "Reopen缺陷数", example="23")
    @ExcelProperty("Reopen缺陷数")
    private Integer reopenDefectNum;

    //生产缺陷数
    @Schema(description = "生产缺陷数", example="23")
    @ExcelProperty("生产缺陷数")
    private Integer productionDefectNum;

    //L1生产缺陷数
    @Schema(description = "L1生产缺陷数", example="23")
    @ExcelProperty("L1生产缺陷数")
    private Integer l1ProductionDefectNum;

    //L2生产缺陷数
    @Schema(description = "L2生产缺陷数", example="23")
    @ExcelProperty("L2生产缺陷数")
    private Integer l2ProductionDefectNum;

    //L3生产缺陷数
    @Schema(description = "L3生产缺陷数", example="23")
    @ExcelProperty("L3生产缺陷数")
    private Integer l3ProductionDefectNum;

    //L4生产缺陷数
    @Schema(description = "L4生产缺陷数", example="23")
    @ExcelProperty("L4生产缺陷数")
    private Integer l4ProductionDefectNum;

    //编写测试用例总数
    @Schema(description = "编写测试用例总数", example="23")
    @ExcelProperty("编写测试用例总数")
    private Integer writeTestCaseNum;

    //测试执行数
    @Schema(description = "测试执行数", example="23")
    @ExcelProperty("测试执行数")
    private Integer testExecuteNum;

    //提出缺陷数
    @Schema(description = "提出缺陷数", example="23")
    @ExcelProperty("提出缺陷数")
    private Integer testDefectNum;
}
