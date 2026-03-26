package com.rosino.cm.effi.layer.service.pmo.impl;

import com.rosino.cm.effi.layer.common.vo.pmo.MonthExcelRespVO;
import com.rosino.cm.effi.layer.dal.config.AttendanceRuleProperties;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.BugDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.IssuePointTimeDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.TaskDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.AttendanceRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserStatisticsSliceDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestCaseDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestPlanCaseExecutionDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.BugMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.IssuePointTimeMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.TaskMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.AttendanceRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.DeptMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserStatisticsSliceMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.tests.TestCaseMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.tests.TestPlanCaseExecMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.tests.TestPlanCaseMapper;
import com.rosino.cm.effi.layer.service.pmo.PMOStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-17 14:06
 * @Description：
 */
@Service
@Slf4j
public class PMOStatisticsServiceImpl implements PMOStatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DeptMapper deptMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private AttendanceRuleProperties attendanceRuleProperties;

    @Autowired
    private UserStatisticsSliceMapper userStatisticsSliceMapper;

    @Autowired
    private AttendanceRecordMapper attendanceRecordMapper;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private IssuePointTimeMapper issuePointTimeMapper;

    @Autowired
    private BugMapper bugMapper;

    @Autowired
    private TestCaseMapper testCaseMaper;

    @Autowired
    private TestPlanCaseMapper testPlanCaseMapper;

    @Autowired
    private TestPlanCaseExecMapper testPlanCaseExecMapper;

    @Override
    public List<MonthExcelRespVO> exportMonthExcel(String startDate, String endDate) {
        ArrayList<MonthExcelRespVO> list = new ArrayList<>();
        LocalDate startTime = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate endTime = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startLocalDateTime = startTime.atStartOfDay();
        LocalDateTime endLocalDateTime = endTime.plusDays(1).atStartOfDay();

        // 根据 部门进行数据跑批
        List<UserDO> userDOList = userMapper.selectListByDeptId(attendanceRuleProperties.getDeptId());
        for (UserDO userDO : userDOList) {
            if ((userDO.getLeaveDate() != null) && (userDO.getLeaveDate().compareTo(startTime) < 0)) {
                continue;
            }
            if (userDO.getJoinDate() != null && userDO.getJoinDate().compareTo(endTime) > 0) {
                continue;
            }

            log.info("开始处理用户：{}", userDO.getUserName());
            MonthExcelRespVO respVO = new MonthExcelRespVO();
            respVO.setUserName(userDO.getUserName());
            DepartDO departDO = deptMapper.selectById(userDO.getDeptId());
            respVO.setDeptName(departDO.getName());
            respVO.setUserType(userDO.getUserType());
            PostDO postDO = postMapper.selectById(Long.valueOf(userDO.getPostIds()));
            respVO.setPostName(postDO.getName());
            respVO.setUserCode(userDO.getUserCode());
            respVO.setEntryDate(userDO.getJoinDate());
            respVO.setLeaveDate(userDO.getLeaveDate());

            //下面开始计算任务和考勤
            BigDecimal duration = BigDecimal.ZERO;
            int addCode = 0;
            int minusCode = 0;
            List<UserStatisticsSliceDO> userStatisticsSliceDO = userStatisticsSliceMapper.selectByUserIdBetweenDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
            for (UserStatisticsSliceDO sliceDO : userStatisticsSliceDO) {
                duration = duration.add(sliceDO.getDuration());
                addCode += sliceDO.getAddCodeLine();
                minusCode += sliceDO.getRemoveCodeLine();
            }

            respVO.setTaskHours(duration);
            respVO.setAddCodeLint(addCode);
            respVO.setDelCodeLint(minusCode);

            int attendanceCount = 0;
            BigDecimal attendDays = BigDecimal.ZERO;
            BigDecimal checkDays = BigDecimal.ZERO;
            BigDecimal billingDays = BigDecimal.ZERO;
            BigDecimal baseHours = BigDecimal.ZERO;
            BigDecimal actualHours = BigDecimal.ZERO;
            List<AttendanceRecordDO> attendanceRecordDOS = attendanceRecordMapper.selectByUserIdBetweenDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
            for (AttendanceRecordDO attendanceRecordDO : attendanceRecordDOS) {
                if (attendanceRecordDO.getPlanDuration() != null) {
                    baseHours = baseHours.add(attendanceRecordDO.getPlanDuration());
                }
                if (attendanceRecordDO.getActualDuration() != null) {
                    actualHours = actualHours.add(attendanceRecordDO.getActualDuration());
                }

                if (attendanceRecordDO.getPlanDuration() != null && attendanceRecordDO.getPlanDuration().compareTo(BigDecimal.ZERO) > 0) {
                    if (attendanceRecordDO.getPlanDuration().compareTo(BigDecimal.valueOf(7.5)) < 0) {
                        attendDays = attendDays.add(BigDecimal.valueOf(0.5));
                    } else {
                        attendDays = attendDays.add(BigDecimal.valueOf(1));
                    }
                }
                if (attendanceRecordDO.getActualDuration() != null && attendanceRecordDO.getActualDuration().compareTo(BigDecimal.ZERO) > 0) {
                    if (attendanceRecordDO.getActualDuration().compareTo(BigDecimal.valueOf(7.5)) < 0) {
                        checkDays = checkDays.add(BigDecimal.valueOf(0.5));
                    } else {
                        checkDays = checkDays.add(BigDecimal.valueOf(1));
                    }
                }
                if (attendanceRecordDO.getLeaveType() != null && !attendanceRecordDO.getLeaveType().contains("调休")) {
                    billingDays = billingDays.add(BigDecimal.valueOf(1));
                } else {
                    if (attendanceRecordDO.getPlanDuration().compareTo(BigDecimal.ZERO) > 0) {
                        billingDays = billingDays.add(BigDecimal.valueOf(0.5));
                    }
                }
            }
            respVO.setBaseHours(baseHours);
            respVO.setActualHours(actualHours);
            respVO.setAttendDays(attendDays);
            respVO.setCheckDays(checkDays);
            respVO.setBillingDays(billingDays);


            List<TaskDO> taskDOS = taskMapper.selectByUserIdAndBetweenDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
            respVO.setTotalTaskNum(taskDOS.size());
            int completeTaskNum = 0;
            for (TaskDO taskDO : taskDOS) {
                IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(taskDO.getId(), "已完成");
                if (pointTimeDO != null && taskDO.getPlanEndTime() != null && pointTimeDO.getPointTime().compareTo(taskDO.getPlanEndTime()) > 0) {
                    completeTaskNum++;
                }
                if (pointTimeDO == null && taskDO.getPlanEndTime() != null && taskDO.getPlanEndTime().isBefore(endLocalDateTime)) {
                    completeTaskNum++;
                }
            }
            respVO.setCompleteTaskNum(completeTaskNum);

            int l1DefectNum = 0;
            BigDecimal l1DefectFixTime = BigDecimal.ZERO;
            int l2DefectNum = 0;
            BigDecimal l2DefectFixTime = BigDecimal.ZERO;
            int l3DefectNum = 0;
            BigDecimal l3DefectFixTime = BigDecimal.ZERO;
            int l4DefectNum = 0;
            BigDecimal l4DefectFixTime = BigDecimal.ZERO;
            if (postDO.getName().contains("测试")) {
                List<BugDO> bugDOS = bugMapper.selectByCreatorAndDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
                respVO.setTestDefectNum(bugDOS.size());
                for (BugDO bugDO : bugDOS) {
                    if (bugDO.getSeverity().equals("L1")) {
                        l1DefectNum = l1DefectNum + 1;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        IssuePointTimeDO finishTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "已验收");
                        if (pointTimeDO != null && finishTimeDO != null) {
                            double hours = Duration.between(pointTimeDO.getPointTime(), finishTimeDO.getPointTime()).toMinutes() / 60.0;
                            l1DefectFixTime = l1DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L2")) {
                        l2DefectNum = l2DefectNum + 1;
                        IssuePointTimeDO finishTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "已验收");
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        if (pointTimeDO != null && finishTimeDO != null) {
                            double hours = Duration.between(pointTimeDO.getPointTime(), finishTimeDO.getPointTime()).toMinutes() / 60.0;
                            l2DefectFixTime = l2DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L3")) {
                        l3DefectNum = l3DefectNum + 1;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        IssuePointTimeDO finishTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "已验收");
                        if (pointTimeDO != null && finishTimeDO != null) {
                            double hours = Duration.between(pointTimeDO.getPointTime(), finishTimeDO.getPointTime()).toMinutes() / 60.0;
                            l3DefectFixTime = l3DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L4")) {
                        l4DefectNum = l4DefectNum + 1;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        IssuePointTimeDO finishTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "已验收");
                        if (pointTimeDO != null && finishTimeDO != null) {
                            double hours = Duration.between(pointTimeDO.getPointTime(), finishTimeDO.getPointTime()).toMinutes() / 60.0;
                            l4DefectFixTime = l4DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    }
                }
                respVO.setL1DefectNum(l1DefectNum);
                if (l1DefectNum > 0) {
                    respVO.setL1DefectTestFixTime(l1DefectFixTime.divide(BigDecimal.valueOf(l1DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL1DefectTestFixTime(BigDecimal.ZERO);
                }
                respVO.setL2DefectNum(l2DefectNum);
                if (l2DefectNum > 0) {
                    respVO.setL2DefectTestFixTime(l2DefectFixTime.divide(BigDecimal.valueOf(l2DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL2DefectTestFixTime(BigDecimal.ZERO);
                }
                respVO.setL3DefectNum(l3DefectNum);
                if (l3DefectNum > 0) {
                    respVO.setL3DefectTestFixTime(l3DefectFixTime.divide(BigDecimal.valueOf(l3DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL3DefectTestFixTime(BigDecimal.ZERO);
                }
                respVO.setL4DefectNum(l4DefectNum);
                if (l4DefectNum > 0) {
                    respVO.setL4DefectTestFixTime(l4DefectFixTime.divide(BigDecimal.valueOf(l4DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL4DefectTestFixTime(BigDecimal.ZERO);
                }
                //测试案例
                List<TestCaseDO> testCaseDOS = testCaseMaper.selectByUserAndDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
                respVO.setWriteTestCaseNum(testCaseDOS.size());

                List<TestPlanCaseExecutionDO> testPlanCaseExecutionDOS = testPlanCaseExecMapper.selectByUserAndDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
                respVO.setTestExecuteNum(testPlanCaseExecutionDOS.size());

            } else if (postDO.getName().contains("开发")) {
                List<BugDO> bugDOS = bugMapper.selectCoAuthAndDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
                respVO.setDefectNum(bugDOS.size());
                int reopenNum = 0;
                for (BugDO bugDO : bugDOS) {
                    if (bugDO.getSeverity().equals("L1")) {
                        l1DefectNum++;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        if (pointTimeDO != null) {
                            double hours = Duration.between(bugDO.getCreateTime(), pointTimeDO.getPointTime()).toMinutes() / 60.0;
                            l1DefectFixTime = l1DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L2")) {
                        l2DefectNum++;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        if (pointTimeDO != null) {
                            double hours = Duration.between(bugDO.getCreateTime(), pointTimeDO.getPointTime()).toMinutes() / 60.0;
                            l2DefectFixTime = l2DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L3")) {
                        l3DefectNum++;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        if (pointTimeDO != null) {
                            double hours = Duration.between(bugDO.getCreateTime(), pointTimeDO.getPointTime()).toMinutes() / 60.0;
                            l3DefectFixTime = l3DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    } else if (bugDO.getSeverity().equals("L4")) {
                        l4DefectNum++;
                        IssuePointTimeDO pointTimeDO = issuePointTimeMapper.selectByStatus(bugDO.getId(), "待测试");
                        if (pointTimeDO != null) {
                            double hours = Duration.between(bugDO.getCreateTime(), pointTimeDO.getPointTime()).toMinutes() / 60.0;
                            l4DefectFixTime = l4DefectFixTime.add(BigDecimal.valueOf(hours));
                        }
                    }

                    if (bugDO.getReopenCount() != null && bugDO.getReopenCount() > 0) {
                        reopenNum = (int) (reopenNum + bugDO.getReopenCount());
                    }
                }
                respVO.setReopenDefectNum(reopenNum);
                respVO.setL1DefectNum(l1DefectNum);
                if (l1DefectNum > 0) {
                    respVO.setL1DefectFixTime(l1DefectFixTime.divide(BigDecimal.valueOf(l1DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL1DefectFixTime(BigDecimal.ZERO);
                }
                respVO.setL2DefectNum(l2DefectNum);
                if (l2DefectNum > 0) {
                    respVO.setL2DefectFixTime(l2DefectFixTime.divide(BigDecimal.valueOf(l2DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL2DefectFixTime(BigDecimal.ZERO);
                }
                respVO.setL3DefectNum(l3DefectNum);
                if (l3DefectNum > 0) {
                    respVO.setL3DefectFixTime(l3DefectFixTime.divide(BigDecimal.valueOf(l3DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL3DefectFixTime(BigDecimal.ZERO);
                }
                respVO.setL4DefectNum(l4DefectNum);
                if (l4DefectNum > 0) {
                    respVO.setL4DefectFixTime(l4DefectFixTime.divide(BigDecimal.valueOf(l4DefectNum), 2, BigDecimal.ROUND_HALF_UP));
                } else {
                    respVO.setL4DefectFixTime(BigDecimal.ZERO);
                }


            }

            List<BugDO> bugDOS = bugMapper.selectProdBugByDate(userDO.getUserCode(), startLocalDateTime, endLocalDateTime);
            respVO.setProductionDefectNum(bugDOS.size());
            int prodl1DefectNum = 0;
            int prodl2DefectNum = 0;
            int prodl3DefectNum = 0;
            int prodl4DefectNum = 0;
            for (BugDO bugDO : bugDOS) {
                if (bugDO.getSeverity().equals("L1")) {
                    prodl1DefectNum++;
                } else if (bugDO.getSeverity().equals("L2")) {
                    prodl2DefectNum++;
                } else if (bugDO.getSeverity().equals("L3")) {
                    prodl3DefectNum++;
                } else if (bugDO.getSeverity().equals("L4")) {
                    prodl4DefectNum++;
                }
            }
            respVO.setL1ProductionDefectNum(prodl1DefectNum);
            respVO.setL2ProductionDefectNum(prodl2DefectNum);
            respVO.setL3ProductionDefectNum(prodl3DefectNum);
            respVO.setL4ProductionDefectNum(prodl4DefectNum);

            list.add(respVO);
            log.info("处理完成用户：{}", userDO.getUserName());
        }

        return list;
    }
}
