package com.rosino.cm.effi.layer.service.outsource.impl;

import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadReqVO;
import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.BugDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestCaseDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestPlanCaseExecutionDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.BugMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.IssuePointTimeMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.tests.TestCaseMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.tests.TestPlanCaseExecMapper;
import com.rosino.cm.effi.layer.service.outsource.OutsourceWorkloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 外包人员工作量统计 Service 实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OutsourceWorkloadServiceImpl implements OutsourceWorkloadService {

    private final UserMapper userMapper;
    private final BugMapper bugMapper;
    private final TestCaseMapper testCaseMapper;
    private final TestPlanCaseExecMapper testPlanCaseExecMapper;
    private final IssuePointTimeMapper issuePointTimeMapper;

    @Override
    public List<OutsourceWorkloadRespVO> getOutsourceWorkload(OutsourceWorkloadReqVO reqVO) {
        // 1. 获取当前登录用户
        String oneId = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO currentUser = userMapper.selectByOneId(Long.valueOf(oneId));
        if (currentUser == null) {
            log.warn("当前登录用户未找到, oneId: {}", oneId);
            return new ArrayList<>();
        }
        String managerWorkNo = currentUser.getWorkNo();

        // 2. 查询当前用户管理的外包人员
        List<UserDO> outsourceUsers = userMapper.selectOutsourceByManager(managerWorkNo);
        if (outsourceUsers.isEmpty()) {
            return new ArrayList<>();
        }

        // 3. 解析时间范围
        LocalDate startDate = LocalDate.parse(reqVO.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate endDate = LocalDate.parse(reqVO.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        // 4. 遍历外包人员，统计各项工作量
        List<OutsourceWorkloadRespVO> result = new ArrayList<>();
        for (UserDO user : outsourceUsers) {
            String userCode = user.getUserCode();
            log.info("统计外包人员工作量: {} ({})", user.getUserName(), userCode);

            OutsourceWorkloadRespVO respVO = new OutsourceWorkloadRespVO();
            respVO.setUserCode(userCode);
            respVO.setUserName(user.getUserName());
            respVO.setDepartmentName(user.getDepartmentName());

            // 执行的用例数
            List<TestPlanCaseExecutionDO> executions = testPlanCaseExecMapper.selectByUserAndDate(userCode, startDateTime, endDateTime);
            respVO.setExecutedCaseCount(executions.size());

            // 提交的缺陷数（创建人为该用户，排除生产缺陷）
            List<BugDO> bugs = bugMapper.selectByCreatorAndDate(userCode, startDateTime, endDateTime);
            respVO.setSubmittedBugCount(bugs.size());

            // 验证的缺陷数（最后拖到已验收状态的更新人）
            Long verifiedCount = issuePointTimeMapper.countVerifiedByUpdaterAndDate(userCode, startDateTime, endDateTime);
            respVO.setVerifiedBugCount(verifiedCount.intValue());

            // 编写的用例数
            List<TestCaseDO> testCases = testCaseMapper.selectByUserAndDate(userCode, startDateTime, endDateTime);
            respVO.setWrittenCaseCount(testCases.size());

            result.add(respVO);
        }

        return result;
    }
}
