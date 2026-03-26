package com.rosino.cm.effi.layer.controller.app.wecom;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardPendingVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardStatisticVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageReqVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageRespVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicProgressDetailVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.OverViewMonthVO;
import com.rosino.cm.effi.layer.service.dashboard.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-07 10:07
 * @Description：
 */
@Tag(name = "移动端-需求看板")
@Slf4j
@RestController
@RequestMapping("/layer/dashboard")
@PermitAll
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Operation(summary = "首页看板接口（待办）")
    @GetMapping("/pending")
    @PermitAll
    public CommonResult<DashboardPendingVO> queryDashboardPending() {
        DashboardPendingVO result = dashboardService.queryDashboardPending();
        return success(result);
    }


    @Operation(summary = "全部需求看板接口")
    @GetMapping("/all")
    @PermitAll
    public CommonResult<DashboardVO> queryDashboardAll(@RequestParam(required = false, defaultValue = "") String startDate, @RequestParam(required = false, defaultValue = "") String endDate) {
        DashboardVO result = dashboardService.queryDashboardAll(startDate, endDate);
        return success(result);
    }

    @Operation(summary = "需求统计详情")
    @GetMapping("/statistic-depart")
    @PermitAll
    public CommonResult<DashboardStatisticVO> statisticByDepart(@RequestParam(required = true, defaultValue = "") String boardId,
                                                                @RequestParam(required = true, defaultValue = "") String departmentId,
                                                                @RequestParam(required = false, defaultValue = "") String startDate,
                                                                @RequestParam(required = false, defaultValue = "") String endDate) {
        DashboardStatisticVO result = dashboardService.statisticByDepart(boardId, departmentId, startDate, endDate);
        return success(result);
    }

    @Operation(summary = "需求月度上线统计")
    @GetMapping("/overview-month")
    @PermitAll
    public CommonResult<OverViewMonthVO> overviewMonth(@RequestParam(required = true, defaultValue = "") String start,
                                                       @RequestParam(required = true, defaultValue = "") String end) {
        OverViewMonthVO result = dashboardService.overviewMonth(start,end);
        return success(result);
    }

    @Operation(summary = "需求列表")
    @GetMapping("/getRequireList")
    @PermitAll
    public CommonResult<PageResult<EpicPageRespVO>> getRequireList(@Valid EpicPageReqVO epicPageReqVO) {
        PageResult<EpicPageRespVO> result = dashboardService.getRequireList(epicPageReqVO);
        return success(result);
    }

    @Operation(summary = "需求详情")
    @GetMapping("/epic-detail")
    @PermitAll
    public CommonResult<EpicProgressDetailVO> getEpicProgressById(@RequestParam(required = true, defaultValue = "") String id) {
        EpicProgressDetailVO result = dashboardService.getEpicProgressById(id);
        return success(result);
    }

}
