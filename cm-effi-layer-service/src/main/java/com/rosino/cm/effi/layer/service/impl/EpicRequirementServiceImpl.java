package com.rosino.cm.effi.layer.service.impl;


import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.dto.*;
import com.rosino.cm.effi.layer.common.enums.RequirementStatusEnum;
import com.rosino.cm.effi.layer.common.enums.RequirementStatusGroupEnum;
import com.rosino.cm.effi.layer.common.utils.DateUtil;
import com.rosino.cm.effi.layer.common.vo.*;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.EpicRequirementDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ParamConfigDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.EpicRequirementMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.ParamConfigMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.EpicRequirementService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 史诗需求表 服务实现类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Slf4j
@Service
public class EpicRequirementServiceImpl extends BaseServiceImpl<EpicRequirementMapper, EpicRequirementDO> implements EpicRequirementService {

    @Autowired
    private EpicRequirementMapper epicRequirementMapper;
    @Autowired
    private ParamConfigMapper paramConfigMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 需求状态统计分析查询接口
     *
     * @return
     */
    @Override
    public List<RequirementStatsGroupVO> queryRequirementStats() {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }

        // 查询需求各状态数量
        RequirementStatsCountDataVO requirementStatsCountDataVO = epicRequirementMapper.queryRequirementStatsCount(departmentName);

        // 查询需求各状态变化
        RequirementStatsCountDataVO requirementStatsChangeDataVO = epicRequirementMapper.queryRequirementStatsChange(departmentName);

        List<RequirementStatsGroupVO> requirementStatsVOs = new ArrayList<>();

        // 获取参数配置数据
        List<String> paramNames = List.of("TO_BE_EVALUATED_TIP", "IN_POOL_TIP" ,"ANALYZING_TIP","TO_BE_SCHEDULED_TIP","DEVELOPMENT_TIP","TO_BE_ACCEPTED_TIP","IN_PRODUCTION_TIP");
        List<ParamConfigDO> paramConfigDOs = paramConfigMapper.selectList(new LambdaQueryWrapper<ParamConfigDO>().
                in(ParamConfigDO::getParamName, paramNames));
        
