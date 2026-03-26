package com.rosino.cm.effi.layer.controller.app.statistics;

import com.alibaba.excel.EasyExcel;
import com.rosino.cm.effi.layer.common.vo.pmo.MonthExcelRespVO;
import com.rosino.cm.effi.layer.service.pmo.PMOStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-17 14:01
 * @Description：
 */

@Tag(name = "移动端-PMO统计")
@Slf4j
@RestController
@RequestMapping("/layer/pmo")
@PermitAll
public class MonthController {

    @Autowired
    private PMOStatisticsService pmoStatisticsService;

    @GetMapping("/export")
    @Operation(summary = "导出月度统计 Excel")
    @PermitAll
 /*   @PreAuthorize("@ss.hasPermission('system:login-log:export')")
    @ApiAccessLog(operateType = EXPORT)*/
    public void exportMonthExcel(HttpServletResponse response, @RequestParam String startDate, @RequestParam String endDate) throws IOException {
        List<MonthExcelRespVO> list = pmoStatisticsService.exportMonthExcel(startDate, endDate);
        // 输出
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename=1.xls");

        EasyExcel.write(response.getOutputStream(), MonthExcelRespVO.class)
                .sheet("数据列表")
                .doWrite(list);
    }
}
