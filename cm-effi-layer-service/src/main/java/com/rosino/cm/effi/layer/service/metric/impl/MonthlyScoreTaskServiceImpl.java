package com.rosino.cm.effi.layer.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.wecom.common.dto.tencent.WecomMarkDownMsgReqDTO;
import com.rosino.biz.mit.wecom.common.enums.ThirdClientEnum;
import com.rosino.biz.mit.system.facade.api.dict.DictDataApi;
import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.system.common.dto.dict.DictDataRespDTO;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.cm.effi.layer.client.wecom.WecomMsgClientService;
import com.rosino.cm.effi.layer.common.dto.metric.MetricScoreItemDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyQuantSyncReqDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyScoreSaveReqDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyTaskInitiateReqDTO;
import com.rosino.cm.effi.layer.common.vo.metric.CategoryGroupedScoreVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricQuantSyncItemVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricQuantSyncResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeScoredItemVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricTaskPushResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyAssesseeVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreTaskVO;
import com.rosino.cm.effi.layer.common.vo.metric.FangyunQuantSyncResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.QualitativeSyncResultVO;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateDO;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateDetailDO;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FyBasicSchemeCalculateIndexDO;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyBasicSchemeCalculateMapper;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyBasicSchemeCalculateDetailMapper;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FyBasicSchemeCalculateIndexMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.EnumDictDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeItemDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricTaskPushLogDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MonthlyScoreTaskDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.ExternalQuantScoreDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.TaskMetricScoreDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FySubjectiveScoreDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.EnumDictMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricSchemeItemMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricSchemeMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricTaskPushLogMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MonthlyScoreTaskMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.ExternalQuantScoreMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.TaskMetricScoreMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.DeptMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.dal.mapper.fangyun.FySubjectiveScoreMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import com.rosino.cm.effi.layer.service.metric.MonthlyScoreTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MonthlyScoreTaskServiceImpl implements MonthlyScoreTaskService {

    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SCORING = "SCORING";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String TYPE_QUALITATIVE = "QUALITATIVE";
    private static final String TYPE_QUANTITATIVE = "QUANTITATIVE";
    private static final String SCORE_SOURCE_MANUAL = "MANUAL";
    private static final String SCORE_SOURCE_EXTERNAL_SYNC = "EXTERNAL_SYNC";
    private static final String DICT_TYPE_PUSH_PLAN = "METRIC_TASK_PUSH_PLAN";
    private static final String DICT_TYPE_MONTHLY_SCORE_CONFIG = "effi_monthly_score_config";
    private static final String CONFIG_KEY_LINK_TEMPLATE = "LINK_TEMPLATE";
    private static final String DEFAULT_LINK_TEMPLATE = "https://h5-cm-effi-stg1.rosino.com/#/pages/monthlyScore/assesseeList?scorerCode={scorerCode}&month={month}";

    /**
     * 字典类型：角色类型 -> 方云方案ID 映射
     * dict_code = roleType (如 RD/QA)，dict_value = 方云 schemeId（多个以英文逗号分隔）
     */
    private static final String DICT_TYPE_FANGYUN_QUANT_SCHEME_MAP = "FANGYUN_QUANT_SCHEME_MAP";

    /**
     * 字典类型：内部 fieldKey -> 方云 indexId 映射
     * dict_code = 内部 fieldKey，dict_value = 方云 indexId
     */
    private static final String DICT_TYPE_FANGYUN_INDEX_FIELD_MAP = "FANGYUN_INDEX_FIELD_MAP";
    private final Map<String, ReentrantLock> syncLocks = new ConcurrentHashMap<>();

    /** fieldKey -> FySubjectiveScoreDO setter 映射（编译时安全，显式映射） */
    private static final Map<String, BiConsumer<FySubjectiveScoreDO, Integer>> FIELD_KEY_SETTER_MAP = Map.of(
            "behavior_score",                 FySubjectiveScoreDO::setBehaviorScore,
            "delivery_quality_score",         FySubjectiveScoreDO::setDeliveryQualityScore,
            "innovation_contribution_score",  FySubjectiveScoreDO::setInnovationContributionScore,
            "major_issue_score",              FySubjectiveScoreDO::setMajorIssueScore,
            "team_management_score",          FySubjectiveScoreDO::setTeamManagementScore
    );

    @Autowired
    private MonthlyScoreTaskMapper monthlyScoreTaskMapper;
    @Autowired
    private MetricSchemeMapper metricSchemeMapper;
    @Autowired
    private MetricSchemeItemMapper metricSchemeItemMapper;
    @Autowired
    private TaskMetricScoreMapper taskMetricScoreMapper;
    @Autowired
    private ExternalQuantScoreMapper externalQuantScoreMapper;
    @Autowired
    private MetricTaskPushLogMapper metricTaskPushLogMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private PostMapper postMapper;
    @Autowired
    private EnumDictMapper enumDictMapper;
    @Autowired
    private WecomMsgClientService wecomMsgClientService;
    @Autowired
    private DictDataApi dictDataApi;
    @Autowired
    private FySubjectiveScoreMapper fySubjectiveScoreMapper;
    @Autowired
    private FyBasicSchemeCalculateMapper fyBasicSchemeCalculateMapper;
    @Autowired
    private FyBasicSchemeCalculateDetailMapper fyBasicSchemeCalculateDetailMapper;
    @Autowired
    private FyBasicSchemeCalculateIndexMapper fyBasicSchemeCalculateIndexMapper;


    // ==================== PC 端方法 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MetricTaskPushResultVO createMonthlyTasks(MonthlyTaskInitiateReqDTO reqDTO) {
        // 1. 查询所有有评分责任人的在职用户
        List<UserDO> users = userMapper.selectActiveScorable();
        if (users.isEmpty()) {
            throw new ServerException(-1, "没有可参与评分的用户（scorer_code 为空或无在职用户）");
        }

        // 2. 按用户 jobFunction 分组，为每个角色查找最新已发布方案
        Map<String, MetricSchemeDO> schemeCache = new java.util.HashMap<>();
        List<String> noSchemeRoles = new ArrayList<>();

        // 3. 批量创建月度评分任务（已存在则跳过）
        List<MonthlyScoreTaskDO> existingTasks = monthlyScoreTaskMapper.selectByMonth(reqDTO.getScoringMonth());
        Map<String, MonthlyScoreTaskDO> existingMap = existingTasks.stream()
                .collect(Collectors.toMap(MonthlyScoreTaskDO::getAssesseeCode, t -> t, (a, b) -> a));

        MetricTaskPushResultVO result = new MetricTaskPushResultVO();
        int created = 0, existed = 0, skipped = 0;

        for (UserDO user : users) {
            MonthlyScoreTaskDO existing = existingMap.get(user.getUserCode());
            if (existing != null) {
                existed++;
                continue;
            }

            // 根据用户 jobFunction 匹配方案
            String roleType = user.getJobFunction();
            if (roleType == null || roleType.isBlank()) {
                skipped++;
                log.warn("用户 {} ({}) 未设置 job_function，跳过", user.getUserCode(), user.getUserName());
                continue;
            }
            MetricSchemeDO scheme = schemeCache.computeIfAbsent(roleType, rt -> {
                MetricSchemeDO s = metricSchemeMapper.selectLatestPublished(rt);
                if (s == null) {
                    noSchemeRoles.add(rt);
                }
                return s;
            });
            if (scheme == null) {
                skipped++;
                continue;
            }

            MonthlyScoreTaskDO task = new MonthlyScoreTaskDO();
            task.setScoringMonth(reqDTO.getScoringMonth());
            task.setAssesseeCode(user.getUserCode());
            task.setAssesseeName(user.getUserName());
            task.setScorerCode(user.getScorerCode());
            task.setScorerName(user.getScorerName());
            task.setSchemeId(scheme.getId());
            task.setRoleType(roleType);
            task.setScoringStatus(STATUS_PENDING);
            monthlyScoreTaskMapper.insert(task);
            created++;
        }

        result.setTaskCreated(created);
        result.setTaskExisted(existed);
        result.setTaskSkipped(skipped);

        if (created == 0 && existed == 0) {
            String msg = "未创建任何评分任务";
            if (!noSchemeRoles.isEmpty()) {
                msg += "，以下角色无已发布方案: " + String.join("、", noSchemeRoles);
            }
            throw new ServerException(-1, msg);
        }

        return result;
    }

    @Override
    public void pushMonthlyTaskNotifications(String scoringMonth, MetricTaskPushResultVO result) {
        // 查询该月所有 PENDING 状态的任务
        List<MonthlyScoreTaskDO> pendingTasks = monthlyScoreTaskMapper.selectByMonth(scoringMonth)
                .stream()
                .filter(t -> STATUS_PENDING.equals(t.getScoringStatus()))
                .collect(Collectors.toList());

        if (pendingTasks.isEmpty()) {
            return;
        }

        // 读取推送配置（从 biz-mit-system 字典表 effi_monthly_score_config 获取）
        String[] linkTemplateHolder = {DEFAULT_LINK_TEMPLATE};
        try {
            CommonResult<List<DictDataRespDTO>> dictResp =
                    dictDataApi.getDictDataList(DICT_TYPE_MONTHLY_SCORE_CONFIG);
            log.info("[pushMonthlyTaskNotifications] 读取字典配置响应: code={}, data={}", dictResp.getCode(), dictResp.getData());
            if (Integer.valueOf(0).equals(dictResp.getCode()) && dictResp.getData() != null) {
                dictResp.getData().stream()
                        .filter(d -> CONFIG_KEY_LINK_TEMPLATE.equals(d.getLabel()))
                        .findFirst()
                        .ifPresent(d -> {
                            if (d.getValue() != null && !d.getValue().isBlank()) {
                                linkTemplateHolder[0] = d.getValue();
                            }
                        });
            }
        } catch (Exception e) {
            log.warn("[pushMonthlyTaskNotifications] 读取字典配置失败，使用默认链接模板: {}", e.getMessage());
        }
        log.info("[pushMonthlyTaskNotifications] 使用链接模板: {}", linkTemplateHolder[0]);
        String linkTemplate = linkTemplateHolder[0];

        // 按评分人分组
        Map<String, List<MonthlyScoreTaskDO>> scorerGroups = pendingTasks.stream()
                .collect(Collectors.groupingBy(MonthlyScoreTaskDO::getScorerCode));

        result.setTotal(scorerGroups.size());
        List<String> fails = new ArrayList<>();

        for (Map.Entry<String, List<MonthlyScoreTaskDO>> entry : scorerGroups.entrySet()) {
            String scorerCode = entry.getKey();
            List<MonthlyScoreTaskDO> tasks = entry.getValue();
            try {
                UserDO scorer = userMapper.selectByUserCode(scorerCode);
                if (scorer == null || scorer.getWecomId() == null || scorer.getWecomId().isBlank()) {
                    fails.add(scorerCode + ": 未找到评分人或企微ID为空");
                    result.setFail(result.getFail() + 1);
                    continue;
                }

                String link = linkTemplate
                        .replace("{scorerCode}", scorerCode)
                        .replace("{month}", scoringMonth);
                String assesseeNames = tasks.stream()
                        .map(MonthlyScoreTaskDO::getAssesseeName)
                        .limit(5)
                        .collect(Collectors.joining("、"));
                if (tasks.size() > 5) {
                    assesseeNames += "等" + tasks.size() + "人";
                }

                WecomMarkDownMsgReqDTO msg = new WecomMarkDownMsgReqDTO();
                msg.setClient(ThirdClientEnum.EFFI.getClientId());
                msg.setToUser(scorer.getOneId());
                msg.setContent(buildPushContent(scoringMonth, assesseeNames, link));
                wecomMsgClientService.sendMarkDownMsg(msg);

                // 推送成功 → 更新任务状态为 SCORING
                LocalDateTime now = LocalDateTime.now();
                for (MonthlyScoreTaskDO task : tasks) {
                    task.setScoringStatus(STATUS_SCORING);
                    task.setPushedAt(now);
                    monthlyScoreTaskMapper.updateById(task);
                }
                result.setSuccess(result.getSuccess() + 1);
            } catch (Exception ex) {
                log.error("月度评分推送失败 scorerCode={}", scorerCode, ex);
                result.setFail(result.getFail() + 1);
                fails.add(scorerCode + ": " + ex.getMessage());
            }
        }
        result.setFailDetails(fails);

        // 记录推送日志
        savePushLog(scoringMonth, result);
    }

    @Override
    public List<MonthlyScoreTaskVO> getMonthlyTaskList(String scoringMonth) {
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectByMonth(scoringMonth);
        return tasks.stream().map(this::toTaskVO).collect(Collectors.toList());
    }

    @Override
    public MonthlyScoreDetailVO getMonthlyScoreDetail(Long monthlyTaskId) {
        MonthlyScoreTaskDO task = monthlyScoreTaskMapper.selectById(monthlyTaskId);
        if (task == null) {
            throw new ServerException(-1, "评分任务不存在");
        }
        return buildScoreDetail(task, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MetricQuantSyncResultVO syncMonthlyQuantScores(MonthlyQuantSyncReqDTO reqDTO) {
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectByMonth(reqDTO.getScoringMonth());
        if (tasks.isEmpty()) {
            throw new ServerException(-1, "该月份无评分任务，请先发起月度任务");
        }

        ReentrantLock lock = syncLocks.computeIfAbsent(reqDTO.getScoringMonth(), k -> new ReentrantLock());
        lock.lock();
        try {
            MetricQuantSyncResultVO result = new MetricQuantSyncResultVO();
            result.setTotal(0);

            for (MonthlyScoreTaskDO task : tasks) {
                List<MetricSchemeItemDO> quantItems = metricSchemeItemMapper.selectList(
                        new LambdaQueryWrapper<MetricSchemeItemDO>()
                                .eq(MetricSchemeItemDO::getSchemeId, task.getSchemeId())
                                .eq(MetricSchemeItemDO::getMetricType, TYPE_QUANTITATIVE)
                                .orderByAsc(MetricSchemeItemDO::getDisplayOrder));

                result.setTotal(result.getTotal() + quantItems.size());

                // 查询外部定量分数表
                Map<String, ExternalQuantScoreDO> externalScoreMap = externalQuantScoreMapper
                        .selectByTaskId(task.getId())
                        .stream()
                        .collect(Collectors.toMap(ExternalQuantScoreDO::getMetricCode, s -> s, (a, b) -> a));

                for (MetricSchemeItemDO item : quantItems) {
                    MetricQuantSyncItemVO itemResult = new MetricQuantSyncItemVO();
                    itemResult.setMetricCode(item.getCode());
                    ExternalQuantScoreDO ext = externalScoreMap.get(item.getCode());
                    try {
                        upsertQuantScore(task.getId(), task.getSchemeId(), item,
                                ext == null ? null : ext.getScore());
                        if (ext == null) {
                            itemResult.setStatus("MISS");
                            itemResult.setMessage("外部表未命中，已回填为空");
                            result.setMiss(result.getMiss() + 1);
                        } else {
                            itemResult.setStatus("SUCCESS");
                            itemResult.setScore(ext.getScore());
                            result.setSuccess(result.getSuccess() + 1);
                        }
                    } catch (Exception ex) {
                        itemResult.setStatus("FAIL");
                        itemResult.setMessage(ex.getMessage());
                        result.setFail(result.getFail() + 1);
                    }
                    result.getItems().add(itemResult);
                }
            }
            return result;
        } finally {
            lock.unlock();
        }
    }

    // ==================== H5 端方法 ====================

    @Override
    public List<MonthlyAssesseeVO> getAssesseesForScorer(String scorerCode, String scoringMonth) {
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectByScorerAndMonth(scorerCode, scoringMonth);
        if (tasks.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量查询科室信息，避免 N+1 查询
        Set<String> assesseeCodes = tasks.stream()
                .map(MonthlyScoreTaskDO::getAssesseeCode)
                .collect(Collectors.toSet());
        Map<String, String> deptNameMap = batchFindDeptNames(assesseeCodes);
        Map<String, String> postNameMap = batchFindPostNames(assesseeCodes);

        return tasks.stream().map(task -> {
            MonthlyAssesseeVO vo = new MonthlyAssesseeVO();
            vo.setTaskId(task.getId());
            vo.setAssesseeCode(task.getAssesseeCode());
            vo.setAssesseeName(task.getAssesseeName());
            vo.setRoleType(task.getRoleType());
            vo.setScoringStatus(task.getScoringStatus());
            vo.setDeptName(deptNameMap.get(task.getAssesseeCode()));
            vo.setPostName(postNameMap.get(task.getAssesseeCode()));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 批量查询被考核人所属科室（优化性能）
     */
    private Map<String, String> batchFindDeptNames(Set<String> assesseeCodes) {
        if (assesseeCodes.isEmpty()) {
            return new HashMap<>();
        }

        // 1. 一次性查询所有 parent_code = '36' 的科室
        List<DepartDO> depts36 = deptMapper.selectList(
                new LambdaQueryWrapper<DepartDO>()
                        .eq(DepartDO::getParentCode, "36"));
        Map<Long, String> dept36Map = depts36.stream()
                .collect(Collectors.toMap(DepartDO::getId, DepartDO::getName, (a, b) -> a));

        // 2. 一次性查询所有相关用户（通过 userCode 或 workNo 匹配）
        List<UserDO> users = userMapper.selectList(
                new LambdaQueryWrapper<UserDO>()
                        .in(UserDO::getUserCode, assesseeCodes)
                        .or()
                        .in(UserDO::getWorkNo, assesseeCodes));

        // 3. 按 userCode/workNo 分组，优先选择 departmentName 不为空的
        Map<String, UserDO> userMap = new HashMap<>();
        // 先排序，让 departmentName 不为空的排在前面
        users.sort((a, b) -> {
            boolean aHas = a.getDepartmentName() != null && !a.getDepartmentName().isEmpty();
            boolean bHas = b.getDepartmentName() != null && !b.getDepartmentName().isEmpty();
            return Boolean.compare(bHas, aHas);
        });
        for (UserDO user : users) {
            if (user.getUserCode() != null && !userMap.containsKey(user.getUserCode())) {
                userMap.put(user.getUserCode(), user);
            }
            if (user.getWorkNo() != null && !userMap.containsKey(user.getWorkNo())) {
                userMap.put(user.getWorkNo(), user);
            }
        }

        // 4. 如果用户的 deptId 不在 dept36Map 中，需要查询所有部门并向上遍历
        Set<Long> allDeptIds = users.stream()
                .map(UserDO::getDeptId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, DepartDO> allDeptMap = new HashMap<>();
        if (!allDeptIds.isEmpty()) {
            List<DepartDO> allDepts = deptMapper.selectBatchIds(allDeptIds);
            allDeptMap = allDepts.stream()
                    .collect(Collectors.toMap(DepartDO::getId, d -> d, (a, b) -> a));
        }

        // 5. 构建 assesseeCode -> deptName 的映射
        Map<String, String> result = new HashMap<>();
        for (String code : assesseeCodes) {
            UserDO user = userMap.get(code);
            if (user == null || user.getDeptId() == null) {
                continue;
            }
            // 直接匹配 parent_code = '36' 的科室
            if (dept36Map.containsKey(user.getDeptId())) {
                result.put(code, dept36Map.get(user.getDeptId()));
            } else {
                // 向上查找
                DepartDO dept = allDeptMap.get(user.getDeptId());
                while (dept != null) {
                    if (dept36Map.containsKey(dept.getId())) {
                        result.put(code, dept36Map.get(dept.getId()));
                        break;
                    }
                    if (dept.getParentId() == null) {
                        break;
                    }
                    // 向上遍历可能需要查询父部门
                    if (!allDeptMap.containsKey(dept.getParentId())) {
                        DepartDO parentDept = deptMapper.selectById(dept.getParentId());
                        if (parentDept != null) {
                            allDeptMap.put(parentDept.getId(), parentDept);
                        }
                    }
                    dept = allDeptMap.get(dept.getParentId());
                }
            }
        }
        return result;
    }

    /**
     * 批量查询被考核人岗位名称：通过 t_cmel_user.post_ids 关联 t_cmel_post.id 查询
     */
    private Map<String, String> batchFindPostNames(Set<String> assesseeCodes) {
        if (assesseeCodes.isEmpty()) {
            return new HashMap<>();
        }

        // 1. 查询所有相关用户（通过 userCode 或 workNo 匹配），优先取 department_name 不为空的记录
        List<UserDO> users = userMapper.selectList(
                new LambdaQueryWrapper<UserDO>()
                        .in(UserDO::getUserCode, assesseeCodes)
                        .or()
                        .in(UserDO::getWorkNo, assesseeCodes)
                        .last("ORDER BY department_name IS NOT NULL DESC"));

        // 2. 按 userCode/workNo 分组，优先选择 department_name 不为空的记录的 postIds
        Map<String, String> codeToPostIds = new HashMap<>();
        // 已通过 SQL ORDER BY 保证 department_name 不为空的排在前，直接按顺序取第一条
        for (UserDO user : users) {
            if (user.getUserCode() != null && !codeToPostIds.containsKey(user.getUserCode())) {
                codeToPostIds.put(user.getUserCode(), user.getPostIds());
            }
            if (user.getWorkNo() != null && !codeToPostIds.containsKey(user.getWorkNo())) {
                codeToPostIds.put(user.getWorkNo(), user.getPostIds());
            }
        }

        // 3. 收集所有 postId，批量查询 t_cmel_post
        Set<Long> allPostIds = codeToPostIds.values().stream()
                .filter(ids -> ids != null && !ids.isEmpty())
                .flatMap(ids -> java.util.Arrays.stream(ids.split(",")))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> {
                    try { return Long.parseLong(s); }
                    catch (NumberFormatException e) { return null; }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> postIdToName = new HashMap<>();
        if (!allPostIds.isEmpty()) {
            List<PostDO> posts = postMapper.selectBatchIds(allPostIds);
            postIdToName = posts.stream()
                    .collect(Collectors.toMap(PostDO::getId, PostDO::getName, (a, b) -> a));
        }

        // 4. 构建 assesseeCode -> postName 映射（取第一个 postId 对应的岗位名）
        Map<String, String> result = new HashMap<>();
        final Map<Long, String> finalPostIdToName = postIdToName;
        for (String code : assesseeCodes) {
            String postIdsStr = codeToPostIds.get(code);
            if (postIdsStr == null || postIdsStr.isEmpty()) {
                continue;
            }
            String[] parts = postIdsStr.split(",");
            for (String part : parts) {
                try {
                    Long postId = Long.parseLong(part.trim());
                    String postName = finalPostIdToName.get(postId);
                    if (postName != null) {
                        result.put(code, postName);
                        break;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return result;
    }

    /**
     * 根据 assesseeCode 查询被考核人所属科室（parent_code = '36' 下的部门）
     */
    private String findDeptNameByAssesseeCode(String assesseeCode) {
        // 优先选择 department_name 不为空的记录
        UserDO user = userMapper.selectOne(
                new LambdaQueryWrapper<UserDO>()
                        .and(wrapper -> wrapper
                                .eq(UserDO::getUserCode, assesseeCode)
                                .or()
                                .eq(UserDO::getWorkNo, assesseeCode))
                        .last("ORDER BY department_name IS NOT NULL DESC LIMIT 1"));
        if (user == null || user.getDeptId() == null) {
            return null;
        }
        // 用 dept_id 匹配 t_cmel_dept 的 id 字段，向上查找 parent_code = '36' 的科室
        DepartDO dept = deptMapper.selectById(user.getDeptId());
        while (dept != null) {
            if ("36".equals(dept.getParentCode())) {
                return dept.getName();
            }
            if (dept.getParentId() == null) {
                break;
            }
            dept = deptMapper.selectById(dept.getParentId());
        }
        return null;
    }

    @Override
    public MonthlyScoreDetailVO getQualitativeItemsForScoring(Long monthlyTaskId) {
        MonthlyScoreTaskDO task = monthlyScoreTaskMapper.selectById(monthlyTaskId);
        if (task == null) {
            throw new ServerException(-1, "评分任务不存在");
        }
        return buildScoreDetail(task, TYPE_QUALITATIVE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveQualitativeScores(MonthlyScoreSaveReqDTO reqDTO) {
        MonthlyScoreTaskDO task = monthlyScoreTaskMapper.selectById(reqDTO.getTaskId());
        if (task == null) {
            throw new ServerException(-1, "评分任务不存在");
        }
        if (STATUS_COMPLETED.equals(task.getScoringStatus())) {
            throw new ServerException(-1, "该任务已完成评分，不可重复提交");
        }

        // 获取方案的定性指标
        List<MetricSchemeItemDO> qualItems = metricSchemeItemMapper.selectList(
                new LambdaQueryWrapper<MetricSchemeItemDO>()
                        .eq(MetricSchemeItemDO::getSchemeId, task.getSchemeId())
                        .eq(MetricSchemeItemDO::getMetricType, TYPE_QUALITATIVE));
        Set<String> allowedCodes = qualItems.stream()
                .map(MetricSchemeItemDO::getCode)
                .collect(Collectors.toSet());
        Map<String, MetricSchemeItemDO> itemMap = qualItems.stream()
                .collect(Collectors.toMap(MetricSchemeItemDO::getCode, i -> i, (a, b) -> a));

        // 校验并保存
        for (MetricScoreItemDTO scoreItem : reqDTO.getScores()) {
            if (!allowedCodes.contains(scoreItem.getMetricCode())) {
                throw new ServerException(-1, "评分项不属于当前方案的定性指标: " + scoreItem.getMetricCode());
            }
            // 校验分值范围
            MetricSchemeItemDO schemeDef = itemMap.get(scoreItem.getMetricCode());
            if (schemeDef != null && scoreItem.getScore() != null) {
                if (schemeDef.getInputRangeMin() != null
                        && scoreItem.getScore().compareTo(schemeDef.getInputRangeMin()) < 0) {
                    throw new ServerException(-1, schemeDef.getName() + " 分值不能低于 " + schemeDef.getInputRangeMin());
                }
                if (schemeDef.getInputRangeMax() != null
                        && scoreItem.getScore().compareTo(schemeDef.getInputRangeMax()) > 0) {
                    throw new ServerException(-1, schemeDef.getName() + " 分值不能超过 " + schemeDef.getInputRangeMax());
                }
            }

            // Upsert
            TaskMetricScoreDO existing = taskMetricScoreMapper.selectOne(
                    new LambdaQueryWrapper<TaskMetricScoreDO>()
                            .eq(TaskMetricScoreDO::getTaskId, reqDTO.getTaskId())
                            .eq(TaskMetricScoreDO::getMetricCode, scoreItem.getMetricCode())
                            .eq(TaskMetricScoreDO::getMetricType, TYPE_QUALITATIVE)
                            .last("LIMIT 1"));
            if (existing == null) {
                existing = new TaskMetricScoreDO();
                existing.setTaskId(reqDTO.getTaskId());
                existing.setSchemeId(task.getSchemeId());
                existing.setMetricCode(scoreItem.getMetricCode());
                existing.setFieldKey(scoreItem.getFieldKey());
                existing.setMetricType(TYPE_QUALITATIVE);
            }
            existing.setScore(scoreItem.getScore());
            existing.setComment(scoreItem.getComment());
            existing.setScoreSource(SCORE_SOURCE_MANUAL);
            if (existing.getId() == null) {
                taskMetricScoreMapper.insert(existing);
            } else {
                taskMetricScoreMapper.updateById(existing);
            }
        }

        // 检查是否所有定性指标都已评分
        List<TaskMetricScoreDO> savedScores = taskMetricScoreMapper.selectList(
                new LambdaQueryWrapper<TaskMetricScoreDO>()
                        .eq(TaskMetricScoreDO::getTaskId, reqDTO.getTaskId())
                        .eq(TaskMetricScoreDO::getMetricType, TYPE_QUALITATIVE));
        Set<String> scoredCodes = savedScores.stream()
                .filter(s -> s.getScore() != null)
                .map(TaskMetricScoreDO::getMetricCode)
                .collect(Collectors.toSet());
        if (scoredCodes.containsAll(allowedCodes)) {
            task.setScoringStatus(STATUS_COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            monthlyScoreTaskMapper.updateById(task);

            // 评分完成后，自动同步定性分数到方云（best-effort，不阻断评分流程）
            try {
                syncOneTaskQualitativeToFangyun(task);
            } catch (Exception e) {
                log.error("定性分数自动同步方云失败 taskId={}, assesseeCode={}", task.getId(), task.getAssesseeCode(), e);
            }
        } else if (STATUS_PENDING.equals(task.getScoringStatus())) {
            task.setScoringStatus(STATUS_SCORING);
            monthlyScoreTaskMapper.updateById(task);
        }
    }

    @Override
    public List<String> getPushedMonthList() {
        // 查询所有 pushed_at 不为空的记录，取 scoring_month 字段去重
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectList(
                new LambdaQueryWrapper<MonthlyScoreTaskDO>()
                        .isNotNull(MonthlyScoreTaskDO::getPushedAt)
                        .select(MonthlyScoreTaskDO::getScoringMonth));
        return tasks.stream()
                .map(MonthlyScoreTaskDO::getScoringMonth)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted((a, b) -> b.compareTo(a))  // 降序排列
                .collect(Collectors.toList());
    }

    // ==================== 方云同步 ====================

    @Override
    public FangyunQuantSyncResultVO syncFangyunQuantScores(String scoringMonth) {
        // 1. 将 scoringMonth（如 2026-02）转换为方云 timeCycle 格式（如 202602）
        String timeCycle = scoringMonth.replace("-", "");

        // 2. 从字典读取 roleType -> schemeId(s) 映射
        //    dict_code = roleType，dict_value = 方云 schemeId（多个以英文逗号分隔）
        Map<String, String> schemeMapConfig = enumDictMapper.selectList(
                        new LambdaQueryWrapper<EnumDictDO>()
                                .eq(EnumDictDO::getDictType, DICT_TYPE_FANGYUN_QUANT_SCHEME_MAP)
                                .eq(EnumDictDO::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(EnumDictDO::getDictCode, EnumDictDO::getDictValue, (a, b) -> b));

        // 3. 从字典读取 fieldKey -> indexId 映射
        //    dict_code = 内部 fieldKey，dict_value = 方云 indexId
        Map<String, String> indexFieldConfig = enumDictMapper.selectList(
                        new LambdaQueryWrapper<EnumDictDO>()
                                .eq(EnumDictDO::getDictType, DICT_TYPE_FANGYUN_INDEX_FIELD_MAP)
                                .eq(EnumDictDO::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(EnumDictDO::getDictCode, EnumDictDO::getDictValue, (a, b) -> b));

        FangyunQuantSyncResultVO result = new FangyunQuantSyncResultVO();

        if (schemeMapConfig.isEmpty()) {
            log.warn("[syncFangyunQuantScores] 字典 {} 无配置，跳过同步", DICT_TYPE_FANGYUN_QUANT_SCHEME_MAP);
            result.getFailDetails().add("字典 " + DICT_TYPE_FANGYUN_QUANT_SCHEME_MAP + " 无配置，跳过同步");
            return result;
        }
        if (indexFieldConfig.isEmpty()) {
            log.warn("[syncFangyunQuantScores] 字典 {} 无配置，跳过同步", DICT_TYPE_FANGYUN_INDEX_FIELD_MAP);
            result.getFailDetails().add("字典 " + DICT_TYPE_FANGYUN_INDEX_FIELD_MAP + " 无配置，跳过同步");
            return result;
        }

        // 4. 查询当月所有评分任务
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectByMonth(scoringMonth);
        if (tasks.isEmpty()) {
            log.info("[syncFangyunQuantScores] 月份 {} 无评分任务", scoringMonth);
            return result;
        }
        result.setTotal(tasks.size());

        // 5. 预先按 schemeId 加载方云计算记录（避免重复查询）
        //    key = schemeId，value = 方云计算记录
        Map<String, FyBasicSchemeCalculateDO> calculateCache = new HashMap<>();

        for (MonthlyScoreTaskDO task : tasks) {
            try {
                String roleType = task.getRoleType();
                String schemeIdsStr = schemeMapConfig.get(roleType);
                if (schemeIdsStr == null || schemeIdsStr.isBlank()) {
                    log.info("[syncFangyunQuantScores] 角色 {} 无方云方案映射，跳过 taskId={}", roleType, task.getId());
                    result.setSkip(result.getSkip() + 1);
                    result.getFailDetails().add(task.getAssesseeName() + "(" + task.getAssesseeCode() + "): 角色 " + roleType + " 无方云方案映射配置");
                    continue;
                }

                // 6. 支持多方案：对每个配置的 schemeId 尝试查找员工计算明细
                String[] schemeIds = schemeIdsStr.split(",");
                boolean hitAny = false;
                for (String schemeId : schemeIds) {
                    schemeId = schemeId.trim();
                    if (schemeId.isEmpty()) {
                        continue;
                    }

                    FyBasicSchemeCalculateDO calculate = calculateCache.computeIfAbsent(schemeId, sid ->
                            fyBasicSchemeCalculateMapper.selectLatestBySchemeAndMonth(sid, timeCycle));
                    if (calculate == null) {
                        log.info("[syncFangyunQuantScores] 方案 {} 月份 {} 无已完成计算记录，跳过", schemeId, timeCycle);
                        continue;
                    }

                    // 7. 在该计算记录下查找该员工的明细（data_id 对应内部 assesseeCode）
                    FyBasicSchemeCalculateDetailDO detail = fyBasicSchemeCalculateDetailMapper
                            .selectByCalculateIdAndDataId(calculate.getId(), task.getAssesseeCode());
                    if (detail == null) {
                        log.info("[syncFangyunQuantScores] 方案={} 计算记录={} 未找到员工={} 的明细",
                                schemeId, calculate.getId(), task.getAssesseeCode());
                        continue;
                    }

                    // 8. 查询该明细下所有指标得分，构建 indexId -> score 映射
                    List<FyBasicSchemeCalculateIndexDO> indexScores =
                            fyBasicSchemeCalculateIndexMapper.selectByCalculateDetailId(detail.getId());
                    Map<String, java.math.BigDecimal> indexScoreMap = indexScores.stream()
                            .collect(Collectors.toMap(
                                    FyBasicSchemeCalculateIndexDO::getIndexId,
                                    FyBasicSchemeCalculateIndexDO::getIndexNormalizationScore,
                                    (a, b) -> a));

                    // 9. 获取该任务的定量指标列表
                    List<MetricSchemeItemDO> quantItems = metricSchemeItemMapper.selectList(
                            new LambdaQueryWrapper<MetricSchemeItemDO>()
                                    .eq(MetricSchemeItemDO::getSchemeId, task.getSchemeId())
                                    .eq(MetricSchemeItemDO::getMetricType, TYPE_QUANTITATIVE)
                                    .orderByAsc(MetricSchemeItemDO::getDisplayOrder));

                    if (quantItems.isEmpty()) {
                        log.info("[syncFangyunQuantScores] 内部方案 {} 无定量指标配置，跳过 taskId={}",
                                task.getSchemeId(), task.getId());
                        break;
                    }

                    // 10. 遍历每个定量指标，通过 fieldKey -> indexId 映射取得方云得分并回填
                    for (MetricSchemeItemDO item : quantItems) {
                        String fieldKey = item.getFieldKey();
                        if (fieldKey == null || fieldKey.isBlank()) {
                            log.warn("[syncFangyunQuantScores] 指标 {} 无 fieldKey，跳过", item.getCode());
                            result.setMiss(result.getMiss() + 1);
                            continue;
                        }

                        String indexId = indexFieldConfig.get(fieldKey);
                        if (indexId == null || indexId.isBlank()) {
                            log.warn("[syncFangyunQuantScores] fieldKey={} 无方云 indexId 映射，跳过", fieldKey);
                            result.setMiss(result.getMiss() + 1);
                            continue;
                        }

                        java.math.BigDecimal score = indexScoreMap.get(indexId);
                        upsertQuantScore(task.getId(), task.getSchemeId(), item, score);

                        if (score != null) {
                            result.setSuccess(result.getSuccess() + 1);
                        } else {
                            log.info("[syncFangyunQuantScores] 方云无指标 indexId={} 的得分，taskId={}", indexId, task.getId());
                            result.setMiss(result.getMiss() + 1);
                        }
                    }
                    hitAny = true;
                    break; // 找到第一个匹配的方案后不再继续
                }

                if (!hitAny) {
                    result.setSkip(result.getSkip() + 1);
                    result.getFailDetails().add(task.getAssesseeName() + "(" + task.getAssesseeCode() + "): 方云所有配置方案均未命中");
                }
            } catch (Exception ex) {
                log.error("[syncFangyunQuantScores] 回填失败 taskId={}, assesseeCode={}",
                        task.getId(), task.getAssesseeCode(), ex);
                result.setFail(result.getFail() + 1);
                result.getFailDetails().add(task.getAssesseeName() + "(" + task.getAssesseeCode() + "): " + ex.getMessage());
            }
        }

        log.info("[syncFangyunQuantScores] 完成 month={}, total={}, success={}, miss={}, skip={}, fail={}",
                scoringMonth, result.getTotal(), result.getSuccess(), result.getMiss(), result.getSkip(), result.getFail());
        return result;
    }

    @Override
    public QualitativeSyncResultVO syncQualitativeScoresToFangyun(String scoringMonth) {
        List<MonthlyScoreTaskDO> tasks = monthlyScoreTaskMapper.selectByMonth(scoringMonth)
                .stream()
                .filter(t -> STATUS_COMPLETED.equals(t.getScoringStatus()))
                .collect(Collectors.toList());

        QualitativeSyncResultVO result = new QualitativeSyncResultVO();
        result.setTotal(tasks.size());

        if (tasks.isEmpty()) {
            return result;
        }

        for (MonthlyScoreTaskDO task : tasks) {
            try {
                boolean synced = syncOneTaskQualitativeToFangyun(task);
                if (synced) {
                    result.setSuccess(result.getSuccess() + 1);
                } else {
                    result.setSkip(result.getSkip() + 1);
                }
            } catch (Exception ex) {
                log.error("批量同步定性分数到方云失败 taskId={}, assesseeCode={}", task.getId(), task.getAssesseeCode(), ex);
                result.setFail(result.getFail() + 1);
                result.getFailDetails().add(task.getAssesseeName() + "(" + task.getAssesseeCode() + "): " + ex.getMessage());
            }
        }
        return result;
    }

    /**
     * 单任务定性分数同步到方云
     * @return true=成功写入, false=跳过（用户缺少 oneId 等）
     */
    private boolean syncOneTaskQualitativeToFangyun(MonthlyScoreTaskDO task) {
        // 1. 查询被考核人用户信息
        UserDO user = userMapper.selectByUserCode(task.getAssesseeCode());
        if (user == null || user.getOneId() == null || user.getOneId().isBlank()) {
            log.warn("方云同步跳过：用户 {} ({}) 缺少 oneId", task.getAssesseeCode(), task.getAssesseeName());
            return false;
        }

        // 2. 计算评分日期（月末）
        java.time.LocalDate evaluationDate = YearMonth.parse(task.getScoringMonth()).atEndOfMonth();

        // 3. 查询该任务的全部定性评分记录
        List<TaskMetricScoreDO> qualScores = taskMetricScoreMapper.selectList(
                new LambdaQueryWrapper<TaskMetricScoreDO>()
                        .eq(TaskMetricScoreDO::getTaskId, task.getId())
                        .eq(TaskMetricScoreDO::getMetricType, TYPE_QUALITATIVE));

        // 4. 构建方云实体
        FySubjectiveScoreDO fyScore = new FySubjectiveScoreDO();
        fyScore.setOneId(user.getOneId());
        fyScore.setAccountId(user.getUserCode());
        fyScore.setEvaluationDate(evaluationDate);
        // 默认值为 0
        fyScore.setBehaviorScore(0);
        fyScore.setDeliveryQualityScore(0);
        fyScore.setInnovationContributionScore(0);
        fyScore.setMajorIssueScore(0);
        fyScore.setTeamManagementScore(0);

        for (TaskMetricScoreDO score : qualScores) {
            if (score.getFieldKey() == null || score.getScore() == null) {
                continue;
            }
            BiConsumer<FySubjectiveScoreDO, Integer> setter = FIELD_KEY_SETTER_MAP.get(score.getFieldKey());
            if (setter != null) {
                setter.accept(fyScore, score.getScore().intValue());
            } else {
                log.warn("方云同步：未知的 fieldKey={}，跳过该评分项", score.getFieldKey());
            }
        }

        // 5. Upsert: 按唯一键 (one_id, evaluation_date) 查询
        FySubjectiveScoreDO existing = fySubjectiveScoreMapper.selectByOneIdAndDate(
                user.getOneId(), evaluationDate);
        if (existing != null) {
            fyScore.setId(existing.getId());
            fySubjectiveScoreMapper.updateById(fyScore);
        } else {
            fySubjectiveScoreMapper.insert(fyScore);
        }

        log.info("方云同步成功：assesseeCode={}, oneId={}, month={}", task.getAssesseeCode(), user.getOneId(), task.getScoringMonth());
        return true;
    }

    // ==================== 私有方法 ====================

    /**
     * 构建评分详情（按分类分组）
     * @param metricTypeFilter 传 null 返回全部，传 "QUALITATIVE" 仅返回定性
     */
    private MonthlyScoreDetailVO buildScoreDetail(MonthlyScoreTaskDO task, String metricTypeFilter) {
        MetricSchemeDO scheme = metricSchemeMapper.selectById(task.getSchemeId());

        LambdaQueryWrapper<MetricSchemeItemDO> itemQuery = new LambdaQueryWrapper<MetricSchemeItemDO>()
                .eq(MetricSchemeItemDO::getSchemeId, task.getSchemeId())
                .orderByAsc(MetricSchemeItemDO::getDisplayOrder);
        if (metricTypeFilter != null) {
            itemQuery.eq(MetricSchemeItemDO::getMetricType, metricTypeFilter);
        }
        List<MetricSchemeItemDO> schemeItems = metricSchemeItemMapper.selectList(itemQuery);

        List<TaskMetricScoreDO> scoreDOS = taskMetricScoreMapper.selectByTaskId(task.getId());
        Map<String, TaskMetricScoreDO> scoreMap = scoreDOS.stream()
                .collect(Collectors.toMap(
                        s -> s.getMetricCode() + "#" + Objects.requireNonNullElse(s.getFieldKey(), ""),
                        s -> s, (a, b) -> b));

        // 按 categoryCode 分组，保持插入顺序
        LinkedHashMap<String, CategoryGroupedScoreVO> groupMap = new LinkedHashMap<>();
        for (MetricSchemeItemDO item : schemeItems) {
            CategoryGroupedScoreVO group = groupMap.computeIfAbsent(item.getCategoryCode(), k -> {
                CategoryGroupedScoreVO g = new CategoryGroupedScoreVO();
                g.setCategoryCode(item.getCategoryCode());
                g.setCategoryName(item.getCategoryName());
                g.setCategoryTotalWeight(item.getCategoryTotalWeight());
                return g;
            });

            MetricSchemeScoredItemVO vo = new MetricSchemeScoredItemVO();
            vo.setMetricCode(item.getCode());
            vo.setMetricName(item.getName());
            vo.setMetricType(item.getMetricType());
            vo.setFieldKey(item.getFieldKey());
            vo.setCategoryCode(item.getCategoryCode());
            vo.setCategoryName(item.getCategoryName());
            vo.setWeight(item.getWeight());
            vo.setDisplayOrder(item.getDisplayOrder());
            vo.setInputRangeMin(item.getInputRangeMin());
            vo.setInputRangeMax(item.getInputRangeMax());
            vo.setInputRangeStep(item.getInputRangeStep());
            vo.setAllowNull(item.getAllowNull());
            vo.setScoreStandard(item.getScoreStandard());

            String key = item.getCode() + "#" + Objects.requireNonNullElse(item.getFieldKey(), "");
            TaskMetricScoreDO scoreDO = scoreMap.get(key);
            if (scoreDO != null) {
                vo.setScore(scoreDO.getScore());
                vo.setComment(scoreDO.getComment());
                vo.setScoreSource(scoreDO.getScoreSource() != null
                        ? scoreDO.getScoreSource() : SCORE_SOURCE_MANUAL);
            }
            group.getItems().add(vo);
        }

        MonthlyScoreDetailVO detail = new MonthlyScoreDetailVO();
        detail.setTaskId(task.getId());
        detail.setAssesseeName(task.getAssesseeName());
        detail.setAssesseeCode(task.getAssesseeCode());
        detail.setScorerName(task.getScorerName());
        detail.setScoringMonth(task.getScoringMonth());
        detail.setSchemeName(scheme != null ? scheme.getSchemeName() : "");
        detail.setRoleType(task.getRoleType());
        detail.setScoringStatus(task.getScoringStatus());
        detail.setCategories(new ArrayList<>(groupMap.values()));

        // 查询被考核人所属科室（parent_code = '36' 下的部门）
        log.info("[查询科室] assesseeCode={}", task.getAssesseeCode());
        // 优先选择 department_name 不为空的记录（department_name IS NOT NULL DESC 让非空的排在前面）
        UserDO assesseeUser = userMapper.selectOne(
                new LambdaQueryWrapper<UserDO>()
                        .and(wrapper -> wrapper
                                .eq(UserDO::getUserCode, task.getAssesseeCode())
                                .or()
                                .eq(UserDO::getWorkNo, task.getAssesseeCode()))
                        .last("ORDER BY department_name IS NOT NULL DESC LIMIT 1"));
        log.info("[查询科室] 查询到用户: {}, deptId={}, departmentName={}", 
                assesseeUser != null ? assesseeUser.getUserName() : "null",
                assesseeUser != null ? assesseeUser.getDeptId() : "null",
                assesseeUser != null ? assesseeUser.getDepartmentName() : "null");
        // 只要 dept_id 不为空，就用 dept_id 去匹配科室
        if (assesseeUser != null && assesseeUser.getDeptId() != null) {
            // 用 dept_id 匹配 t_cmel_dept 的 id 字段
            DepartDO dept = deptMapper.selectById(assesseeUser.getDeptId());
            log.info("[查询科室] 查询到部门: name={}, parentCode={}",
                    dept != null ? dept.getName() : "null",
                    dept != null ? dept.getParentCode() : "null");
            // 向上查找，直到找到 parent_code = '36' 的科室
            while (dept != null) {
                log.info("[查询科室] 遍历部门: name={}, parentCode={}", dept.getName(), dept.getParentCode());
                if ("36".equals(dept.getParentCode())) {
                    detail.setDeptName(dept.getName());
                    log.info("[查询科室] 找到科室: {}", dept.getName());
                    break;
                }
                if (dept.getParentId() == null) {
                    log.info("[查询科室] parentId为null，停止查找");
                    break;
                }
                dept = deptMapper.selectById(dept.getParentId());
            }
        }

        // 查询被考核人岗位
        Map<String, String> postNameMap = batchFindPostNames(java.util.Collections.singleton(task.getAssesseeCode()));
        detail.setPostName(postNameMap.get(task.getAssesseeCode()));

        return detail;
    }

    private void upsertQuantScore(Long taskId, Long schemeId, MetricSchemeItemDO item, java.math.BigDecimal externalScore) {
        TaskMetricScoreDO existing = taskMetricScoreMapper.selectOne(
                new LambdaQueryWrapper<TaskMetricScoreDO>()
                        .eq(TaskMetricScoreDO::getTaskId, taskId)
                        .eq(TaskMetricScoreDO::getMetricCode, item.getCode())
                        .eq(TaskMetricScoreDO::getMetricType, TYPE_QUANTITATIVE)
                        .last("LIMIT 1"));
        if (existing == null) {
            existing = new TaskMetricScoreDO();
            existing.setTaskId(taskId);
            existing.setSchemeId(schemeId);
            existing.setMetricCode(item.getCode());
            existing.setFieldKey(item.getFieldKey());
            existing.setMetricType(TYPE_QUANTITATIVE);
        }
        existing.setScore(externalScore);
        existing.setScoreSource(SCORE_SOURCE_EXTERNAL_SYNC);
        existing.setComment(externalScore == null ? "外部数据未获取" : "外部同步更新");
        if (existing.getId() == null) {
            taskMetricScoreMapper.insert(existing);
        } else {
            taskMetricScoreMapper.updateById(existing);
        }
    }

    private MonthlyScoreTaskVO toTaskVO(MonthlyScoreTaskDO task) {
        MonthlyScoreTaskVO vo = new MonthlyScoreTaskVO();
        vo.setId(task.getId());
        vo.setScoringMonth(task.getScoringMonth());
        vo.setAssesseeCode(task.getAssesseeCode());
        vo.setAssesseeName(task.getAssesseeName());
        vo.setScorerCode(task.getScorerCode());
        vo.setScorerName(task.getScorerName());
        vo.setRoleType(task.getRoleType());
        vo.setScoringStatus(task.getScoringStatus());
        vo.setPushedAt(task.getPushedAt() != null
                ? task.getPushedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        vo.setCompletedAt(task.getCompletedAt() != null
                ? task.getCompletedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        return vo;
    }

    private String buildPushContent(String scoringMonth, String assesseeNames, String link) {
        return "# 月度评分任务提醒\n" +
                "> **考核月份：** " + scoringMonth + "\n" +
                "> **待评人员：** " + assesseeNames + "\n" +
                "> 请在规定时间内完成定性指标评分。\n" +
                "> [点击进入评分](" + link + ")";
    }

    private void savePushLog(String scoringMonth, MetricTaskPushResultVO result) {
        MetricTaskPushLogDO logDO = new MetricTaskPushLogDO();
        logDO.setTaskId(0L);
        logDO.setPeriod(scoringMonth);
        logDO.setOperator("monthly-initiate");
        logDO.setTriggerTime(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        logDO.setTotalCount(result.getTotal());
        logDO.setSuccessCount(result.getSuccess());
        logDO.setFailCount(result.getFail());
        logDO.setFailDetails(String.join(" | ", result.getFailDetails()));
        metricTaskPushLogMapper.insert(logDO);
    }

    private Map<String, String> getPushPlanConfigMap() {
        return enumDictMapper.selectList(new LambdaQueryWrapper<EnumDictDO>()
                        .eq(EnumDictDO::getDictType, DICT_TYPE_PUSH_PLAN)
                        .eq(EnumDictDO::getDeleted, 0))
                .stream()
                .collect(Collectors.toMap(EnumDictDO::getDictCode, EnumDictDO::getDictValue, (a, b) -> b));
    }
}
