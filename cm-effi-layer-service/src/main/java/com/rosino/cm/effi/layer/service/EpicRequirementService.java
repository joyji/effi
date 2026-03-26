package com.rosino.cm.effi.layer.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rosino.cm.effi.layer.common.dto.CalendarBoardDTO;
import com.rosino.cm.effi.layer.common.dto.DetailBoardDTO;
import com.rosino.cm.effi.layer.common.dto.EpicRequirementDTO;
import com.rosino.cm.effi.layer.common.dto.EpicRequirementPointDTO;
import com.rosino.cm.effi.layer.common.vo.CalendarBoardEpicVO;
import com.rosino.cm.effi.layer.common.vo.CalendarBoardVO;
import com.rosino.cm.effi.layer.common.vo.RequirementProjectDetailVO;
import com.rosino.cm.effi.layer.common.vo.RequirementStatsGroupVO;

import java.util.List;


/**
 * <p>
 * 史诗需求表 服务类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
public interface EpicRequirementService{

    /**
     * 需求状态统计分析查询接口
     * @return
     */
    List<RequirementStatsGroupVO> queryRequirementStats();

    /**
     * 需求详情看板查询接口
     * @param detailBoardDTO
     * @return
     */
    List<RequirementProjectDetailVO> queryRequirementDetail(DetailBoardDTO detailBoardDTO);

    /**
     * 需求详情列表查询接口
     * @param page
     * @return
     */
    IPage<EpicRequirementDTO> queryRequirementDetailList(IPage<EpicRequirementDTO> page, DetailBoardDTO detailBoardDTO);

    /**
     * 需求日历看板查询接口
     * @return
     */
    List<CalendarBoardVO> queryCalendarBoardEpic();

    /**
     *   需求日历看板根据日期查询接口
     * @return
     */
    List<CalendarBoardEpicVO> queryCalendarBoardEpicByDate(CalendarBoardDTO calendarBoardDTO);

    List<String> configInvolvedSystemList();

    /**
     * 需求时点列表查询接口
     * @param detailBoardDTO
     * @return
     */
    List<EpicRequirementPointDTO> queryRequirementPointList(DetailBoardDTO detailBoardDTO);
}