        // 将paramConfigDOs中的name和value拆分成map
        Map<String, String> paramMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(paramConfigDOs)) {
            paramMap = paramConfigDOs.stream()
                    .collect(Collectors.toMap(ParamConfigDO::getParamName, ParamConfigDO::getParamValue, (k1, k2) -> k1));
        }

        // 待评估
        RequirementStatsGroupVO toBeEvaluated = new RequirementStatsGroupVO();
        toBeEvaluated.setRequirementStatsGroup(RequirementStatusGroupEnum.TO_BE_EVALUATED.getValue());
        toBeEvaluated.setRequirementStatsGroupTip(paramMap.get("TO_BE_EVALUATED_TIP"));
        toBeEvaluated.setRequirementStatsGroupCount(requirementStatsCountDataVO.getPendingEvaluationCount());
        toBeEvaluated.setRequirementStatsGroupMomChange(requirementStatsCountDataVO.getPendingEvaluationCount() - requirementStatsChangeDataVO.getPendingEvaluationCount());
        requirementStatsVOs.add(toBeEvaluated);
        // 需求池
        RequirementStatsGroupVO inPool = new RequirementStatsGroupVO();
        inPool.setRequirementStatsGroup(RequirementStatusGroupEnum.IN_POOL.getValue());
        inPool.setRequirementStatsGroupTip(paramMap.get("IN_POOL_TIP"));
        inPool.setRequirementStatsGroupCount(requirementStatsCountDataVO.getRequirementPoolCount());
        inPool.setRequirementStatsGroupMomChange(requirementStatsCountDataVO.getRequirementPoolCount() - requirementStatsChangeDataVO.getRequirementPoolCount());
        requirementStatsVOs.add(inPool);
        // 分析中
        RequirementStatsGroupVO analyzing = new RequirementStatsGroupVO();
        analyzing.setRequirementStatsGroup(RequirementStatusGroupEnum.ANALYZING.getValue());
        analyzing.setRequirementStatsGroupTip(paramMap.get("ANALYZING_TIP"));
        analyzing.setRequirementStatsGroupCount(requirementStatsCountDataVO.getAnalyzingCount());
        requirementStatsVOs.add(analyzing);
        // 待排期
        RequirementStatsGroupVO toBeScheduled = new RequirementStatsGroupVO();
        toBeScheduled.setRequirementStatsGroup(RequirementStatusGroupEnum.TO_BE_SCHEDULED.getValue());
        toBeScheduled.setRequirementStatsGroupTip(paramMap.get("TO_BE_SCHEDULED_TIP"));
        toBeScheduled.setRequirementStatsGroupCount(requirementStatsCountDataVO.getToBeScheduledCount());
        requirementStatsVOs.add(toBeScheduled);
        // 研发中
        RequirementStatsGroupVO development = new RequirementStatsGroupVO();
        development.setRequirementStatsGroup(RequirementStatusGroupEnum.DEVELOPMENT.getValue());
        development.setRequirementStatsGroupTip(paramMap.get("DEVELOPMENT_TIP"));
        development.setRequirementStatsGroupCount(requirementStatsCountDataVO.getDevelopingCount());
        requirementStatsVOs.add(development);
        // 待验收
        RequirementStatsGroupVO toBeAccepted = new RequirementStatsGroupVO();
        toBeAccepted.setRequirementStatsGroup(RequirementStatusGroupEnum.TO_BE_ACCEPTED.getValue());
        toBeAccepted.setRequirementStatsGroupTip(paramMap.get("TO_BE_ACCEPTED_TIP"));
        toBeAccepted.setRequirementStatsGroupCount(requirementStatsCountDataVO.getToBeAcceptedCount());
        requirementStatsVOs.add(toBeAccepted);
        // 已投产
        RequirementStatsGroupVO inProduction = new RequirementStatsGroupVO();
        inProduction.setRequirementStatsGroup(RequirementStatusGroupEnum.IN_PRODUCTION.getValue());
        inProduction.setRequirementStatsGroupTip(paramMap.get("IN_PRODUCTION_TIP"));
        inProduction.setRequirementStatsGroupCount(requirementStatsCountDataVO.getReleasedCount());
        inProduction.setRequirementStatsGroupMomChange(requirementStatsCountDataVO.getReleasedCount() - requirementStatsChangeDataVO.getReleasedCount());
        requirementStatsVOs.add(inProduction);

        return requirementStatsVOs;
    }

    /**
     * 需求详情看板查询接口
     *
     * @param detailBoardDTO
     * @return
     */
    @Override
    public List<RequirementProjectDetailVO> queryRequirementDetail(DetailBoardDTO detailBoardDTO) {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        log.info("需求详情看板查询接口,oneID:{}", oneID);
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        log.info("需求详情看板查询接口,userDO:{}",userDO);
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }
        detailBoardDTO.setDeptName(departmentName);

        // 将需求状态进行转换
        List<String> statusList = RequirementStatusEnum.getAllStatus();
        if(StringUtils.isNotBlank(detailBoardDTO.getRequirementStatsGroup())){
            statusList = RequirementStatusEnum.requirementStatusConvert(detailBoardDTO.getRequirementStatsGroup());
        }
        detailBoardDTO.setStatusList(statusList);

        //查询符合条件的数据
        List<EpicRequirementDTO> epicRequirementDOS = epicRequirementMapper.queryRequirementDetail(detailBoardDTO);
        Map<String, List<EpicRequirementDTO>> resultMap = new HashMap<>();
        CollectionUtils.emptyIfNull(epicRequirementDOS).forEach(epicRequirement -> {
            String status = epicRequirement.getStatus();
            resultMap.computeIfAbsent(status, k -> new ArrayList<>()).add(epicRequirement);
        });

        //封装返回参数
        List<RequirementProjectDetailVO> result = new ArrayList<>();
        statusList.forEach(status -> {
            RequirementProjectDetailVO requirementProjectDetailVO = new RequirementProjectDetailVO();
            requirementProjectDetailVO.setStatus(status);
            // 已投产只查询当年数据
            if(!Objects.equals(status, RequirementStatusEnum.IN_PRODUCTION.getName()) && !Objects.equals(status, RequirementStatusEnum.ONLINE.getName())){
                requirementProjectDetailVO.setNum(resultMap.get(status) != null?resultMap.get(status).size():0);
                requirementProjectDetailVO.setDataList(resultMap.get(status));
            } else {
                List<EpicRequirementDTO> epicRequirementDTOList = resultMap.get(status);
                if (epicRequirementDTOList != null) {
                    // 过滤实际投产时间是今年的数据
                    List<EpicRequirementDTO> currentYearList = epicRequirementDTOList.stream()
                            .filter(req -> req.getActualLaunchTime() != null && DateUtil.isCurrentYear(req.getActualLaunchTime()))
                            .collect(Collectors.toList());
                    requirementProjectDetailVO.setNum(currentYearList.size());
                    requirementProjectDetailVO.setDataList(currentYearList);
                } else {
                    requirementProjectDetailVO.setNum(0);
                }
            }
            result.add(requirementProjectDetailVO);
        });

        return result;
    }


    /**
     * 需求详情列表查询接口
     *
     * @param page
     * @return
     */
    @Override
    public IPage<EpicRequirementDTO> queryRequirementDetailList(IPage<EpicRequirementDTO> page, DetailBoardDTO detailBoardDTO) {
        IPage<EpicRequirementDTO> epicRequirementDOS = epicRequirementMapper.queryRequirementDetailList(page, detailBoardDTO);
        return epicRequirementDOS;
    }

    /**
     * 需求详情看板查询接口
     *
     * @return
     */
    @Override
    public List<CalendarBoardVO> queryCalendarBoardEpic() {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }

        // 查询日志看板
        List<CalendarBoardIterationDTO> calendarBoardIterationDTOS = epicRequirementMapper.queryCalendarBoardEpic(departmentName);

        Map<String, List<CalendarBoardIterationDTO>> groupedByBoardId = calendarBoardIterationDTOS.stream()
                .collect(Collectors.groupingBy(CalendarBoardIterationDTO::getBoardId, LinkedHashMap::new, Collectors.toList()));

        List<CalendarBoardVO> calendarBoardVOS = new ArrayList<>();
        for(Map.Entry<String, List<CalendarBoardIterationDTO>> entry : groupedByBoardId.entrySet()){
            String boardId = entry.getKey();
            List<CalendarBoardIterationDTO> list= entry.getValue();

            CalendarBoardVO calendarBoardVO = new CalendarBoardVO();
            calendarBoardVO.setBoardId(boardId);
            calendarBoardVO.setBoardName(list.get(0).getBoardName());
            
            List<Date> endDateList = list.stream()
                    .map(CalendarBoardIterationDTO::getEndDate)
                    .filter(Objects::nonNull)
                    .sorted()
                    .collect(Collectors.toList());
            calendarBoardVO.setEndDateList(endDateList);

            Date nearestFutureDate = endDateList.stream()
                    .filter(date -> date.after(new Date()))
                    .findFirst()
                    .orElse(null);
            calendarBoardVO.setEndDate(nearestFutureDate);

            if(Objects.nonNull(nearestFutureDate)){
                CalendarBoardDTO calendarBoardDTO = new CalendarBoardDTO();
                calendarBoardDTO.setBoardId(boardId);
                calendarBoardDTO.setDayParam(DateUtil.formatToStr(nearestFutureDate, DateUtil.FORMAT_YMD));
                calendarBoardDTO.setDeptName(departmentName);
                List<CalendarBoardEpicVO> calendarBoardEpicVOS = epicRequirementMapper.queryCalendarBoardEpicByDate(calendarBoardDTO);
                calendarBoardVO.setCalendarBoardEpicVOList(calendarBoardEpicVOS);
            }

            calendarBoardVOS.add(calendarBoardVO);
        };
        return calendarBoardVOS;
    }

    /**
     * 需求日历看板根据日期查询接口
     *
     * @return
     */
    @Override
    public List<CalendarBoardEpicVO> queryCalendarBoardEpicByDate(CalendarBoardDTO calendarBoardDTO) {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }
        calendarBoardDTO.setDeptName(departmentName);

        List<CalendarBoardEpicVO> calendarBoardEpicVOS = epicRequirementMapper.queryCalendarBoardEpicByDate(calendarBoardDTO);
        return calendarBoardEpicVOS;
    }

    @Override
    public List<String> configInvolvedSystemList() {
        List<String> involvedSystemList = epicRequirementMapper.queryInvolvedSystemList();
        return involvedSystemList;
    }

    @Override
    public List<EpicRequirementPointDTO> queryRequirementPointList(DetailBoardDTO detailBoardDTO) {
        return epicRequirementMapper.queryRequirementPointList(detailBoardDTO);
    }
}
