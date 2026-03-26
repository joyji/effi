package com.rosino.cm.effi.layer.controller.app;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.dto.*;
import com.rosino.cm.effi.layer.common.enums.ProjectLevelEnum;
import com.rosino.cm.effi.layer.common.vo.*;
import com.rosino.cm.effi.layer.service.EpicRequirementService;
import com.rosino.cm.effi.layer.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;


/**
 * <p>
 * 需求数据看板 前端控制器
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Tag(name = "需求数据看板前端控制器")
@Slf4j
@RestController
@RequestMapping("/requirementDataBoard")
public class RequirementDataBoardController {

    @Autowired
    private ProjectService projectService;
    @Autowired
    private EpicRequirementService epicRequirementService;

    @Operation(summary = "效能数字化项目分级分布查询接口")
    @GetMapping("/queryProjectLevelCount")
    public CommonResult queryProjectLevelCount() {
        List<ProjectLevelCountVO> projectLevelCountDOS = projectService.queryProjectLevelCount();
        return success(projectLevelCountDOS);
    }

    /**
     *   系统/项目清单查询接口
     *   分级标识：公司重点/部门重点/一般项目/常规迭代
     * @return
     */
    @Operation(summary = "系统/项目清单查询接口")
    @PostMapping("/querySystemProjectList")
    public CommonResult querySystemProjectList(@RequestBody ProjectDTO projectDTO) {
        List<ProjectVO> projectVos = projectService.querySystemProjectList(projectDTO);
        return success(projectVos);
    }

    @Operation(summary = "需求状态统计分析查询接口")
    @GetMapping("/queryRequirementStats")
    public CommonResult queryRequirementStats() {
        List<RequirementStatsGroupVO> requirementStatsVOs = epicRequirementService.queryRequirementStats();
        return success(requirementStatsVOs);
    }

    /**
     *   需求详情看板查询接口
     * @param detailBoardDTO
     * @return
     */
    @Operation(summary = "需求详情看板查询接口")
    @PostMapping("/queryRequirementDetail")
    @PermitAll
    public CommonResult queryDetailBoard(@RequestBody DetailBoardDTO detailBoardDTO) {
        log.info("需求详情看板查询接口:{}", JSONUtil.toJsonStr(detailBoardDTO));
        List<RequirementProjectDetailVO> resProjectVos= epicRequirementService.queryRequirementDetail(detailBoardDTO);
        return success(resProjectVos);
    }

    /**
     *   需求详情看板查询接口
     * @param detailBoardDTO
     * @return
     */
    @Operation(summary = "需求详情列表查询接口")
    @PostMapping("/queryRequirementDetailList")
    public CommonResult queryDetailBoardList(@RequestParam(defaultValue = "1") Long current,
                                             @RequestParam(defaultValue = "10") Long size,
                                             @RequestBody DetailBoardDTO detailBoardDTO) {
        IPage<EpicRequirementDTO> page = new Page<>(current, size);
        log.info("需求详情列表查询接口:{}，{}", JSONUtil.toJsonStr(page), JSONUtil.toJsonStr(detailBoardDTO));
        IPage<EpicRequirementDTO> resProjectVos= epicRequirementService.queryRequirementDetailList(page, detailBoardDTO);
        return success(resProjectVos);
    }

