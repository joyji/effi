package com.rosino.cm.effi.layer.service.report;

import com.rosino.cm.effi.layer.common.vo.report.ReportModuleRespVO;
import com.rosino.cm.effi.layer.common.vo.report.ReportModuleSaveReqVO;

import java.util.List;

/**
 * 报表模块配置 Service 接口
 *
 * @author qoder
 * @since 2026-03-26
 */
public interface ReportModuleService {

    /**
     * 创建报表模块
     *
     * @param reqVO 创建参数
     * @return 模块ID
     */
    Long createReportModule(ReportModuleSaveReqVO reqVO);

    /**
     * 更新报表模块
     *
     * @param reqVO 更新参数
     */
    void updateReportModule(ReportModuleSaveReqVO reqVO);

    /**
     * 删除报表模块
     *
     * @param id 模块ID
     */
    void deleteReportModule(Long id);

    /**
     * 获取所有报表模块列表（管理用）
     *
     * @return 模块列表
     */
    List<ReportModuleRespVO> getReportModuleList();

    /**
     * 获取当前用户可见的报表模块列表
     *
     * @return 可见模块列表
     */
    List<ReportModuleRespVO> getVisibleReportModuleList();

}
