package com.rosino.cm.effi.layer.service.heima.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rosino.cm.effi.layer.client.devops.DevOpsClientService;
import com.rosino.cm.effi.layer.common.constants.ReportTemplateConstants;
import com.rosino.cm.effi.layer.common.vo.heima.HMReportRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.LeaderReportDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAMailDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAProcessNodeDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OARecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OATripDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserReportCacheDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.LeaderReportMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAApplyMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAMailMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAProcessNodeMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OARecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OATripMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.UserMonthProjectMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.UserReportCacheMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.DeptMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.PostMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.heima.HeimaDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.pqc.legacy.math.linearalgebra.IntUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 黑马数据服务实现
 * 已移除 HMDataRespVO 中转层，直接支持 UserReportCacheDO -> HMReportRespVO 的映射
 *
 * @author yangxin
 * @since 2025-12-19
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class HeimaDataServiceImpl implements HeimaDataService {

    // ==================== 常量 ====================
    private static final String AVATAR_URL_PREFIX = "https://mzy-outernet-stg.rosino.com/out/file/biz-mit-stg1/public/heimaavatar/";
    private static final String AVATAR_URL_SUFFIX = ".jpg";
    private static final String SYSTEM_UPTIME_HOURS = "8760";
    private static final String DEFAULT_SURPASS_RATE = "60";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== 依赖注入 ===================
    @Autowired
    private DevOpsClientService devOpsClientService;

    private final UserMapper userMapper;
    private final DeptMapper deptMapper;
    private final PostMapper postMapper;
    private final OARecordMapper oaRecordMapper;
    private final OAMailMapper oaMailMapper;
    private final OAProcessNodeMapper oaProcessNodeMapper;
    private final OAApplyMapper oaApplyMapper;
    private final OATripMapper oaTripMapper;
    private final UserReportCacheMapper userReportCacheMapper;
    private final UserMonthProjectMapper userMonthProjectMapper;
    private final LeaderReportMapper leaderReportMapper;

    // ==================== 缓存 ====================
    private static volatile Map<String, List<BigDecimal>> rankingDataMap = new HashMap<>(); // MetricName -> Sorted Values
    private static final Object RANK_LOCK = new Object();
    private static volatile List<BigDecimal> cachedGlobalAvgTimes = null;
    private static final Object GLOBAL_AVG_LOCK = new Object();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HMReportRespVO getReportData(String oneId) {
        if (StrUtil.isBlank(oneId)) {
            return null;
        }

        // 1. 获取/计算缓存数据 (Cache-on-Read 模式)
        UserReportCacheDO cache = getCacheData(oneId);
        if (cache == null) return null;

        String role = cache.getRole();
        HMReportRespVO reportVO = new HMReportRespVO();
        reportVO.setRoleName(role);

        // 2. 将实体直接映射为 ReportValues
        HMReportRespVO.ReportValues values = mapCacheToValues(cache);
        reportVO.setValues(values);

        // 3. 准备占位符映射表并在模板中渲染页面
        // 直接使用 DO 实体获取占位符，避免 VO 字段不对齐导致的问题
        Map<String, Object> placeholders = buildPlaceholderMap(cache, values);
        reportVO.setPages(renderPages(role, placeholders));

        return reportVO;
    }

    @Override
    public LeaderReportDO getLeaderReport(String oneId) {
        if (StrUtil.isBlank(oneId)) return null;
        return leaderReportMapper.selectOne(new LambdaQueryWrapper<LeaderReportDO>().eq(LeaderReportDO::getOneId, oneId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateLeaderReport(LeaderReportDO leaderReport) {
        if (leaderReport == null || StrUtil.isBlank(leaderReport.getOneId())) {
            throw new RuntimeException("OneID 不能为空");
        }

        LeaderReportDO existing = leaderReportMapper.selectOne(new LambdaQueryWrapper<LeaderReportDO>()
                .eq(LeaderReportDO::getOneId, leaderReport.getOneId()));

        if (existing != null) {
            // 更新：合并非空字段
            cn.hutool.core.bean.BeanUtil.copyProperties(leaderReport, existing,
                    cn.hutool.core.bean.copier.CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
            leaderReportMapper.updateById(existing);
        } else {
            // 插入
            leaderReportMapper.insert(leaderReport);
        }
    }

    /**
     * 获取数据实体 (Cache-on-Read)
     */
    private UserReportCacheDO getCacheData(String oneId) {
        UserReportCacheDO cached = userReportCacheMapper.selectByOneId(oneId);
        if (cached != null && Boolean.TRUE.equals(cached.getReportGenerated())) {
            log.info("[Report] Cache HIT for oneId: {}", oneId);
            return cached;
        }

        log.info("[Report] Cache MISS for oneId: {}, computing...", oneId);
        return computeAndPersistCache(oneId, cached);
    }

    @Transactional(rollbackFor = Exception.class)
    public int initReportCache() {
        log.info("[Init] Starting report cache initialization for all users...");
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>().isNotNull(UserDO::getOneId));
        if (CollectionUtil.isEmpty(allUsers)) return 0;

        int processed = 0;
        for (UserDO user : allUsers) {
            String oneId = user.getOneId();
            if (user.getStatus() != null && user.getStatus() != 0) {
                // 如果不是在职状态，清理掉可能存在的缓存，不进行计算
                userReportCacheMapper.delete(new LambdaQueryWrapper<UserReportCacheDO>().eq(UserReportCacheDO::getOneId, oneId));
                continue;
            }
            computeAndPersistCache(oneId, null);
            processed++;
        }

        // 清理本地排名缓存，触发下次重新计算
        rankingDataMap.clear();
        cachedGlobalAvgTimes = null;

        log.info("[Init] Initialization finished. Total persistent: {}", processed);
        return processed;
    }

    /**
     * 填充基础资料
     */
    private void populateBaseProfile(UserReportCacheDO cache, UserDO user) {
        cache.setFullName(user.getUserName());
        cache.setName(formatName(user.getUserName()));
        cache.setGender(user.getSex() == 1 ? "男" : (user.getSex() == 2 ? "女" : String.valueOf(user.getSex())));

        DepartDO dept = deptMapper.selectById(user.getDeptId());
        if (dept != null) {
            cache.setDeptName(dept.getFullName());
            if (StrUtil.isNotBlank(user.getTags())) {
                cache.setRole(user.getTags());
            } else {
                cache.setRole(dept.getGroupName());
            }
        }


        if (StrUtil.isNotBlank(user.getPostIds())) {
            String firstPostId = user.getPostIds().split(",")[0];
            if (NumberUtil.isNumber(firstPostId)) {
                PostDO post = postMapper.selectById(Long.valueOf(firstPostId));
                if (post != null) cache.setPostName(post.getName());
            }
        }
        if (cache.getRole() != null && cache.getRole().equals("信息部")) {
            // DevOpsUserDO userByUserName = devOpsUserMapper.getUserByUserName(user.getUserCode());
            if (StrUtil.isNotBlank(cache.getDevopsId())) {
                String result = devOpsClientService.getProgramListByMemberId(String.valueOf(cache.getDevopsId()));
                ObjectMapper objectMapper = new ObjectMapper();
                try {
                    JsonNode rootNode = objectMapper.readTree(result);
                    JsonNode idNode = rootNode.get("total_count");
                    if (idNode != null && !idNode.isNull()) {
                        cache.setDevopsSystemCount(idNode.asInt());
                    }
                } catch (Exception e) {
                    log.error("解析JSON失败", e);
                }
            }
        }


    }

    /**
     * 填充 AI 随机寄语与人设
     */
    private void populateAiFields(UserReportCacheDO cache) {
        // P7 寄语
        int groupIndex = ThreadLocalRandom.current().nextInt(ReportTemplateConstants.WISH_GROUPS.size());
        cache.setRandomWish(String.join("\n", ReportTemplateConstants.WISH_GROUPS.get(groupIndex)));

        // P8 人设
        String role = cache.getRole();
        List<ReportTemplateConstants.Persona> personas = ReportTemplateConstants.ROLE_PERSONAS.get(role);
        if (personas == null || personas.isEmpty()) {
            personas = ReportTemplateConstants.ROLE_PERSONAS.get("后台");
        }
        ReportTemplateConstants.Persona selected = personas.get(ThreadLocalRandom.current().nextInt(personas.size()));
        cache.setP8Keyword(selected.getKeyword());
        cache.setP8Honor(selected.getHonors());
        cache.setP8Wish(selected.getWish());
    }

    /**
     * 执行全量计算并持久化到缓存表
     */
    private UserReportCacheDO computeAndPersistCache(String oneId, UserReportCacheDO cache) {
        if (cache == null) {
            cache = userReportCacheMapper.selectByOneId(oneId);
            if (cache == null) {
                cache = new UserReportCacheDO();
                cache.setOneId(oneId);
            }
        }

        UserDO user = userMapper.selectOne(new LambdaQueryWrapper<UserDO>().eq(UserDO::getOneId, oneId));
        if (user == null) return cache;

        // 1. 同步各类源表数据到缓存实体
        populateBaseProfile(cache, user);

        // OA 核心指标
        List<OATripDO> tripList = oaTripMapper.selectList(new LambdaQueryWrapper<OATripDO>().eq(OATripDO::getOneId, oneId));
        enrichOAMetricsToCache(oneId, cache, user, tripList);
        // 出差足迹
        enrichTravelFootprintToCache(cache, tripList);
        // 考勤峰值
        enrichPeakMonthToCache(oneId, cache);
        // 审批排名
        enrichGlobalRankingToCache(cache);

        // 邮件数据
        OAMailDO oaMail = oaMailMapper.selectOne(new LambdaQueryWrapper<OAMailDO>().eq(OAMailDO::getOneId, oneId));
        if (oaMail != null) {
            if (StrUtil.isNotBlank(oaMail.getTotalSendMailNum())) {
                cache.setEmailCount(Integer.parseInt(oaMail.getTotalSendMailNum()));
            }
            if (oaMail.getLatestSendTime() != null) {
                cache.setLatestEmailTime(oaMail.getLatestSendTime());
            }
        }

        // P7/P8 若为空则生成
        if (StrUtil.isBlank(cache.getRandomWish())) {
            populateAiFields(cache);
        }

        cache.setReportGenerated(true);

        // 执行持久化
        if (cache.getId() == null) {
            userReportCacheMapper.insert(cache);
        } else {
            userReportCacheMapper.updateById(cache);
        }
        return cache;
    }

    private void enrichOAMetricsToCache(String oneId, UserReportCacheDO cache, UserDO user, List<OATripDO> tripList) {
        OARecordDO earlyRecord = oaRecordMapper.selectEarliestDailyClockInTimeInYear(oneId);
        OARecordDO latestRecord = oaRecordMapper.selectLatestDaily(oneId);
        if (latestRecord == null) latestRecord = oaRecordMapper.selectLatestDaily1(oneId);
        int clockCount = oaRecordMapper.selectClockInCountInTimeRange(oneId);
        int overtimeCount = oaRecordMapper.selectOvertimeCount(oneId);

        Long oaProcessCount = oaProcessNodeMapper.selectCount(new LambdaQueryWrapper<OAProcessNodeDO>().eq(OAProcessNodeDO::getOneId, oneId));
        BigDecimal averageApprovalTime = oaProcessNodeMapper.selectAverageApprovalTimeByOneId(oneId);
        Long oaApplyCount = oaProcessNodeMapper.selectCount(
                new LambdaQueryWrapper<OAProcessNodeDO>()
                        .eq(OAProcessNodeDO::getOneId, oneId)
                        .eq(OAProcessNodeDO::getOperateType, "提交"));
        Integer oaTripCount = oaTripMapper.selectDistinctProcessInstanceCount(oneId);

        if (user.getJoinGroupDate() != null) {
            cache.setEntryDate(user.getJoinGroupDate());
            cache.setEntryDays((int) ChronoUnit.DAYS.between(user.getJoinGroupDate(), LocalDate.now()));
        } else if (user.getJoinDate() != null) {
            cache.setEntryDate(user.getJoinDate());
            cache.setEntryDays((int) ChronoUnit.DAYS.between(user.getJoinDate(), LocalDate.now()));
        }

        if (earlyRecord != null && earlyRecord.getClockInTime() != null) {
            cache.setOaEarliestClockTime(earlyRecord.getClockInTime().format(DATE_TIME_FORMATTER));
        }
        if (latestRecord != null && latestRecord.getClockOutTime() != null) {
            cache.setOaLatestClockTime(latestRecord.getClockOutTime());
        }
        cache.setClockDays(clockCount);
        cache.setOaOverTimeCount(overtimeCount);
        //cache.setTravelCount(oaTripCount);
        cache.setOaProcessCount(oaProcessCount.intValue());
        cache.setOaApplyCount(oaApplyCount.intValue());
        cache.setOaAvgApprovalTime(averageApprovalTime != null ? averageApprovalTime.toString() : "0");

        // 汇总全系统审批数 (OA节点 + 业务系统)
        int totalApprove = oaProcessCount.intValue()
                + (cache.getXwApprovalCount() != null ? cache.getXwApprovalCount() : 0)
                + (cache.getElApprovalCount() != null ? cache.getElApprovalCount() : 0);
        cache.setApprovalProcessNum(totalApprove);

        // 里程计算 (使用传入的 tripList)
        double distance = 0.0;
        if (CollectionUtil.isNotEmpty(tripList)) {
            for (OATripDO trip : tripList) {
                if (trip.getDistance() != null) {
                    distance += trip.getDistance();
                }
            }
        }
        cache.setTravelMileage(BigDecimal.valueOf(distance));
    }

    private void enrichTravelFootprintToCache(UserReportCacheDO cache, List<OATripDO> trips) {
        Set<String> cities = new HashSet<>();
        Map<String, Integer> citiesCount = new HashMap<>();

        if (CollectionUtil.isNotEmpty(trips)) {
            for (OATripDO trip : trips) {
                addCityCount(trip.getDeparture(), cities, citiesCount);
                addCityCount(trip.getDestination(), cities, citiesCount);
            }
        }
        cache.setTravelCityCount(cities.size());
        Map<String, List<OATripDO>> collect = trips.stream().collect(Collectors.groupingBy(OATripDO::getTripStartDate));
        if (cache.getTravelCount() == null || cache.getTravelCount() == 0) {
            cache.setTravelCount(collect.size());
        }
        // 按出差次数降序排序，只取前3个城市
        String top3Cities = citiesCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.joining("、"));
        cache.setTravelAreaList(top3Cities);
        cache.setTravelMostCity(StrUtil.isNotBlank(top3Cities) ? top3Cities.split("、")[0] : "");
    }

    private void addCityCount(String city, Set<String> cities, Map<String, Integer> citiesCount) {
        if (StrUtil.isBlank(city)) return;
        cities.add(city);
        citiesCount.put(city, citiesCount.getOrDefault(city, 0) + 1);
    }

    private void enrichPeakMonthToCache(String oneId, UserReportCacheDO cache) {
        List<OAProcessNodeDO> applies = oaProcessNodeMapper.selectList(
                new LambdaQueryWrapper<OAProcessNodeDO>()
                        .eq(OAProcessNodeDO::getOneId, oneId)
                        .eq(OAProcessNodeDO::getOperateType, "提交"));
        if (CollectionUtil.isNotEmpty(applies)) {
            Map<String, Long> monthCounts = applies.stream()
                    .collect(Collectors.groupingBy(a -> DateUtil.format(a.getOperateTime(), "M"), Collectors.counting()));
            Map.Entry<String, Long> peak = monthCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue()).orElse(null);
            if (peak != null) {
                cache.setOaPeakApprovalMonth(peak.getKey());
                cache.setOaPeakApprovalCount(peak.getValue().intValue());
            }
        }
        List<OAProcessNodeDO> oaProcessNodeDOList = oaProcessNodeMapper.selectList(
                new LambdaQueryWrapper<OAProcessNodeDO>()
                        .eq(OAProcessNodeDO::getOneId, oneId));
        if (CollectionUtil.isNotEmpty(oaProcessNodeDOList)) {
            Map<String, Long> monthCounts = oaProcessNodeDOList.stream()
                    .collect(Collectors.groupingBy(a -> DateUtil.format(a.getOperateTime(), "M"), Collectors.counting()));
            Map.Entry<String, Long> peak = monthCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue()).orElse(null);
            if (peak != null) {
                cache.setApprovalPeakContractMonth(peak.getKey());
                cache.setApprovalPeakContractNum(peak.getValue().intValue());
            }
        }
    }

    private void enrichGlobalRankingToCache(UserReportCacheDO cache) {
        // 现有的审批时效排名保持逻辑不变，用于经营班子
        String avgTimeStr = cache.getOaAvgApprovalTime();
        if (StrUtil.isBlank(avgTimeStr) || "0".equals(avgTimeStr)) {
            cache.setOaSurpassRate(DEFAULT_SURPASS_RATE);
            return;
        }

        BigDecimal userAvg = new BigDecimal(avgTimeStr);
        if (cachedGlobalAvgTimes == null) {
            synchronized (GLOBAL_AVG_LOCK) {
                if (cachedGlobalAvgTimes == null) {
                    cachedGlobalAvgTimes = oaProcessNodeMapper.selectAllUserAverageApprovalTimes();
                }
            }
        }

        long betterCount = cachedGlobalAvgTimes.stream().filter(t -> t != null && t.compareTo(userAvg) > 0).count();
        double rate = (double) betterCount / Math.max(1, cachedGlobalAvgTimes.size()) * 100;
        cache.setOaSurpassRate(String.format("%.1f", rate));
    }

    /**
     * 计算某项指标的排名与超越率文案
     *
     * @param metricName     缓存Key
     * @param userValue      当前用户值
     * @param defaultWording 超越率未达标时的兜底文案
     * @param isBetterHigher 是否数值越大越好 (通常是)
     */
    private String getSurpassWordingByRank(String metricName, BigDecimal userValue, String defaultWording, boolean isBetterHigher) {
        if (userValue == null || userValue.compareTo(BigDecimal.ZERO) <= 0) {
            return defaultWording;
        }

        List<BigDecimal> allValues = getOrUpdateRankingCache(metricName);
        if (CollectionUtil.isEmpty(allValues)) return defaultWording;

        // 1. 查找排名 (Best Rank: 相同值并列第一名)
        int rank = 1;
        for (BigDecimal val : allValues) {
            if (isBetterHigher) {
                if (val.compareTo(userValue) > 0) rank++;
                else break;
            } else {
                if (val.compareTo(userValue) < 0) rank++;
                else break;
            }
        }

        // 2. 计算超越率 = (总数 - 排名) / 总数
        int total = allValues.size();
        double rate = (double) (total - rank) / total * 100;

        // 如果超过 60%，展示具体百分数，否则展示默认语
        if (rate > 60.0) {
            return "超越了 " + String.format("%.2f", rate) + "% 的公司员工";
        }
        return defaultWording;
    }

    private List<BigDecimal> getOrUpdateRankingCache(String metricName) {
        if (!rankingDataMap.containsKey(metricName)) {
            synchronized (RANK_LOCK) {
                if (!rankingDataMap.containsKey(metricName)) {
                    List<UserReportCacheDO> all = userReportCacheMapper.selectList(null);
                    Map<String, List<BigDecimal>> tempMap = new HashMap<>();

                    extractMetric(tempMap, "qywxMsgNum", all, c -> c.getQywxMsgNum() != null ? BigDecimal.valueOf(c.getQywxMsgNum()) : BigDecimal.ZERO);
                    extractMetric(tempMap, "travelCityCount", all, c -> c.getTravelCityCount() != null ? BigDecimal.valueOf(c.getTravelCityCount()) : BigDecimal.ZERO);
                    extractMetric(tempMap, "totalApproval", all, c -> BigDecimal.valueOf(
                            (c.getOaProcessCount() != null ? c.getOaProcessCount() : 0) +
                                    (c.getXwApprovalCount() != null ? c.getXwApprovalCount() : 0) +
                                    (c.getElApprovalCount() != null ? c.getElApprovalCount() : 0)));
                    extractMetric(tempMap, "peakCount", all, c -> c.getOaPeakApprovalCount() != null ? BigDecimal.valueOf(c.getOaPeakApprovalCount()) : BigDecimal.ZERO);
                    extractMetric(tempMap, "emailCount", all, c -> c.getEmailCount() != null ? BigDecimal.valueOf(c.getEmailCount()) : BigDecimal.ZERO);

                    rankingDataMap.putAll(tempMap);
                }
            }
        }
        return rankingDataMap.get(metricName);
    }

    private void extractMetric(Map<String, List<BigDecimal>> map, String key, List<UserReportCacheDO> all, java.util.function.Function<UserReportCacheDO, BigDecimal> extractor) {
        List<BigDecimal> list = all.stream().map(extractor).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        map.put(key, list);
    }

    /**
     * 将 Cache DO 映射为 ReportValues VO
     */
    private HMReportRespVO.ReportValues mapCacheToValues(UserReportCacheDO c) {
        HMReportRespVO.ReportValues v = new HMReportRespVO.ReportValues();
        v.setOneId(c.getOneId());
        v.setFullName(c.getFullName());
        v.setGender(c.getGender());
        v.setRole(c.getRole());
        v.setName(c.getName());
        v.setEntryDate(c.getEntryDate() != null ? c.getEntryDate().toString() : "");
        v.setEntryDays(c.getEntryDays());
        v.setClockDays(c.getClockDays());

        // --- 企微与协作 ---
        v.setInteractNum(String.valueOf(c.getQywxChatNum()));
        v.setMsgNum(String.valueOf(c.getQywxMsgNum() != null ? c.getQywxMsgNum() : 0));
        v.setGroupNum(String.valueOf(c.getQywxGroupNum() != null ? c.getQywxGroupNum() : 0));

        // --- 流程与系统 ---
        int totalOa = (c.getOaProcessCount() != null ? c.getOaProcessCount() : 0) + (c.getOaApplyCount() != null ? c.getOaApplyCount() : 0);
        int bisCount = (c.getXwApprovalCount() != null ? c.getXwApprovalCount() : 0) + (c.getElApprovalCount() != null ? c.getElApprovalCount() : 0);
        int grandTotalApprove = totalOa + bisCount;

        v.setOaNum(String.valueOf(grandTotalApprove));
        v.setProcessNum(String.valueOf(grandTotalApprove));
        v.setBisNum(String.valueOf(bisCount));
        v.setLoginCount(c.getOaLoginCount());

        // --- P4 奋斗时刻极值 (合并所有系统的反馈) ---
        // 凌晨 0:00-6:00 视为前一天加班延续，在比较时加24小时
        String[] actions = {"您刚打卡下班", "您还在发送邮件", "您还在提交流程", "您还在进行系统审批", "您还在进行系统审批", "您还在处理工作消息"};
        Object[] rawTimes = {c.getOaLatestClockTime(), c.getLatestEmailTime(), c.getApprovalLatestTime(), c.getElApprovalLatestTime(), c.getXwApprovalLatestTime(), c.getQywxLatestSendTime()};
        int latestIdx = -1;
        DateTime latestNode = null;
        int latestCompareMinutes = -1; // 用于比较的"等效分钟数"

        for (int i = 0; i < rawTimes.length; i++) {
            if (rawTimes[i] == null) continue;
            DateTime dt = null;
            if (rawTimes[i] instanceof String && StrUtil.isNotBlank((String) rawTimes[i])) {
                dt = DateUtil.parse((String) rawTimes[i]);
            } else if (rawTimes[i] instanceof LocalDateTime) {
                dt = DateUtil.date((LocalDateTime) rawTimes[i]);
            }

            if (dt != null) {
                // 计算"等效分钟数"：0:00-6:00 加 24*60 分钟，使其在比较时大于 22:00 等晚间时间
                int hour = dt.hour(true);
                int minute = dt.minute();
                int compareMinutes = hour * 60 + minute;
                if (hour < 6) {
                    compareMinutes += 24 * 60; // 凌晨视为前一天的延续
                }

                if (latestCompareMinutes < 0 || compareMinutes > latestCompareMinutes) {
                    latestCompareMinutes = compareMinutes;
                    latestNode = dt;
                    latestIdx = i;
                }
            }
        }
        if (latestIdx != -1) {
            v.setLatestDate(DateUtil.format(latestNode, "M月d日"));
            v.setLatestTime(DateUtil.format(latestNode, "H:mm"));
            v.setLatestActionName(actions[latestIdx]);
        }
        if (c.getOaLoginCount() != null && c.getOaLoginCount() > 99) {
            v.setLoginCountName("登录业务系统" + c.getOaLoginCount() + "次\n");
        } else {
            v.setLoginCountName("");
        }

        // --- 足迹 ---
        v.setTravelNum(String.valueOf(c.getTravelCount()));
        v.setCityCount(c.getTravelCityCount());
        v.setAreaList(c.getTravelAreaList());
        v.setTravelMileage(c.getTravelMileage() != null ? c.getTravelMileage().setScale(0, BigDecimal.ROUND_HALF_UP).toString() : "0");

        // --- 高光 (P5 Peak Month 兜底) ---
        if ("前台".equals(c.getRole())) {
            if (c.getElPeakApprovalCount() != null && c.getElPeakApprovalCount() > 0) {
                v.setPeakMonth(c.getElPeakApprovalMonth());
                v.setPeakCount(String.valueOf(c.getElPeakApprovalCount() != null ? c.getElPeakApprovalCount() : 0));
            } else if (c.getXwApprovalCount() != null && c.getXwApprovalCount() > 0) {
                v.setPeakMonth(c.getXwPeakApprovalMonth());
                v.setPeakCount(String.valueOf(c.getXwApprovalCount() != null ? c.getXwApprovalCount() : 0));
            } else {
                v.setPeakMonth(c.getOaPeakApprovalMonth());
                v.setPeakCount(String.valueOf(c.getOaPeakApprovalCount() != null ? c.getOaPeakApprovalCount() : 0));
            }

        } else {
            v.setPeakMonth(c.getApprovalPeakContractMonth());
            v.setPeakCount(String.valueOf(c.getApprovalPeakContractNum() != null ? c.getApprovalPeakContractNum() : 0));
        }

        // --- 排名文案 (Service运行时注入) ---
        int totalApproval = Convert.toInt(v.getOaNum(), 0);
        v.setProcessNum(String.valueOf(totalApproval));

        String p2Default = "消息再多也能游刃有余";
        v.setSurpassMsg(getSurpassWordingByRank("qywxMsgNum", BigDecimal.valueOf(c.getQywxMsgNum() != null ? c.getQywxMsgNum() : 0), p2Default, true));
        v.setSurpassTravel(getSurpassWordingByRank("travelCityCount", BigDecimal.valueOf(c.getTravelCityCount() != null ? c.getTravelCityCount() : 0), "行程匆匆，步履不忙", true));
        v.setSurpassApproval(getSurpassWordingByRank("totalApproval", BigDecimal.valueOf(totalApproval), "流程累累，审阅有序", true));
        v.setSurpassPeak(getSurpassWordingByRank("peakCount", BigDecimal.valueOf(Convert.toInt(v.getPeakCount(), 0)), "", true));

        v.setAvgTime(c.getOaAvgApprovalTime());
        v.setSurpassRate(c.getOaSurpassRate());
        v.setRandomWish(c.getRandomWish());
        v.setP8Keyword(c.getP8Keyword());
        v.setP8Honor(c.getP8Honor());
        v.setP8Wish(c.getP8Wish());

        return v;
    }

    private boolean isLater(String t1, String t2) {
        if (StrUtil.isBlank(t1)) return false;
        if (StrUtil.isBlank(t2)) return true;
        return DateUtil.parse(t1).isAfter(DateUtil.parse(t2));
    }

    private List<HMReportRespVO.PageBlock> renderPages(String role, Map<String, Object> placeholders) {
        Map<String, ReportTemplateConstants.PageTemplate> templates = ReportTemplateConstants.ROLE_TEMPLATES.get(role);
        if (templates == null) templates = ReportTemplateConstants.ROLE_TEMPLATES.get("后台");

        List<HMReportRespVO.PageBlock> pages = new ArrayList<>();
        // 所有角色统一页面顺序
        String[] pageIds = {"START", "INDEX", "P1", "P2", "P3", "P4", "P5", "P6", "P7", "P8"};
        // 注意：Excel 提到前台 P3 是足迹，P4 是深夜。
        // 目前 ReportTemplateConstants 中前台 P3 已经是足迹，P4 是奋斗，P5 是投入。
        // 所以在这里直接按 PageId 渲染即可。
        for (String id : pageIds) {
            ReportTemplateConstants.PageTemplate tpl = templates.get(id);
            if (tpl == null) continue;

            HMReportRespVO.PageBlock block = new HMReportRespVO.PageBlock();
            block.setPageId(id);
            block.setTitle(tpl.getTitle());
            block.setSubTitle(tpl.getSubTitle());
            block.setContent(renderString(tpl.getContent(), placeholders));
            //额外处理信息部推动了0次版本更新替换为空逻辑
            if (StringUtils.equals("信息部", role) && StringUtils.equals("P4", id)) {
                block.setContent(renderString(tpl.getContent(), placeholders).replace("，您参与建设 0 个核心项目", "").replace("，推动了 0 次版本更新", ""));
            }
            block.setAnnotation(renderString(tpl.getAnnotation(), placeholders));
            block.setGoldenSentence(renderString(tpl.getGoldenSentence(), placeholders));
            block.setHighlight(renderString(tpl.getHighlight(), placeholders));
            block.setFooter(renderString(tpl.getFooter(), placeholders));
            block.setTags(tpl.getTags());
            pages.add(block);
        }
        return pages;
    }

    private Map<String, Object> buildPlaceholderMap(UserReportCacheDO c, HMReportRespVO.ReportValues v) {
        String role = c.getRole();
        int bisCount = Convert.toInt(v.getBisNum(), 0);
        int emailCount = c.getEmailCount() != null ? c.getEmailCount() : 0;
        int oaNum = Convert.toInt(v.getOaNum(), 0);

        // --- P3 组合文案逻辑 ---
        String p3Content = "";
        String p3GoldenSentence = "";
        if ("前台".equals(role) && c.getTravelCount() != null && c.getTravelCount() > 0) {
            // 前台且有出差
            int cityCount = c.getTravelCityCount() != null ? c.getTravelCityCount() : 0;
            String areas = c.getTravelAreaList();
            if (cityCount > 3 && StrUtil.isNotBlank(areas)) {
                areas += "...";
            }
            p3Content = StrUtil.format("这一年，您在OA提交出差申请{}次，累计出行{}公里\n在{}个城市留下了足迹，{}\n{}",
                    c.getTravelCount(), v.getTravelMileage(), cityCount, v.getSurpassTravel(), areas);
            if (StringUtils.isBlank(v.getTravelMileage()) || StringUtils.equals("0",v.getTravelMileage())  || 0 == cityCount) {
                p3Content = StrUtil.format("这一年，您共出差了{}次\n{}\n{}",
                        c.getTravelCount(), v.getSurpassTravel(), areas);
            }
            p3GoldenSentence = "用脚步丈量祖国大地，用拼搏构建业务版图";
        } else {
            // 中后台 或 前台且无出差
            List<String> parts = new ArrayList<>();
            if (oaNum > 0) parts.add(StrUtil.format("您共处理了{}个OA流程", oaNum));
            if (emailCount > 100) parts.add(StrUtil.format("发送了{}封邮件", emailCount));
            if (bisCount > 0) parts.add(StrUtil.format("审批了{}个业务系统流程", bisCount));
            if (parts.size() > 0){
                p3Content = "这一年，" + String.join("，", parts) + "，" + v.getSurpassApproval();
            }else{
                p3Content = "这一年，" +  v.getSurpassApproval();
            }

            p3GoldenSentence = "耐心又专业，始终如一";
        }

        // --- P5 高光文案逻辑 ---
        String p5Content = "";
        int peakCount = Convert.toInt(v.getPeakCount(), 0);
        int loginCount = Convert.toInt(v.getLoginCount(), 0);
        if (loginCount > 50) {
            p5Content = "您登录了系统" + loginCount + "次";
        }
        if (peakCount > 0) {
            String actName = "前台".equals(role) ? "发起了" : "处理了";
            String actUnit = "前台".equals(role) ? "个申请" : "个流程审批";
            String peakSurpass = v.getSurpassPeak();
            if (StrUtil.isBlank(peakSurpass)) {
                peakSurpass = "前台".equals(role) ? "业绩增长势如破竹" : "处理效率领跑全场";
            }
            if (StrUtil.isNotBlank(p5Content)) {
                p5Content = p5Content + "\n" + StrUtil.format("{}月是您最忙的时候，您共{}{}{}，{}",
                        v.getPeakMonth(), actName, peakCount, actUnit, peakSurpass);
            } else {
                p5Content = StrUtil.format("{}月是您最忙的时候，您共{}{}{}，{}",
                        v.getPeakMonth(), actName, peakCount, actUnit, peakSurpass);
            }

        } else {
            p5Content = "有您的陪伴，让业务进展井然有序";
        }
        String p5GoldenSentence = "前台".equals(role) ? "涓流成海，厚积薄发" : "事事有条理，万象分明在掌中";

        String p4TimeStr = StrUtil.format("{} {}", v.getLatestDate(), v.getLatestTime()).trim();

        // 构建通用占位符映射表 (所有角色共享)
        // 统一姓名处理：2个字取全名，3个字以上取最后2个字
        String rawName = c.getFullName();
        String displayName = c.getName();
        // 统一日期格式：YYYY年MM月DD日
        String formattedEntryDate = c.getEntryDate() != null ? c.getEntryDate().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")) : "";

        // P8 指标文案预渲染 (需要在 commonMaps 构建前准备好基础数据)
        String p8MetricsTemplate = ReportTemplateConstants.P8_METRIC_TEMPLATES.getOrDefault(role, ReportTemplateConstants.P8_METRIC_TEMPLATES.get("后台"));
        // 用于 P8 渲染的临时占位符
        Map<String, Object> p8TempMap = MapUtil.<String, Object>builder()
                .put("interactNum", c.getQywxChatNum() != null ? c.getQywxChatNum() : 0)
                .put("groupNum", c.getQywxGroupNum() != null ? c.getQywxGroupNum() : 0)
                .put("msgNum", c.getQywxMsgNum() != null ? c.getQywxMsgNum() : 0)
                .put("oaNum", v.getOaNum())
                .put("bisPart", bisCount > 0 ? "，审批了" + bisCount + "个业务系统流程" : "")
                .put("peakMonth", v.getPeakMonth())
                .put("peakCount", peakCount)
                .put("loginCount", c.getOaLoginCount() != null ? c.getOaLoginCount() : 0)
                .put("travelCount", c.getTravelCount() != null ? c.getTravelCount() : 0)
                .put("travelMileage", v.getTravelMileage())
                .put("travelCityCount", c.getTravelCityCount() != null ? c.getTravelCityCount() : 0)
                .put("latestDate", v.getLatestDate())
                .put("latestActionName", v.getLatestActionName())
                .put("loginCountName", v.getLoginCountName())
                .put("systemNum", c.getDevopsSystemCount() != null ? c.getDevopsSystemCount() : 0)
                .put("iterationNum", c.getDevopsIterationCount() != null ? c.getDevopsIterationCount() : 0)
                .build();
        String p8Metrics = renderString(p8MetricsTemplate, p8TempMap);

        Map<String, Object> commonMaps = MapUtil.<String, Object>builder()
                .put("name", displayName)
                .put("entryDate", formattedEntryDate)
                .put("entryDays", c.getEntryDays())
                .put("clockDays", c.getClockDays())
                .put("interactNum", c.getQywxChatNum())
                .put("msgNum", v.getMsgNum())
                .put("groupNum", v.getGroupNum())
                .put("oaNum", v.getOaNum())
                .put("emailCount", emailCount)
                .put("bisNum", bisCount)
                .put("bisPart", bisCount > 0 ? "，审批了" + bisCount + "个业务系统流程" : "")
                .put("p3Content", p3Content)
                .put("p3GoldenSentence", p3GoldenSentence)
                .put("p4Time", p4TimeStr)
                .put("p4Action", v.getLatestActionName())
                .put("p5Content", p5Content)
                .put("p5GoldenSentence", p5GoldenSentence)
                .put("loginCount", c.getOaLoginCount() != null ? c.getOaLoginCount() : 0)
                .put("peakMonth", v.getPeakMonth())
                .put("peakCount", peakCount)
                .put("surpassRate", c.getOaSurpassRate())
                .put("surpassMsg", v.getSurpassMsg())
                .put("surpassTravel", v.getSurpassTravel())
                .put("surpassApproval", v.getSurpassApproval())
                .put("surpassPeak", v.getSurpassPeak())
                .put("randomWish", c.getRandomWish())
                .put("p8Keyword", c.getP8Keyword())
                .put("p8Honor", c.getP8Honor())
                .put("p8Wish", c.getP8Wish())
                .put("p8Metrics", p8Metrics)
                // P8 指标文字渲染
                .put("travelCount", c.getTravelCount() != null ? c.getTravelCount() : 0)
                .put("travelMileage", v.getTravelMileage())
                .put("travelCityCount", c.getTravelCityCount() != null ? c.getTravelCityCount() : 0)
                .put("latestDate", v.getLatestDate())
                .put("latestTime", v.getLatestTime())
                .put("latestActionName", v.getLatestActionName())
                .put("loginCountName", v.getLoginCountName())
                .put("todoNum", c.getApprovalProcessNum() != null ? c.getApprovalProcessNum() : 0)
                .put("earliestTime", StrUtil.isNotBlank(c.getOaEarliestClockTime()) ? DateUtil.format(DateUtil.parse(c.getOaEarliestClockTime()), "H:mm") : "")
                .put("systemNum", c.getDevopsSystemCount() != null ? c.getDevopsSystemCount() : 0)
                .put("iterationNum", c.getDevopsIterationCount() != null ? c.getDevopsIterationCount() : 0)
                .put("uptime", StrUtil.isNotBlank(c.getDevopsUptime()) ? c.getDevopsUptime() : "8760")
                .put("workTime", c.getDevopsWorkHours() != null ? c.getDevopsWorkHours() : "0")
                .build();

        // 信息部专属逻辑
        if ("信息部".equals(role)) {
            // 处理加班文案
            int otCount = c.getOaOverTimeCount() != null ? c.getOaOverTimeCount() : 0;
            String p2OvertimeWording = otCount > 0
                    ? StrUtil.format("看似高冷的各种“收到”，背后是 {} 次加班。", otCount)
                    : "看似高冷的各种“收到”，背后是您默默的努力。";

            // 处理工时文案
            int workHours = Convert.toInt(c.getDevopsWorkHours(), 0);
            String p5WorkTimeWording;
            if (workHours >= 2000) {
                p5WorkTimeWording = StrUtil.format("稳定背后，是无数次的细致思考。您处理了 {} 小时的任务，正是这份努力，换来了系统的平稳运行，进而支撑了前台看得见的业绩。\n看不见的精益求精，撑起了看得见的亮眼数字。", workHours);
            } else {
                p5WorkTimeWording = "稳若磐石的不是系统，是您反复推敲后的每一次“再确认”；看不见的精益求精，撑起了看得见的亮眼数字。";
            }

            // 在通用Map基础上覆盖IT专属字段（name和entryDate已在commonMaps中统一处理）
            Map<String, Object> itMaps = new HashMap<>(commonMaps);
            itMaps.put("p2OvertimeWording", p2OvertimeWording);
            itMaps.put("p5WorkTimeWording", p5WorkTimeWording);
            itMaps.put("workTime", workHours);
            return itMaps;
        }

        return commonMaps;
    }


    private String formatName(String name) {
        if (StrUtil.isBlank(name)) return "";
        return name.length() <= 2 ? name : name.substring(name.length() - 2);
    }

    private String renderString(String template, Map<String, Object> values) {
        if (StrUtil.isBlank(template)) return "";
        return StrUtil.format(template, values);
    }
}