//    /**
//     *   需求日历看板根据日期导出接口
//     * @return
//     */
//    @Operation(summary = "需求日历看板根据日期导出接口")
//    @PostMapping("/exportRequirementDetail")
//    public void exportCalendarBoardEpicByDate(@RequestBody DetailBoardDTO detailBoardDTO, HttpServletResponse response) throws Exception {
//        log.info("需求详情看板导出接口:{}", JSONUtil.toJsonStr(detailBoardDTO));
//        List<RequirementProjectDetailVO> resProjectVos = epicRequirementService.queryRequirementDetail(detailBoardDTO);
//
//        // 设置响应头
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setCharacterEncoding("utf-8");
//        response.setHeader("Content-Disposition", "attachment; filename=calendar_board_epic.xlsx");
//
//        // 创建工作簿
//        Workbook workbook = new XSSFWorkbook();
//        Sheet sheet = workbook.createSheet("需求日历看板");
//
//        // 创建表头
//        Row headerRow = sheet.createRow(0);
//        headercase 0: cell.setCellValue("需求名称");
//        headercase 1: cell.setCellValue("提出人");
//        headercase 2: cell.setCellValue("提出部门");
//        headercase 3: cell.setCellValue("提出时间");
//        headercase 4: cell.setCellValue("需求状态");
//        headercase 5: cell.setCellValue("需求描述");
//        headercase 6: cell.setCellValue("期望上线日期");
//        headercase 7: cell.setCellValue("计划上线日期");
//        headercase 8: cell.setCellValue("产品经理");
//        headercase 9: cell.setCellValue("项目名称");
//        headercase 10: cell.setCellValue("项目分级");
//
//        // 填充数据
//        int rowCount = 0;
//        for (RequirementProjectDetailVO resProjectVo : resProjectVos) {
//            List<EpicRequirementDTO> dataList = resProjectVo.getDataList();
//            if(CollectionUtils.isEmpty(dataList)){
//                continue;
//            }
//            for (EpicRequirementDTO epicRequirementDTO : dataList) {
//                Row row = sheet.createRow(++rowCount);
//                case 0: cell.setCellValue(epicRequirementDTO.getTitle());
//                case 1: cell.setCellValue(epicRequirementDTO.getProposer());
//                case 2: cell.setCellValue(epicRequirementDTO.getProposerDepartment());
//                case 3: cell.setCellValue(DateUtil.format(epicRequirementDTO.getProposalDate(), "yyyy-MM-dd"));
//                case 4: cell.setCellValue(epicRequirementDTO.getStatus());
//                case 5: cell.setCellValue(epicRequirementDTO.getDescription());
//                case 6: cell.setCellValue(DateUtil.format(epicRequirementDTO.getExpectedLaunchTime(), "yyyy-MM-dd"));
//                case 7: cell.setCellValue(DateUtil.format(epicRequirementDTO.getPlanLaunchTime(), "yyyy-MM-dd"));
//                case 8: cell.setCellValue(epicRequirementDTO.getProductManager());
//                case 9: cell.setCellValue(epicRequirementDTO.getProjectName());
//                case 10: cell.setCellValue(epicRequirementDTO.getProjectLevel());
//            }
//        }
//
//        // 调整列宽
//        for (int i = 0; i < 7; i++) {
//            sheet.autoSizeColumn(i);
//        }
//
//        // 写入响应
//        workbook.write(response.getOutputStream());
//        workbook.close();
//    }

    @Operation(summary = "需求看板导出接口")
    @PostMapping("/exportRequirementDetail")
    @PermitAll
    public void exportRequirementBoard(@RequestBody DetailBoardDTO detailBoardDTO, HttpServletResponse response) throws Exception {
        log.info("需求看板导出接口:{}", JSONUtil.toJsonStr(detailBoardDTO));
        IPage<EpicRequirementDTO> page = new Page<>(0, -1);
        IPage<EpicRequirementDTO> resProjectVoPageList = epicRequirementService.queryRequirementDetailList(page,detailBoardDTO);

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=requirement_board.xlsx");

        // 从模板文件加载工作簿
        String templatePath = "export/需求看板导出模板.xlsx";
        InputStream templateInputStream = getClass().getClassLoader().getResourceAsStream(templatePath);
        if (templateInputStream == null) {
            throw new RuntimeException("找不到模板文件: " + templatePath);
        }
        Workbook workbook = new XSSFWorkbook(templateInputStream);
        Sheet sheet1 = workbook.getSheetAt(0); // 需求清单（列表界面字段）
        Sheet sheet2 = workbook.getSheetAt(1); // 需求阶段时间分布

        // 获取模板第二行的样式作为数据行样式参考
        Row templateStyleRow = sheet1.getRow(1);
        CellStyle[] cellStyles = new CellStyle[23];
        if (templateStyleRow != null) {
            for (int i = 0; i < Math.min(23, templateStyleRow.getLastCellNum()); i++) {
                Cell cell = templateStyleRow.getCell(i);
                if (cell != null) {
                    cellStyles[i] = cell.getCellStyle();
                }
            }
        }

        // 填充需求清单数据 (从第2行开始，因为第1行是表头)
        int rowCount1 = 1;
        List<EpicRequirementDTO> dataList = resProjectVoPageList.getRecords();
        for (EpicRequirementDTO epicRequirementDTO : dataList) {
            Row row = sheet1.getRow(rowCount1) == null ? sheet1.createRow(rowCount1) : sheet1.getRow(rowCount1);
            // 为每一列创建单元格并应用数据样式
            for (int i = 0; i < 23; i++) { // 23列
                Cell cell = row.getCell(i);
                if (cell == null) {
                    cell = row.createCell(i);
                }
                
                // 应用模板样式
                if (cellStyles[i] != null) {
                    cell.setCellStyle(cellStyles[i]);
                }

                // 根据列索引填充数据
                switch (i) {
                    case 0: cell.setCellValue(rowCount1); break;
                    case 1: cell.setCellValue(epicRequirementDTO.getTitle()); break;
                    case 2: cell.setCellValue(epicRequirementDTO.getProposer()); break;
                    case 3: cell.setCellValue(epicRequirementDTO.getProposerDepartment()); break;
                    case 4: cell.setCellValue(epicRequirementDTO.getProposalDate() != null ?
                            DateUtil.format(epicRequirementDTO.getProposalDate(), "yyyy-MM-dd") : ""); break;
                    case 5: cell.setCellValue(epicRequirementDTO.getStatus()); break;
                    // 阶段停留时间（天）- 需要从DTO中获取或计算
                    case 6: cell.setCellValue(epicRequirementDTO.getPhaseStayTime() != null ? String.valueOf(epicRequirementDTO.getPhaseStayTime()) : ""); break;
                    case 7: cell.setCellValue(epicRequirementDTO.getInvolvedSystem()); break;
                    case 8: cell.setCellValue(epicRequirementDTO.getProductManager()); break;
                    // 需求书初版计划日期
                    case 9: cell.setCellValue(epicRequirementDTO.getRequirementDocPlannedDate() != null ?
                            DateUtil.format(epicRequirementDTO.getRequirementDocPlannedDate(), "yyyy-MM-dd") : ""); break;
                    // 需求书初版实际日期
                    case 10: cell.setCellValue(epicRequirementDTO.getRequirementDocActualDate() != null ?
                            DateUtil.format(epicRequirementDTO.getRequirementDocActualDate(), "yyyy-MM-dd") : ""); break;
                    // 计划确认需求日期
                    case 11: cell.setCellValue(epicRequirementDTO.getPlannedRequirementConfirmDate() != null ?
                            DateUtil.format(epicRequirementDTO.getPlannedRequirementConfirmDate(), "yyyy-MM-dd") : ""); break;
                    // 实际确认需求日期
                    case 12: cell.setCellValue(epicRequirementDTO.getActualRequirementConfirmDate() != null ?
                            DateUtil.format(epicRequirementDTO.getActualRequirementConfirmDate(), "yyyy-MM-dd") : ""); break;
                    // 计划UAT日期
                    case 13: cell.setCellValue(epicRequirementDTO.getPlannedUatDate() != null ?
                            DateUtil.format(epicRequirementDTO.getPlannedUatDate(), "yyyy-MM-dd") : ""); break;
                    // 实际UAT日期
                    case 14: cell.setCellValue(epicRequirementDTO.getActualUatDate() != null ?
                            DateUtil.format(epicRequirementDTO.getActualUatDate(), "yyyy-MM-dd") : ""); break;
                    // 期望上线日期
                    case 15: cell.setCellValue(epicRequirementDTO.getExpectedLaunchTime() != null ?
                            DateUtil.format(epicRequirementDTO.getExpectedLaunchTime(), "yyyy-MM-dd") : ""); break;
                    // 计划上线日期
                    case 16: cell.setCellValue(epicRequirementDTO.getPlanLaunchTime() != null ?
                            DateUtil.format(epicRequirementDTO.getPlanLaunchTime(), "yyyy-MM-dd") : ""); break;
                    // 实际上线日期
                    case 17: cell.setCellValue(epicRequirementDTO.getActualLaunchTime() != null ?
                            DateUtil.format(epicRequirementDTO.getActualLaunchTime(), "yyyy-MM-dd") : ""); break;
                    case 18: cell.setCellValue(epicRequirementDTO.getDescription()); break;
                    case 19: cell.setCellValue(epicRequirementDTO.getProjectName()); break;
                    case 20: cell.setCellValue(epicRequirementDTO.getProjectLevel()); break;
                    case 21: cell.setCellValue(epicRequirementDTO.getFunctionalMainDepartment()); break;
                    case 22: cell.setCellValue(epicRequirementDTO.getEstimatedOutput()); break;
                }
            }
            rowCount1++;
        }

        // 获取模板第三行的样式作为第二个sheet数据行样式参考
        Row sheet2TemplateStyleRow = sheet2.getRow(2);
        CellStyle[] sheet2CellStyles = new CellStyle[25];
        if (sheet2TemplateStyleRow != null) {
            for (int i = 0; i < Math.min(25, sheet2TemplateStyleRow.getLastCellNum()); i++) {
                Cell cell = sheet2TemplateStyleRow.getCell(i);
                if (cell != null) {
                    sheet2CellStyles[i] = cell.getCellStyle();
                }
            }
        }

        // 填充需求阶段时间分布数据 (从第3行开始，因为前2行是表头)
        int dataStartRow = 2; // 数据起始行索引
        List<EpicRequirementPointDTO> epicRequirementPointDTOList =  epicRequirementService.queryRequirementPointList(detailBoardDTO);
        
        // 逐行插入数据，从第二条数据开始插入行
        for (int i = 0; i < epicRequirementPointDTOList.size(); i++) {
            // 从第二条数据开始才需要插入行（第一条数据直接写入第三行）
            if (i > 0) {
                // 在当前位置插入新行，现有行会自动下移
                sheet2.shiftRows(dataStartRow + i, sheet2.getLastRowNum(), 1);
            }
            
            // 创建或获取当前行
            Row row = sheet2.createRow(dataStartRow + i);
            
            // 确保所有需要的单元格都存在并应用模板样式
            for (int j = 0; j <= 24; j++) {
                Cell cell = row.createCell(j);
                // 应用模板样式
                if (sheet2CellStyles[j] != null) {
                    cell.setCellStyle(sheet2CellStyles[j]);
                }
            }
            
            EpicRequirementPointDTO epicRequirementPointDTO = epicRequirementPointDTOList.get(i);
            row.getCell(0).setCellValue(i + 1); // 序号
            row.getCell(1).setCellValue(epicRequirementPointDTO.getTitle());
            row.getCell(2).setCellValue(epicRequirementPointDTO.getStatus());

            // 填充各阶段的开始和结束日期
            // 待评估阶段
            row.getCell(3).setCellValue(epicRequirementPointDTO.getPendingEvaluationStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingEvaluationStart(), "yyyy-MM-dd") : "");
            row.getCell(4).setCellValue(epicRequirementPointDTO.getPendingEvaluationEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingEvaluationEnd(), "yyyy-MM-dd") : "");

            // 需求入池阶段
            row.getCell(5).setCellValue(epicRequirementPointDTO.getRequirementPoolStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementPoolStart(), "yyyy-MM-dd") : "");
            row.getCell(6).setCellValue(epicRequirementPointDTO.getRequirementPoolEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementPoolEnd(), "yyyy-MM-dd") : "");

            // 需求分析阶段
            row.getCell(7).setCellValue(epicRequirementPointDTO.getRequirementAnalysisStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementAnalysisStart(), "yyyy-MM-dd") : "");
            row.getCell(8).setCellValue(epicRequirementPointDTO.getRequirementAnalysisEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementAnalysisEnd(), "yyyy-MM-dd") : "");

            // 需求待确认阶段
            row.getCell(9).setCellValue(epicRequirementPointDTO.getRequirementPendingConfirmStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementPendingConfirmStart(), "yyyy-MM-dd") : "");
            row.getCell(10).setCellValue(epicRequirementPointDTO.getRequirementPendingConfirmEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementPendingConfirmEnd(), "yyyy-MM-dd") : "");

            // 需求已确认阶段
            row.getCell(11).setCellValue(epicRequirementPointDTO.getRequirementConfirmedStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementConfirmedStart(), "yyyy-MM-dd") : "");
            row.getCell(12).setCellValue(epicRequirementPointDTO.getRequirementConfirmedEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementConfirmedEnd(), "yyyy-MM-dd") : "");

            // 需求研发阶段
            row.getCell(13).setCellValue(epicRequirementPointDTO.getRequirementDevStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementDevStart(), "yyyy-MM-dd") : "");
            row.getCell(14).setCellValue(epicRequirementPointDTO.getRequirementDevEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementDevEnd(), "yyyy-MM-dd") : "");

            // 待产品验收阶段
            row.getCell(15).setCellValue(epicRequirementPointDTO.getPendingProductAcceptanceStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingProductAcceptanceStart(), "yyyy-MM-dd") : "");
            row.getCell(16).setCellValue(epicRequirementPointDTO.getPendingProductAcceptanceEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingProductAcceptanceEnd(), "yyyy-MM-dd") : "");

            // 待用户验收阶段
            row.getCell(17).setCellValue(epicRequirementPointDTO.getPendingUserAcceptanceStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingUserAcceptanceStart(), "yyyy-MM-dd") : "");
            row.getCell(18).setCellValue(epicRequirementPointDTO.getPendingUserAcceptanceEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getPendingUserAcceptanceEnd(), "yyyy-MM-dd") : "");

            // 用户已验收阶段
            row.getCell(19).setCellValue(epicRequirementPointDTO.getUserAcceptedStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getUserAcceptedStart(), "yyyy-MM-dd") : "");
            row.getCell(20).setCellValue(epicRequirementPointDTO.getUserAcceptedEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getUserAcceptedEnd(), "yyyy-MM-dd") : "");

            // 需求投产阶段
            row.getCell(21).setCellValue(epicRequirementPointDTO.getRequirementDeployStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementDeployStart(), "yyyy-MM-dd") : "");
            row.getCell(22).setCellValue(epicRequirementPointDTO.getRequirementDeployEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getRequirementDeployEnd(), "yyyy-MM-dd") : "");

            // 已上线阶段
            row.getCell(23).setCellValue(epicRequirementPointDTO.getOnlineStart() != null ?
                    DateUtil.format(epicRequirementPointDTO.getOnlineStart(), "yyyy-MM-dd") : "");
            row.getCell(24).setCellValue(epicRequirementPointDTO.getOnlineEnd() != null ?
                    DateUtil.format(epicRequirementPointDTO.getOnlineEnd(), "yyyy-MM-dd") : "");
        }

        // 写入响应
        workbook.write(response.getOutputStream());
        workbook.close();
        templateInputStream.close();
    }

    /**
     *   需求日历看板查询接口
     * @return
     */
    @Operation(summary = "需求日历看板查询接口")
    @GetMapping("/queryCalendarBoardEpic")
    public CommonResult queryCalendarBoardEpic() {
        List<CalendarBoardVO> calendarBoardVOS = epicRequirementService.queryCalendarBoardEpic();
        return success(calendarBoardVOS);
    }

    /**
     *   需求日历看板根据日期查询接口
     * @return
     */
    @Operation(summary = "需求日历看板根据日期查询接口")
    @PostMapping("/queryCalendarBoardEpicByDate")
    public CommonResult queryCalendarBoardEpicByDate(@RequestBody @Valid CalendarBoardDTO calendarBoardDTO) {
        log.info("需求日历看板根据日期查询接口:{}", JSONUtil.toJsonStr(calendarBoardDTO));
        List<CalendarBoardEpicVO>  calendarBoardEpicVOS = epicRequirementService.queryCalendarBoardEpicByDate(calendarBoardDTO);
        return success(calendarBoardEpicVOS);
    }

    /**
     *   项目复选框接口
     * @return
     */
    @Operation(summary = "项目复选框接口")
    @GetMapping("/configProjectList")
    public CommonResult configProjectList() {
        List<ProjectVO> projectVos= projectService.configProjectList();
        return success(projectVos);
    }

    /**
     *   涉及系统复选框接口
     * @return
     */
    @Operation(summary = "涉及系统复选框接口")
    @GetMapping("/configInvolvedSystemList")
    public CommonResult configInvolvedSystemList() {
        List<String> involvedSystemList = epicRequirementService.configInvolvedSystemList();
        return success(involvedSystemList);
    }
}
