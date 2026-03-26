package com.rosino.cm.effi.layer.service.dashboard.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.DashboardCountDTO;
import com.rosino.cm.effi.layer.common.dto.IssuePointTimeDTO;
import com.rosino.cm.effi.layer.common.enums.DepartmentEnum;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardPendingVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardStatisticVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageReqVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicPageRespVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.EpicProgressDetailVO;
import com.rosino.cm.effi.layer.common.vo.dashboard.OverViewMonthVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ProjectDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.EpicRequirementDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.FeatureRequirementDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.UserStoryDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.CalendarBoardMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.ProjectMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.EpicRequirementMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.FeatureRequirementMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.IssueMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.UserStoryMapper;
import com.rosino.cm.effi.layer.service.dashboard.DashboardService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-07 10:31
 * @Description：
 */
@Service
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private CalendarBoardMapper calendarBoardMapper;

    @Autowired
    private EpicRequirementMapper epicRequirementMapper;

    @Autowired
    private FeatureRequirementMapper featureRequirementMapper;

    @Autowired
    private UserStoryMapper userStoryMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Resource
    private IssueMapper issueMapper;

    @Override
    public DashboardPendingVO queryDashboardPending() {
        List<DashboardCountDTO> dashboardCountDTOS = calendarBoardMapper.selectDashBoardCountList();
        DashboardPendingVO result = new DashboardPendingVO();
        ArrayList<DashboardPendingVO.Board> boards = new ArrayList<>();

        for (DashboardCountDTO dashboardCountDTO : dashboardCountDTOS) {
            //获取所有分组
            DashboardPendingVO.Board board = new DashboardPendingVO.Board();
            board.setBoardId(String.valueOf(dashboardCountDTO.getBoardId()));
            board.setBoardName(dashboardCountDTO.getBoardName());
            List<Long> projectIdList = Arrays.stream(dashboardCountDTO.getProjectIds().split(";"))
                    .map(Long::parseLong)
                    .toList();
            List<EpicRequirementDO> epicRequirementDOS = epicRequirementMapper.selectPendingCountByProjectIdList(projectIdList);
            board.setPendingCount(epicRequirementDOS.size());

            Map<String, List<EpicRequirementDO>> collect = epicRequirementDOS.stream()
                    .filter(epic -> epic.getProposerDepartment() != null
                            && !epic.getProposerDepartment().isEmpty())
                    .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));


            //获取每个分组按业务部门需求统计情况
            ArrayList<DashboardPendingVO.Department> boardDepartments = getDepartments(dashboardCountDTO, collect);
            board.setBoardDepartments(boardDepartments);
            boards.add(board);
        }
        result.setBoards(boards);

        List<EpicRequirementDO> epicList = epicRequirementMapper.selectPendingCountList();
        Map<String, List<EpicRequirementDO>> collect = epicList.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("前台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<DashboardPendingVO.Department> frontDepartments = getDepartments(null, collect);
        result.setFrontDepartments(frontDepartments);

        Map<String, List<EpicRequirementDO>> childCollect = epicList.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("子公司"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<DashboardPendingVO.Department> childrenDepartments = getDepartments(null, childCollect);
        result.setChildrenDepartments(childrenDepartments);


        Map<String, List<EpicRequirementDO>> midCollect = epicList.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("中台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<DashboardPendingVO.Department> midDepartments = getDepartments(null, midCollect);
        result.setMidDepartments(midDepartments);

        Map<String, List<EpicRequirementDO>> backCollect = epicList.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("后台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<DashboardPendingVO.Department> backDepartments = getDepartments(null, backCollect);
        result.setBackDepartments(backDepartments);

        return result;
    }

    @Override
    public DashboardVO queryDashboardAll(String startDate, String endDate) {
        DashboardVO result = new DashboardVO();
        List<EpicRequirementDO> epicRequirementDOS = epicRequirementMapper.selectByDateAndStatus(startDate, endDate, null);
        if (CollectionUtil.isNotEmpty(epicRequirementDOS)) {
            ArrayList<DashboardVO.Status> boardStatusList = new ArrayList<>();
            Map<String, List<EpicRequirementDO>> collect = epicRequirementDOS.stream().collect(Collectors.groupingBy(EpicRequirementDO::getStatus));
            for (Map.Entry<String, List<EpicRequirementDO>> entry : collect.entrySet()) {
                DashboardVO.Status status = new DashboardVO.Status();
                status.setStatus(entry.getKey());
                status.setCount(entry.getValue().size());
                BigDecimal ratio = BigDecimal.valueOf((double) entry.getValue().size() / epicRequirementDOS.size())
                        .setScale(4, RoundingMode.HALF_UP);
                status.setRatio(ratio.doubleValue());
                boardStatusList.add(status);
            }
            result.setStatus(boardStatusList);

            List<DashboardCountDTO> dashboardCountDTOS = calendarBoardMapper.selectDashBoardCountList();
            ArrayList<DashboardVO.Board> boards = new ArrayList<>();

            for (DashboardCountDTO dashboardCountDTO : dashboardCountDTOS) {
                //获取所有分组
                DashboardVO.Board board = new DashboardVO.Board();
                board.setBoardId(String.valueOf(dashboardCountDTO.getBoardId()));
                board.setBoardName(dashboardCountDTO.getBoardName());
                List<Long> projectIdList = Arrays.stream(dashboardCountDTO.getProjectIds().split(";"))
                        .map(Long::parseLong)
                        .toList();
                List<EpicRequirementDO> totalEpic = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(projectIdList, null, null, null, null);
                List<EpicRequirementDO> onlineEpic = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(projectIdList, "已上线", null, null, null);
                board.setTotal(totalEpic.size());
                board.setOnline(onlineEpic.size());

                //获取每个分组按业务部门需求统计情况
                ArrayList<DashboardVO.Board.Department> boardDepartments = getDepartmentsOnline(dashboardCountDTO, onlineEpic, totalEpic);
                board.setDepartments(boardDepartments);
                boards.add(board);
            }

            result.setBoards(boards);

        }

        return result;
    }

    @Override
    public DashboardStatisticVO statisticByDepart(String boardId, String departmentId, String startDate, String endDate) {
        DashboardStatisticVO result = new DashboardStatisticVO();
        DashboardCountDTO dashboardCountDTO = calendarBoardMapper.selectDashBoardById(Long.valueOf(boardId));
        List<Long> projectIdList = Arrays.stream(dashboardCountDTO.getProjectIds().split(";"))
                .map(Long::parseLong)
                .toList();
        if (StringUtils.isBlank(endDate)) {
            endDate = DateUtil.format(DateUtil.beginOfMonth(new Date()), DatePattern.NORM_MONTH_PATTERN);
        }
        if (StringUtils.isBlank(startDate)) {
            startDate = "2025-01";
        }
        List<String> monthList = getMonthsBetween(startDate, endDate);
        ArrayList<DashboardStatisticVO.Status> statuses = new ArrayList<>();
        ArrayList<DashboardStatisticVO.Throughput> throughputs = new ArrayList<>();
        ArrayList<DashboardStatisticVO.Workload> workloads = new ArrayList<>();
        ArrayList<DashboardStatisticVO.Leadtime> leadtimes = new ArrayList<>();

        // 处理每个月的统计数据
        List<EpicRequirementDO> epicList = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(projectIdList, null, getFirstDayOfMonth(startDate), getLastDayOfMonth(endDate), departmentId);
        Map<String, List<EpicRequirementDO>> epictStatusMap = epicList.stream().filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty())
                .collect(Collectors.groupingBy(EpicRequirementDO::getStatus));
        for (Map.Entry<String, List<EpicRequirementDO>> entry : epictStatusMap.entrySet()) {
            DashboardStatisticVO.Status status = new DashboardStatisticVO.Status();
            status.setStatus(entry.getKey());
            status.setCount(entry.getValue().size());
            BigDecimal ratio = BigDecimal.valueOf((double) entry.getValue().size() / epicList.size())
                    .setScale(4, RoundingMode.HALF_UP);
            status.setRatio(ratio.doubleValue());
            statuses.add(status);
        }
        result.setStatus(statuses);

        // 对每个月份进行统计处理
        for (String month : monthList) {
            String firstDay = getFirstDayOfMonth(month);
            String lastDay = getLastDayOfMonth(month);
            List<EpicRequirementDO> monthEpic = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(projectIdList, null, firstDay, lastDay, departmentId);
            Map<String, List<EpicRequirementDO>> monthEpicStatusMap = monthEpic.stream().filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty())
                    .collect(Collectors.groupingBy(EpicRequirementDO::getStatus));

            // 处理每个月的吞吐量数据
            DashboardStatisticVO.Throughput throughput = new DashboardStatisticVO.Throughput();
            int pool = 0;
            int online = 0;
            for (String status : monthEpicStatusMap.keySet()) {
                if ("已上线".equals(status)) {
                    pool++;
                    online++;
                }
                //需求入池,需求分析,需求待确认,需求已确认,需求研发,待产品验收,待用户验收,用户已验收
                if ("需求入池".equals(status) || "需求分析".equals(status) || "需求待确认".equals(status) ||
                        "需求已确认".equals(status) || "需求研发".equals(status) || "待产品验收".equals(status) ||
                        "待用户验收".equals(status) || "用户已验收".equals(status) || "需求投产".equals(status)) {
                    pool++;
                }
            }
            throughput.setMonth(month);
            throughput.setPool(pool);
            throughput.setOnline(online);
            throughputs.add(throughput);
            // 处理每个月的工作量数据
            DashboardStatisticVO.Workload workload = new DashboardStatisticVO.Workload();
            workload.setMonth(month);
            BigDecimal totalWorkload = BigDecimal.ZERO;
            for (EpicRequirementDO epic : monthEpic) {
                if (epic.getDevelopmentActualWorkload() != null && epic.getDevelopmentActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getDevelopmentActualWorkload());
                } else if (epic.getDevelopmentActualWorkloadAuto() != null && epic.getDevelopmentActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getDevelopmentActualWorkloadAuto());
                }
                if (epic.getTestActualWorkload() != null && epic.getTestActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getTestActualWorkload());
                } else if (epic.getTestActualWorkloadAuto() != null && epic.getTestActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getTestActualWorkloadAuto());
                }
                if (epic.getProductActualWorkload() != null && epic.getProductActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getProductActualWorkload());
                } else if (epic.getProductActualWorkloadAuto() != null && epic.getProductActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    totalWorkload = totalWorkload.add(epic.getProductActualWorkloadAuto());
                }
            }
            workload.setWorkload(totalWorkload);
            workloads.add(workload);

            // 处理每个月的平均交付时长数据
            DashboardStatisticVO.Leadtime leadtime = new DashboardStatisticVO.Leadtime();
            leadtime.setMonth(month);
            leadtime.setDemandCount(online);
            List<EpicRequirementDO> onlineEpic = monthEpicStatusMap.get("已上线");
            if (onlineEpic != null && onlineEpic.size() > 0) {
                BigDecimal totalLeadtime = BigDecimal.ZERO;
                for (EpicRequirementDO epic : onlineEpic) {
                    if (epic.getConfirmationDate() != null && epic.getActualLaunchTime() != null) {
                        long daysBetween = ChronoUnit.DAYS.between(
                                epic.getConfirmationDate().toLocalDate(),
                                epic.getActualLaunchTime().toLocalDate()
                        );
                        totalLeadtime = totalLeadtime.add(BigDecimal.valueOf(daysBetween));
                    }
                }
                leadtime.setAvgLeadtime(totalLeadtime.divide(BigDecimal.valueOf(online), 2, RoundingMode.HALF_UP));
            }
            leadtimes.add(leadtime);

        }
        result.setLeadtime(leadtimes);
        result.setThroughput(throughputs);
        result.setWorkload(workloads);
        return result;
    }

    @Override
    public OverViewMonthVO overviewMonth(String startDate, String endDate) {
        OverViewMonthVO result = new OverViewMonthVO();
        String firstDay = getFirstDayOfMonth(startDate);
        String lastDay = getLastDayOfMonth(endDate);
        List<DashboardCountDTO> dashboardCountDTOS = calendarBoardMapper.selectDashBoardCountList();
        ArrayList<OverViewMonthVO.Board> boards = new ArrayList<>();
        for (DashboardCountDTO dashboardCountDTO : dashboardCountDTOS) {
            OverViewMonthVO.Board board = new OverViewMonthVO.Board();
            board.setBoardId(dashboardCountDTO.getBoardId());
            board.setBoardName(dashboardCountDTO.getBoardName());
            List<Long> projectIdList = Arrays.stream(dashboardCountDTO.getProjectIds().split(";"))
                    .map(Long::parseLong)
                    .toList();
            List<EpicRequirementDO> monthEpic = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(projectIdList, "已上线", firstDay, lastDay, null);
            board.setTotalOnline(monthEpic.size());

            Map<String, List<EpicRequirementDO>> collect = monthEpic.stream().filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty())
                    .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
            ArrayList<OverViewMonthVO.Department> overViewDepartments = getOverViewDepartments(dashboardCountDTO, collect);
            board.setDepartment(overViewDepartments);
            boards.add(board);
        }
        result.setBoards(boards);

        List<EpicRequirementDO> totalMonthEpic = epicRequirementMapper.selectPendingCountByProjectIdListAndStatus(null, "已上线", firstDay, lastDay, null);
        Map<String, List<EpicRequirementDO>> frontCollect = totalMonthEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("前台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<OverViewMonthVO.Department> frontDepartments = getOverViewDepartments(null, frontCollect);
        result.setFrontDepartments(frontDepartments);

        Map<String, List<EpicRequirementDO>> midCollect = totalMonthEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("中台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<OverViewMonthVO.Department> midDepartments = getOverViewDepartments(null, midCollect);
        result.setMidDepartments(midDepartments);

        Map<String, List<EpicRequirementDO>> backCollect = totalMonthEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("后台部门"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<OverViewMonthVO.Department> backDepartments = getOverViewDepartments(null, backCollect);
        result.setBackDepartments(backDepartments);

        Map<String, List<EpicRequirementDO>> childCollect = totalMonthEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty()
                        && DepartmentEnum.getByName(epic.getProposerDepartment()) != null  // 添加空值检查
                        && DepartmentEnum.getByName(epic.getProposerDepartment()).getType().equals("子公司"))
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        ArrayList<OverViewMonthVO.Department> childDepartments = getOverViewDepartments(null, childCollect);
        result.setChildrenDepartments(childDepartments);

        return result;
    }

    @Override
    public PageResult<EpicPageRespVO> getRequireList(EpicPageReqVO epicPageReqVO) {
        Page page = new Page<EpicPageRespVO>(epicPageReqVO.getPageNo(), epicPageReqVO.getPageSize());
        if (StringUtils.isNotBlank(epicPageReqVO.getStatus())) {
            epicPageReqVO.setStatusList(Arrays.stream(epicPageReqVO.getStatus().split(",")).toList());
        }
        if (StringUtils.isNotBlank(epicPageReqVO.getProjectNames())) {
            epicPageReqVO.setProjectNameList(Arrays.stream(epicPageReqVO.getProjectNames().split(",")).toList());
        }
        if (StringUtils.isNotBlank(epicPageReqVO.getProposerDepartments())) {
            epicPageReqVO.setProposerDepartmentList(Arrays.stream(epicPageReqVO.getProposerDepartments().split(",")).toList());
        }

        IPage result = epicRequirementMapper.getRequireListByCustomSql(page, epicPageReqVO);
        return new PageResult(result.getRecords(), result.getTotal());
    }

    @Override
    public EpicProgressDetailVO getEpicProgressById(String id) {
        Long targetId = Long.parseLong(id);
        EpicRequirementDO epicRequirementDO = epicRequirementMapper.selectById(targetId);
        ProjectDO projectDO = projectMapper.selectById(epicRequirementDO.getProjectId());
        EpicProgressDetailVO epicProgressDetailVO = new EpicProgressDetailVO();
        epicProgressDetailVO.setEpicId(String.valueOf(epicRequirementDO.getId()));
        epicProgressDetailVO.setEpicName(epicRequirementDO.getTitle());
        epicProgressDetailVO.setDescription(epicRequirementDO.getDescription());
        epicProgressDetailVO.setDescriptionHtml(epicRequirementDO.getDescriptionHtml());
        epicProgressDetailVO.setStatus(epicRequirementDO.getStatus());
        epicProgressDetailVO.setProposerDepartment(epicRequirementDO.getProposerDepartment());
        epicProgressDetailVO.setProposer(epicRequirementDO.getProposer());
        epicProgressDetailVO.setProposalDate(epicRequirementDO.getProposalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        epicProgressDetailVO.setExpectedLaunchTime(epicRequirementDO.getExpectedLaunchTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        epicProgressDetailVO.setPlanLaunchTime(epicRequirementDO.getPlanLaunchTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        epicProgressDetailVO.setProductManager(epicRequirementDO.getProductManager());
        epicProgressDetailVO.setProjectLevel(projectDO.getProjectLevel());

        epicProgressDetailVO.setProjectName(projectDO.getProjectName());

        List<EpicProgressDetailVO.History> histories = new ArrayList<>();
        List<IssuePointTimeDTO> issuePointTimeById = issueMapper.getIssuePointTimeById(targetId);
        for (IssuePointTimeDTO issuePointTimeDTO : issuePointTimeById) {
            String status = issuePointTimeDTO.getStatus();
            if (status.equals("待评估")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("提出");
                history.setTitle("需求提出");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("产品经理", epicRequirementDO.getProductManager());
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("需求入池")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("入池");
                history.setTitle("需求入池");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("涉及系统", epicRequirementDO.getInvolvedSystem());
                hashMap.put("预估产出", epicRequirementDO.getEstimatedOutput());
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("需求分析")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("分析");
                history.setTitle("需求分析");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("预估产品工作量", epicRequirementDO.getProductEstimatedWorkload());
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("需求已确认")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("确认");
                history.setTitle("需求确认");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("确认人", epicRequirementDO.getProposer());
                hashMap.put("确认时间", epicRequirementDO.getConfirmationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("需求研发")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("研发");
                history.setTitle("需求研发");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("开发负责人", epicRequirementDO.getDevelopmentManager());
                hashMap.put("测试负责人", epicRequirementDO.getTestManager());
                hashMap.put("开发预估工作量", epicRequirementDO.getDevelopmentEstimatedWorkload());
                hashMap.put("测试预估工作量", epicRequirementDO.getTestEstimatedWorkload());
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("用户已验收")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("验收");
                history.setTitle("用户验收");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("验收人", epicRequirementDO.getProposer());
                hashMap.put("验收时间", issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setResult(hashMap);
                histories.add(history);
            }
            if (status.equals("已上线")) {
                EpicProgressDetailVO.History history = new EpicProgressDetailVO.History();
                history.setHandler(issuePointTimeDTO.getUserName());
                history.setHandleTime(issuePointTimeDTO.getPointTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setShortName("发布");
                history.setTitle("功能发布");
                LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                hashMap.put("实际上线时间", epicRequirementDO.getActualLaunchTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                history.setResult(hashMap);
                histories.add(history);
            }

        }
        epicProgressDetailVO.setHistories(histories);
        return epicProgressDetailVO;
    }

    // 在 DashboardServiceImpl 类中添加以下方法：
    private List<String> getMonthsBetween(String startDate, String endDate) {
        List<String> months = new ArrayList<>();

        // 解析开始和结束年月
        YearMonth start = YearMonth.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM"));
        YearMonth end = YearMonth.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM"));

        // 生成月份列表
        YearMonth current = start;
        while (!current.isAfter(end)) {
            months.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            current = current.plusMonths(1);
        }

        return months;
    }

    private String getFirstDayOfMonth(String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        return ym.atDay(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    private String getLastDayOfMonth(String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        return ym.atEndOfMonth().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    private ArrayList<DashboardVO.Board.Department> getDepartmentsOnline(DashboardCountDTO dashboardCountDTO, List<EpicRequirementDO> onlineEpic, List<EpicRequirementDO> totalEpic) {
        ArrayList<DashboardVO.Board.Department> boardDepartments = new ArrayList<>();
        Map<String, List<EpicRequirementDO>> totalEpicDepart = totalEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty())
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        Map<String, List<EpicRequirementDO>> onlineEpicDepart = onlineEpic.stream()
                .filter(epic -> epic.getProposerDepartment() != null && !epic.getProposerDepartment().isEmpty())
                .collect(Collectors.groupingBy(EpicRequirementDO::getProposerDepartment));
        for (Map.Entry<String, List<EpicRequirementDO>> entry : totalEpicDepart.entrySet()) {
            DashboardVO.Board.Department boardDepartment = new DashboardVO.Board.Department();
            boardDepartment.setDepartmentId(entry.getKey());
            boardDepartment.setProposerDepartment(entry.getKey());
            boardDepartment.setTotal(entry.getValue().size());
            boardDepartment.setOnline(onlineEpicDepart.get(entry.getKey()) == null ? 0 : onlineEpicDepart.get(entry.getKey()).size());
            boardDepartments.add(boardDepartment);
        }
        return boardDepartments;
    }

    private ArrayList<OverViewMonthVO.Department> getOverViewDepartments(DashboardCountDTO dashboardCountDTO, Map<String, List<EpicRequirementDO>> collect) {
        ArrayList<OverViewMonthVO.Department> boardDepartments = new ArrayList<>();
        for (Map.Entry<String, List<EpicRequirementDO>> entry : collect.entrySet()) {
            OverViewMonthVO.Department boardDepartment = new OverViewMonthVO.Department();
            String departmentName = entry.getKey();
            List<EpicRequirementDO> epicList = entry.getValue();
            List<Long> epicIdList = new ArrayList<>();
            BigDecimal actualWorkload = BigDecimal.ZERO;
            BigDecimal totalLeadtime = BigDecimal.ZERO;
            for (EpicRequirementDO epic : epicList) {
                epicIdList.add(epic.getId());

                if (epic.getDevelopmentActualWorkload() != null && epic.getDevelopmentActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getDevelopmentActualWorkload());
                } else if (epic.getDevelopmentActualWorkloadAuto() != null && epic.getDevelopmentActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getDevelopmentActualWorkloadAuto());
                } else {
                    actualWorkload = actualWorkload.add(epic.getDevelopmentEstimatedWorkload());
                }

                if (epic.getTestActualWorkload() != null && epic.getTestActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getTestActualWorkload());
                } else if (epic.getTestActualWorkloadAuto() != null && epic.getTestActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getTestActualWorkloadAuto());
                } else {
                    actualWorkload = actualWorkload.add(epic.getTestEstimatedWorkload());
                }

                if (epic.getProductActualWorkload() != null && epic.getProductActualWorkload().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getProductActualWorkload());
                } else if (epic.getProductActualWorkloadAuto() != null && epic.getProductActualWorkloadAuto().compareTo(BigDecimal.ZERO) > 0) {
                    actualWorkload = actualWorkload.add(epic.getProductActualWorkloadAuto());
                } else {
                    actualWorkload = actualWorkload.add(epic.getProductEstimatedWorkload());
                }

                if (epic.getConfirmationDate() != null && epic.getActualLaunchTime() != null) {
                    long daysBetween = ChronoUnit.DAYS.between(
                            epic.getConfirmationDate().toLocalDate(),
                            epic.getActualLaunchTime().toLocalDate()
                    );
                    totalLeadtime = totalLeadtime.add(BigDecimal.valueOf(daysBetween));
                }
            }

            boardDepartment.setDepartmentId(departmentName);
            if (dashboardCountDTO != null) {
                boardDepartment.setBoardId(String.valueOf(dashboardCountDTO.getBoardId()));
            }
            boardDepartment.setProposerDepartment(departmentName);
            boardDepartment.setDemand(epicIdList.size());

            List<FeatureRequirementDO> featureList = featureRequirementMapper.selectByParntIdList(epicIdList);
            if (CollectionUtil.isNotEmpty(featureList)) {
                boardDepartment.setFeature(featureList.size());
            }

            boardDepartment.setWorkload(actualWorkload);
            boardDepartment.setAverage(totalLeadtime.divide(BigDecimal.valueOf(epicIdList.size()), 2, RoundingMode.HALF_UP));
            boardDepartments.add(boardDepartment);
        }
        return boardDepartments;
    }

    @NotNull
    private ArrayList<DashboardPendingVO.Department> getDepartments(DashboardCountDTO dashboardCountDTO, Map<String, List<EpicRequirementDO>> collect) {
        ArrayList<DashboardPendingVO.Department> boardDepartments = new ArrayList<>();
        for (Map.Entry<String, List<EpicRequirementDO>> entry : collect.entrySet()) {
            DashboardPendingVO.Department boardDepartment = new DashboardPendingVO.Department();
            String departmentName = entry.getKey();
            List<EpicRequirementDO> epicList = entry.getValue();
            List<Long> epicIdList = new ArrayList<>();
            BigDecimal estimate = BigDecimal.ZERO;
            for (EpicRequirementDO epic : epicList) {
                epicIdList.add(epic.getId());
                estimate = estimate.add(epic.getProductEstimatedWorkload());
                estimate = estimate.add(epic.getDevelopmentEstimatedWorkload());
                estimate = estimate.add(epic.getTestEstimatedWorkload());
            }

            boardDepartment.setDepartmentId(departmentName);
            if (dashboardCountDTO != null) {
                boardDepartment.setBoardId(String.valueOf(dashboardCountDTO.getBoardId()));
            }
            boardDepartment.setProposerDepartment(departmentName);
            boardDepartment.setDemand(epicIdList.size());

            List<FeatureRequirementDO> featureList = featureRequirementMapper.selectByParntIdList(epicIdList);
            if (CollectionUtil.isNotEmpty(featureList)) {
                boardDepartment.setFeature(featureList.size());

                List<Long> featureIdList = featureList.stream().map(FeatureRequirementDO::getId).toList();
                List<UserStoryDO> userStoryList = userStoryMapper.selectByParntIdList(featureIdList);
                boardDepartment.setStory(userStoryList.size());
            }

            boardDepartment.setEstimated(estimate);
            boardDepartments.add(boardDepartment);
        }
        return boardDepartments;
    }
}
