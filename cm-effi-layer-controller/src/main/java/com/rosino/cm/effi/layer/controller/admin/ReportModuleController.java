package com.rosino.cm.effi.layer.controller.admin;

import com.rosino.cm.effi.layer.common.vo.ApiResult;
import com.rosino.cm.effi.layer.common.vo.report.ReportModuleRespVO;
import com.rosino.cm.effi.layer.common.vo.report.ReportModuleSaveReqVO;
import com.rosino.cm.effi.layer.service.report.ReportModuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报表模块配置 Controller
 *
 * @author qoder
 * @since 2026-03-26
 */
@Tag(name = "管理后台 - 报表模块配置")
@RestController
@RequestMapping("/layer/report-module")
@Validated
@RequiredArgsConstructor
public class ReportModuleController {

    private final ReportModuleService reportModuleService;

    @Operation(summary = "创建报表模块")
    @PostMapping("/create")
    @PermitAll
    public ApiResult<Long> createReportModule(@Validated @RequestBody ReportModuleSaveReqVO reqVO) {
        Long id = reportModuleService.createReportModule(reqVO);
        return ApiResult.success(id);
    }

    @Operation(summary = "更新报表模块")
    @PutMapping("/update")
    @PermitAll
    public ApiResult<Boolean> updateReportModule(@Validated @RequestBody ReportModuleSaveReqVO reqVO) {
        reportModuleService.updateReportModule(reqVO);
        return ApiResult.success(true);
    }

    @Operation(summary = "删除报表模块")
    @DeleteMapping("/delete")
    @PermitAll
    public ApiResult<Boolean> deleteReportModule(@RequestParam("id") @Parameter(description = "模块ID") Long id) {
        reportModuleService.deleteReportModule(id);
        return ApiResult.success(true);
    }

    @Operation(summary = "获取所有报表模块列表")
    @GetMapping("/list")
    @PermitAll
    public ApiResult<List<ReportModuleRespVO>> getReportModuleList() {
        List<ReportModuleRespVO> list = reportModuleService.getReportModuleList();
        return ApiResult.success(list);
    }

    @Operation(summary = "获取当前用户可见的报表模块列表")
    @GetMapping("/visible-list")
    @PermitAll
    public ApiResult<List<ReportModuleRespVO>> getVisibleReportModuleList() {
        List<ReportModuleRespVO> list = reportModuleService.getVisibleReportModuleList();
        return ApiResult.success(list);
    }

}
