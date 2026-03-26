package com.rosino.cm.effi.layer.service.pmo;

import com.rosino.cm.effi.layer.common.vo.pmo.MonthExcelRespVO;

import java.util.List;

public interface PMOStatisticsService {
    List<MonthExcelRespVO> exportMonthExcel(String startDate, String endDate);
}
