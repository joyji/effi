package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;


import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.*;
import com.rosino.cm.effi.layer.common.vo.CalendarBoardEpicVO;
import com.rosino.cm.effi.layer.common.vo.ProjectLevelCountVO;
import com.rosino.cm.effi.layer.common.vo.RequirementStatsCountDataVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageReqVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.EpicRequirementDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * <p>
 * 史诗需求表 Mapper 接口
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Mapper
public interface EpicRequirementMapper extends BaseMapper<EpicRequirementDO> {

    List<ProjectLevelCountVO> queryProjectLevelCount(String deptName);

    RequirementStatsCountDataVO queryRequirementStatsCount(String deptName);

    RequirementStatsCountDataVO queryRequirementStatsChange(String deptName);

    List<EpicRequirementDTO> queryRequirementDetail(@Param("detailBoardDTO") DetailBoardDTO detailBoardDTO);

    IPage<EpicRequirementDTO> queryRequirementDetailList(IPage<EpicRequirementDTO> page, @Param("detailBoardDTO") DetailBoardDTO detailBoardDTO);

    List<EpicRequirementPointDTO> queryRequirementPointList(@Param("detailBoardDTO") DetailBoardDTO detailBoardDTO);

    List<CalendarBoardIterationDTO> queryCalendarBoardEpic(String deptName);

    List<CalendarBoardEpicVO> queryCalendarBoardEpicByDate(@Param("calendarBoardDTO") CalendarBoardDTO calendarBoardDTO);

    List<String> queryInvolvedSystemList();

    default List<EpicRequirementDO> selectPendingCountByProjectIdList(List<Long> projectIdList) {
        String statusList = "需求入池,需求分析,需求待确认,需求已确认,需求研发,待产品验收,待用户验收,用户已验收";
        return selectList(new LambdaQueryWrapper<EpicRequirementDO>()
                .in(EpicRequirementDO::getProjectId, projectIdList)
                .in(EpicRequirementDO::getStatus, statusList.split(",")));
    }

    default List<EpicRequirementDO> selectPendingCountList() {
        String statusList = "需求入池,需求分析,需求待确认,需求已确认,需求研发,待产品验收,待用户验收,用户已验收";
        return selectList(new LambdaQueryWrapper<EpicRequirementDO>()
                .in(EpicRequirementDO::getStatus, statusList.split(",")));
    }

    default List<EpicRequirementDO> selectByDateAndStatus(String startDate, String endDate, String status) {
        LambdaQueryWrapper<EpicRequirementDO> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(startDate)) {
            String startDateTime = startDate + " 00:00:00";
            queryWrapper.ge(EpicRequirementDO::getCreateTime,
                    LocalDateTime.parse(startDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (StringUtils.isNotBlank(endDate)) {
            String endDateTime = endDate + " 23:59:59";
            queryWrapper.le(EpicRequirementDO::getCreateTime,
                    LocalDateTime.parse(endDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.in(EpicRequirementDO::getStatus, status.split(","));
        }
        return selectList(queryWrapper);
    }



    default List<EpicRequirementDO> selectPendingCountByProjectIdListAndStatus(List<Long> projectIdList, String status ,String startDate, String endDate,String deptName) {
        LambdaQueryWrapper<EpicRequirementDO> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.in(EpicRequirementDO::getStatus, status.split(","));
        }
        if (CollectionUtil.isNotEmpty(projectIdList)) {
            queryWrapper.in(EpicRequirementDO::getProjectId, projectIdList);
        }
        if (StringUtils.isNotBlank(startDate)) {
            String startDateTime = startDate + " 00:00:00";
            queryWrapper.ge(EpicRequirementDO::getActualLaunchTime,
                    LocalDateTime.parse(startDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (StringUtils.isNotBlank(endDate)) {
            String endDateTime = endDate + " 23:59:59";
            queryWrapper.le(EpicRequirementDO::getActualLaunchTime,
                    LocalDateTime.parse(endDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (StringUtils.isNotBlank(deptName)){
            queryWrapper.eq(EpicRequirementDO::getProposerDepartment,deptName);
        }
        return selectList(queryWrapper);
    }

    IPage<EpicPageRespVO> getRequireListByCustomSql(IPage<EpicPageRespVO> page, @Param("reqVO") EpicPageReqVO reqVO);
}
