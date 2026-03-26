package com.rosino.cm.effi.layer.service.dashboard;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardPendingVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardStatisticVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageReqVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageRespVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicProgressDetailVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.OverViewMonthVO;
import jakarta.validation.Valid;

public interface DashboardService {
    DashboardPendingVO queryDashboardPending();

    DashboardVO queryDashboardAll(String startDate, String endDate);

    DashboardStatisticVO statisticByDepart(String boardId, String departmentId, String startDate, String endDate);

    OverViewMonthVO overviewMonth(String startDate, String endDate);

    PageResult<EpicPageRespVO> getRequireList(@Valid EpicPageReqVO epicPageReqVO);

    EpicProgressDetailVO getEpicProgressById(String id);
}
