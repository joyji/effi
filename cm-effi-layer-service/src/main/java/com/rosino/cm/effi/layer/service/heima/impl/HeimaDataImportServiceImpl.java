package com.rosino.cm.effi.layer.service.heima.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.rosino.cm.effi.layer.common.utils.CityUtils;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAApplyDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAMailDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OAProcessNodeDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OARecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OATripDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserCodeRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserReportCacheDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAApplyMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAMailMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OAProcessNodeMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OARecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.OATripMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.UserCodeRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.UserMonthProjectMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.heima.UserReportCacheMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.heima.HeimaDataImportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 黑马大赛数据导入服务实现
 * 已全面迁移至 UserReportCacheDO 缓存架构
 */
@Slf4j
@Service
public class HeimaDataImportServiceImpl implements HeimaDataImportService {

    @Autowired
    private UserCodeRecordMapper userCodeRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserReportCacheMapper userReportCacheMapper;

    @Autowired
    private OATripMapper oaTripMapper;

    @Autowired
    private OARecordMapper oaRecordMapper;

    @Autowired
    private OAApplyMapper oaApplyMapper;

    @Autowired
    private OAProcessNodeMapper oaProcessNodeMapper;

    @Autowired
    private OAMailMapper oaMailMapper;

    @Autowired
    private UserMonthProjectMapper userMonthProjectMapper;

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d H:mm");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importQywxData(MultipartFile file) {
        try {
            List<Map<Integer, String>> qywxData = readSheetData(file, 0);
            int count = processQywxDataFromFileToCache(qywxData);
            return String.format("企微数据导入成功! 已同步至缓存表, 共%d条", count);
        } catch (Exception e) {
            log.error("导入企微数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importDevopsData(MultipartFile file) {
        try {
            List<Map<Integer, String>> sheet0Data = readSheetData(file, 0);
            int devopsCount = processDevopsDataFromFileToCache(sheet0Data);
            return String.format("DevOps数据导入成功! 已同步至缓存表, 共%d条", devopsCount);
        } catch (Exception e) {
            log.error("导入DevOps数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importEleasingData(MultipartFile file) {
        try {
            List<Map<Integer, String>> sheet0Data = readSheetData(file, 0);
            int count = processEleasingDataFromFileToCache(sheet0Data);
            return String.format("Eleasing数据导入成功! 已同步至缓存表, 共%d条", count);
        } catch (Exception e) {
            log.error("导入Eleasing数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importOaLoginData(MultipartFile file) {
        try {
            List<Map<Integer, String>> loginData = readSheetData(file, 0);
            int count = processOaLoginDataToCache(loginData);
            return String.format("OA登录数据导入成功! 已同步至缓存表, 共%d条", count);
        } catch (Exception e) {
            log.error("OA登录数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importXwData(MultipartFile file) {
        try {
            List<Map<Integer, String>> sheet0Data = readSheetData(file, 0);
            int count = processXwDataFromFile(sheet0Data);
            return String.format("新小微数据导入成功! 已同步至缓存表, 共%d条", count);
        } catch (Exception e) {
            log.error("新小微数据导入失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importCrmData(MultipartFile file) {
        // CRM 实际上是 OneID.xlsx，目前映射到 OA 登录数据缓存逻辑
        return importOaLoginData(file);
    }

    /**
     * 处理新小微数据文件
     * 列: 0-one_id_key, 1-新小微审批数, 2-新小微平均审批时效, 3-最高月, 4-最高月次数 5 - 最晚审批时间 时分秒  6- 最晚审批时间年月日
     */
    /**
     * 处理新小微数据文件
     * 列: 0-OneID, 1-审批数量, 2-平均审批时效, 3-峰值审批月份, 4-峰值审批数量, 5-最晚审批日期(日期), 6-最晚审批日期(时分秒)
     */
    private int processXwDataFromFile(List<Map<Integer, String>> sheet0Data) {
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        if (CollUtil.isNotEmpty(sheet0Data)) {
            for (Map<Integer, String> row : sheet0Data) {
                String rawOneId = row.get(0);
                if (StrUtil.isBlank(rawOneId)) continue;
                final String oneId = parseOneId(rawOneId);

                UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                    UserReportCacheDO newData = new UserReportCacheDO();
                    newData.setOneId(oneId);
                    return newData;
                });

                cache.setXwApprovalCount(parseIntSafe(row.get(1)));           // 列1-审批数量
                cache.setXwAvgApprovalTime(row.get(2));
                //YYY-MM取最有一位
                cache.setXwPeakApprovalMonth(formatMonth(row.get(3)));        // 列3-峰值审批月份
                cache.setXwPeakApprovalCount(parseIntSafe(row.get(4)));       // 列4-峰值审批数量

                // 处理最晚审批时间:合并第5列(日期)和第6列(时分秒)
                String latestDate = row.get(5);       // 列5-最晚审批日期(新增)
                String latestTime = row.get(6);       // 列6-最晚审批时分秒(新增)
                if (StrUtil.isNotBlank(latestDate) && StrUtil.isNotBlank(latestTime)) {
                    String dateTimeStr = latestDate + " " + latestTime;
                    cache.setXwApprovalLatestTime(formatDate(dateTimeStr));
                }
            }
        }
        return upsertUserReportCache(cacheMap);
    }

    private List<Map<Integer, String>> readSheetData(MultipartFile file, int sheetNo) throws IOException {
        List<Map<Integer, String>> dataList = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
                dataList.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("Sheet {} 读取完成, 共{}条数据", sheetNo, dataList.size());
            }
        }).sheet(sheetNo).doRead();
        return dataList;
    }

    /**
     * 处理企微数据文件 (支持新结构企微.xlsx)
     */
    private int processQywxDataFromFileToCache(List<Map<Integer, String>> qywxData) {
        if (CollUtil.isEmpty(qywxData)) return 0;
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        processQywxDataToCache(qywxData, cacheMap);
        return upsertUserReportCache(cacheMap);
    }

    /**
     * 处理OneID登录数据文件
     */
    private int processOaLoginDataToCache(List<Map<Integer, String>> loginData) {
        if (CollUtil.isEmpty(loginData)) return 0;
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        for (Map<Integer, String> row : loginData) {
            String rawOneId = row.get(0);
            if (StrUtil.isBlank(rawOneId)) continue;
            final String oneId = parseOneId(rawOneId);

            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });
            cache.setOaLoginCount(parseIntSafe(row.get(1)));
        }
        return upsertUserReportCache(cacheMap);
    }

    /**
     * 保存或更新用户缓存数据 (Merge 模式，防止字段覆盖)
     */
    private int upsertUserReportCache(Map<String, UserReportCacheDO> cacheMap) {
        int count = 0;
        for (UserReportCacheDO cache : cacheMap.values()) {
            UserReportCacheDO existing = userReportCacheMapper.selectByOneId(cache.getOneId());
            if (existing != null) {
                // 合并数据：将新导入的非空字段拷贝到已有对象中
                cn.hutool.core.bean.BeanUtil.copyProperties(cache, existing,
                        cn.hutool.core.bean.copier.CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
                userReportCacheMapper.updateById(existing);
            } else {
                UserDO userDO = userMapper.selectByOneId(Long.valueOf(cache.getOneId()));
                if (userDO != null && userDO.getStatus() == 0) {
                    userReportCacheMapper.insert(cache);
                }

            }
            count++;
        }
        return count;
    }

    /**
     * 处理企微聊天记录数据
     * 列: 0-用户ID, 1-总记录数, 2-最早时间发送, 3-最晚时间发送, 4-平均每天发送消息数, 5-交互人数, 6-内部群, 7-外部群, 8-总群数
     */
    private void processQywxDataToCache(List<Map<Integer, String>> qywxData, Map<String, UserReportCacheDO> cacheMap) {
        if (CollUtil.isEmpty(qywxData)) return;

        Map<String, String> wecomToOneIdMap = buildWecomToOneIdMap();

        for (Map<Integer, String> row : qywxData) {
            String wecomId = row.get(0);
            if (StrUtil.isBlank(wecomId)) continue;

            String oneId = wecomToOneIdMap.get(wecomId);
            if (StrUtil.isBlank(oneId)) continue;

            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });

            cache.setQywxMsgNum(parseLongSafe(row.get(1)));
            cache.setQywxEarliestSendTime(row.get(2));
            String latestTime = row.get(3);
            if(StrUtil.isNotBlank(latestTime)){
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-M-d H:m");
                LocalDateTime parsedDateTime = LocalDateTime.parse(latestTime, formatter);
                cache.setQywxLatestSendTime(parsedDateTime);
            }

            cache.setQywxDailySendNum(row.get(4));
            cache.setQywxChatNum(parseIntSafe(row.get(7)));
            //cache.setQywxInnerNum(parseIntSafe(row.get(6)) - parseIntSafe(row.get(7)));
            //cache.setQywxOuterNum(parseIntSafe(row.get(7)));
            cache.setQywxGroupNum(parseIntSafe(row.get(5)));
        }
    }

    /**
     * 处理代码提交记录数据
     */
    private int processCodeRecordData(List<Map<Integer, String>> codeRecordData) {
        if (CollUtil.isEmpty(codeRecordData)) return 0;

        Map<String, String> nameToOneIdMap = buildNameToOneIdMap();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<UserCodeRecordDO> batchList = new ArrayList<>();

        for (Map<Integer, String> row : codeRecordData) {
            String name = row.get(0);
            String recordTimeStr = row.get(1);

            if (StrUtil.isBlank(name)) continue;

            String oneId = nameToOneIdMap.get(name);
            if (StrUtil.isBlank(oneId)) continue;

            UserCodeRecordDO codeRecord = new UserCodeRecordDO();
            codeRecord.setOneId(oneId);

            if (StrUtil.isNotBlank(recordTimeStr)) {
                try {
                    codeRecord.setRecordTime(LocalDateTime.parse(recordTimeStr, formatter));
                } catch (Exception e) {
                    log.warn("解析代码提交时间失败: {}", recordTimeStr);
                }
            }
            batchList.add(codeRecord);
        }

        if (CollUtil.isNotEmpty(batchList)) {
            userCodeRecordMapper.insert(batchList);
        }
        return batchList.size();
    }

    private Map<String, String> buildNameToOneIdMap() {
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0));
        Map<String, String> nameToOneIdMap = new HashMap<>();
        for (UserDO user : allUsers) {
            if (StrUtil.isNotBlank(user.getUserName())) {
                nameToOneIdMap.put(user.getUserName(), user.getOneId());
            }
        }
        return nameToOneIdMap;
    }

    private Map<String, String> buildWecomToOneIdMap() {
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0));
        Map<String, String> wecomToOneIdMap = new HashMap<>();
        for (UserDO user : allUsers) {
            if (StrUtil.isNotBlank(user.getUserName())) {
                wecomToOneIdMap.put(user.getWecomId(), user.getOneId());
            }
        }
        return wecomToOneIdMap;
    }

    private int parseIntSafe(String value) {
        if (StrUtil.isBlank(value)) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private long parseLongSafe(String value) {
        if (StrUtil.isBlank(value)) return 0L;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importOaTripData(MultipartFile file) {
        try {
            List<Map<Integer, String>> oaTripData = readSheetData(file, 0);
            int count = processOaTripData(oaTripData);
            return String.format("OA出差数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入OA出差数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 构建工号到oneId的映射
     */
    private Map<String, String> buildWorkNoToOneIdMap() {
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>().eq(UserDO::getStatus, 0));
        Map<String, String> workNoToOneIdMap = new HashMap<>();
        for (UserDO user : allUsers) {
            if (StrUtil.isNotBlank(user.getWorkNo())) {
                workNoToOneIdMap.put(user.getWorkNo(), user.getOneId());
            }
        }
        return workNoToOneIdMap;
    }

    /**
     * 构建工号到oneId的映射
     */
    private Map<String, String> buildAccountIDToOneIdMap() {
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getStatus, 0));
        Map<String, String> accountIDToOneIdMap = new HashMap<>();
        for (UserDO user : allUsers) {
            if (StrUtil.isNotBlank(user.getWorkNo())) {
                accountIDToOneIdMap.put(user.getUserCode(), user.getOneId());
            }
        }
        return accountIDToOneIdMap;
    }

    /**
     * 处理OA出差数据
     * 表头: requestId A列	工号 B列	id C列 	人名D列	出发地点E列	目的地F列	出发日期G列	结束日期H列
     */
    private int processOaTripData(List<Map<Integer, String>> oaTripData) {
        if (CollUtil.isEmpty(oaTripData)) return 0;

        // 预先加载所有用户的工号到oneId映射，减少数据库查询
        Map<String, String> workNoToOneIdMap = buildWorkNoToOneIdMap();

        Set<String> uniqueKeySet = new HashSet<>(); // 用于去重的集合
        List<OATripDO> batchList = new ArrayList<>();

        for (Map<Integer, String> row : oaTripData) {
            String requestId = row.get(0);  // A列-requestId
            String workNo = row.get(1);     // B列-工号
            String id = row.get(2);         // C列-id
            String name = row.get(3);       // D列-人名
            String departure = row.get(4);  // E列-出发地点
            String destination = row.get(5);// F列-目的地
            String startDate = row.get(6);  // G列-出发日期
            String endDate = row.get(7);    // H列-结束日期

            if (StrUtil.isBlank(workNo)) {
                log.warn("工号为空，跳过: name={}", name);
                continue;
            }

            // 从缓存中获取oneId
            String oneId = workNoToOneIdMap.get(workNo);
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到工号对应的用户: workNo={}, name={}", workNo, name);
                continue;
            }

            // 检查必要字段
            if (StrUtil.isBlank(departure) || StrUtil.isBlank(destination)) {
                log.warn("出发地或目的地为空，跳过: oneId={}, name={}", oneId, name);
                continue;
            }

            // 构建唯一标识符：oneId + 出发日期 + 出发地 + 目的地
            String uniqueKey = oneId + "_" + startDate + "_" + departure + "_" + destination;

            // 检查是否已存在相同的记录
            if (uniqueKeySet.contains(uniqueKey)) {
                log.debug("发现重复的出差记录，跳过: oneId={}, startDate={}, departure={}, destination={}",
                        oneId, startDate, departure, destination);
                continue;
            }

            // 将唯一标识符添加到集合中
            uniqueKeySet.add(uniqueKey);

            OATripDO oaTrip = new OATripDO();
            oaTrip.setProcessInstanceNo(requestId);     // A列-requestId (流程实例流水号)
            oaTrip.setStartDate(startDate);             // G列-出发日期
            oaTrip.setEndDate(endDate);                 // H列-结束日期
            oaTrip.setTripStartDate(startDate);         // 出差开始日期(使用出发日期)
            oaTrip.setTripEndDate(endDate);             // 出差结束日期(使用结束日期)
            oaTrip.setApplyDate(startDate);             // 申请日期(使用出发日期)
            oaTrip.setDeparture(departure);             // E列-出发地点
            oaTrip.setDestination(destination);         // F列-目的地
            oaTrip.setOneId(oneId);                     // 用户ID(OneID)

            // 获取出发地和目的地的经纬度
            double[] departureCoords = CityUtils.getCoordinates(departure);
            double[] destinationCoords = CityUtils.getCoordinates(destination);

            // 设置经纬度（格式：纬度,经度）
            oaTrip.setDepartureLongitude(departureCoords[0] + "," + departureCoords[1]);
            oaTrip.setDestinationLongitude(destinationCoords[0] + "," + destinationCoords[1]);

            // 计算两地距离
            double distance = CityUtils.calculateDistance(departure, destination);
            oaTrip.setDistance(distance);

            batchList.add(oaTrip);
        }

        // 批量插入
        if (CollUtil.isNotEmpty(batchList)) {
            oaTripMapper.insert(batchList);
        }

        log.info("OA出差数据处理完成: 共{}条", batchList.size());
        return batchList.size();
    }

    private int processEleasingDataFromFileToCache(List<Map<Integer, String>> sheet0Data) {
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        if (CollUtil.isNotEmpty(sheet0Data)) {
            for (Map<Integer, String> row : sheet0Data) {
                String rawOneId = row.get(0);
                if (StrUtil.isBlank(rawOneId)) continue;
                final String oneId = parseOneId(rawOneId);
                UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                    UserReportCacheDO newData = new UserReportCacheDO();
                    newData.setOneId(oneId);
                    return newData;
                });
                cache.setElApprovalCount(parseIntSafe(row.get(1)));
                cache.setElAvgApprovalTime(row.get(2));
                cache.setElPeakApprovalMonth(formatMonth(row.get(3)));
                cache.setElPeakApprovalCount(parseIntSafe(row.get(4)));
                cache.setElApprovalLatestTime(formatDate(row.get(9)));
            }
        }
        return upsertUserReportCache(cacheMap);
    }

    private int processDevopsDataFromFileToCache(List<Map<Integer, String>> sheet0Data) {
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        if (CollUtil.isNotEmpty(sheet0Data)) {
            Map<String, String> accountIDToOneIdMap = buildAccountIDToOneIdMap();
            for (Map<Integer, String> row : sheet0Data) {
                String accountId = row.get(0); // one_id 在第四列
                if (StrUtil.isBlank(accountId)) continue;
                // 从缓存中获取oneId
                String oneId = accountIDToOneIdMap.get(accountId);
                if (StrUtil.isBlank(oneId)) continue;

                UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                    UserReportCacheDO newData = new UserReportCacheDO();
                    newData.setOneId(oneId);
                    return newData;
                });
                //cache.setDevopsSystemCount(parseIntSafe(row.get(2)));
                cache.setDevopsIterationCount(parseIntSafe(row.get(3)));
                cache.setDevopsWorkHours(row.get(4));
            }
        }
        return upsertUserReportCache(cacheMap);
    }

    @Override
    public String importOaRecordData(MultipartFile file) {
        try {
            List<Map<Integer, String>> oaRecordData = readSheetData(file, 0);
            int count = processOaRecordData(oaRecordData);
            return String.format("OA打卡记录数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入OA打卡记录数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    private int processOaRecordData(List<Map<Integer, String>> oaRecordData) {
        if (CollUtil.isEmpty(oaRecordData)) return 0;

        // 预先加载所有用户的工号到oneId映射，减少数据库查询
        Map<String, String> workNoToOneIdMap = buildWorkNoToOneIdMap();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/M/d");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-M-d H:m");
        List<OARecordDO> batchList = new ArrayList<>();

        for (Map<Integer, String> row : oaRecordData) {
            String workNo = row.get(0); // A列为工号
            if (StrUtil.isBlank(workNo)) continue;

            // 从缓存中获取oneId
            String oneId = workNoToOneIdMap.get(workNo);
            if (StrUtil.isBlank(oneId)) continue;

            OARecordDO oaRecord = new OARecordDO();
            oaRecord.setOneId(oneId); // 设置用户ID

            // C列-考勤日期 (格式: 2025/3/21)
            String attendanceDateStr = row.get(2);
            if (StrUtil.isNotBlank(attendanceDateStr)) {
                try {
                    oaRecord.setAttendanceDate(LocalDate.parse(attendanceDateStr, dateFormatter));
                } catch (Exception e) {
                    log.info("解析考勤日期失败: {}", attendanceDateStr);
                }
            }

            // D列-上班卡 (格式: 2025/3/21 8:24)
            String clockInTimeStr = row.get(3);
            if (StrUtil.isNotBlank(clockInTimeStr)) {
                try {
                    oaRecord.setClockInTime(LocalDateTime.parse(clockInTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析上班卡时间失败: {}", clockInTimeStr);
                }
            }

            // E列-下班卡 (格式: 2025/3/21 18:08)
            String clockOutTimeStr = row.get(4);
            if (StrUtil.isNotBlank(clockOutTimeStr)) {
                try {
                    oaRecord.setClockOutTime(LocalDateTime.parse(clockOutTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析下班卡时间失败: {}", clockOutTimeStr);
                }
            }

            batchList.add(oaRecord);
        }

        // 批量插入
        if (CollUtil.isNotEmpty(batchList)) {
            oaRecordMapper.insert(batchList);
        }
        return batchList.size();
    }

    @Override
    public String importOaApplyData(MultipartFile file) {
        try {
            List<Map<Integer, String>> oaApplyData = readSheetData(file, 0);
            int count = processOaApplyData(oaApplyData);
            return String.format("OA发起流程数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入OA发起流程数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 导入外包人员考勤数据
     */
    @Override
    public String importOutsourceAttendanceData(MultipartFile file) {
        try {
            List<Map<Integer, String>> attendanceData = readSheetData(file, 0);
            int count = processOutsourceAttendanceData(attendanceData);
            return String.format("外包人员考勤数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入外包人员考勤数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理外包人员考勤数据
     * 列: A-OneID, B-考勤日期(yyyy/mm/dd), C-上班打卡时间(yyyy/mm/dd hh:mm:ss), D-下班打卡时间(yyyy/mm/dd hh:mm:ss)
     */
    private int processOutsourceAttendanceData(List<Map<Integer, String>> attendanceData) {
        if (CollUtil.isEmpty(attendanceData)) return 0;

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/M/d");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d H:m:s");
        List<OARecordDO> batchList = new ArrayList<>();

        for (Map<Integer, String> row : attendanceData) {
            String oneId = row.get(0); // A列-OneID
            if (StrUtil.isBlank(oneId)) continue;

            // 处理OneID（可能是科学计数法）
            oneId = parseOneId(oneId);
            if (StrUtil.isBlank(oneId)) continue;

            OARecordDO oaRecord = new OARecordDO();
            oaRecord.setOneId(oneId);

            // B列-考勤日期 (格式: yyyy/mm/dd，如 2025/12/30)
            String attendanceDateStr = row.get(1);
            if (StrUtil.isNotBlank(attendanceDateStr)) {
                try {
                    oaRecord.setAttendanceDate(LocalDate.parse(attendanceDateStr, dateFormatter));
                } catch (Exception e) {
                    log.info("解析考勤日期失败: {}", attendanceDateStr);
                }
            }

            // C列-上班打卡时间 (格式: yyyy/mm/dd hh:mm:ss，如 2025/12/30 08:24:30)
            String clockInTimeStr = row.get(2);
            if (StrUtil.isNotBlank(clockInTimeStr)) {
                try {
                    oaRecord.setClockInTime(LocalDateTime.parse(clockInTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析上班打卡时间失败: {}", clockInTimeStr);
                }
            }

            // D列-下班打卡时间 (格式: yyyy/mm/dd hh:mm:ss，如 2025/12/30 18:08:30)
            String clockOutTimeStr = row.get(3);
            if (StrUtil.isNotBlank(clockOutTimeStr)) {
                try {
                    oaRecord.setClockOutTime(LocalDateTime.parse(clockOutTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析下班打卡时间失败: {}", clockOutTimeStr);
                }
            }

            batchList.add(oaRecord);
        }

        // 批量插入（分批处理，每批1000条）
        if (CollUtil.isNotEmpty(batchList)) {
            int batchSize = 1000;
            int totalSize = batchList.size();
            int batchCount = (totalSize + batchSize - 1) / batchSize;
            
            log.info("开始分批插入外包人员考勤数据: 总数={}, 每批={}, 批次数={}", totalSize, batchSize, batchCount);
            
            for (int i = 0; i < batchCount; i++) {
                int fromIndex = i * batchSize;
                int toIndex = Math.min(fromIndex + batchSize, totalSize);
                List<OARecordDO> subList = batchList.subList(fromIndex, toIndex);
                
                oaRecordMapper.insert(subList);
                log.info("已插入第{}/{}批, 本批数量={}, 累计进度={}/{}", 
                        i + 1, batchCount, subList.size(), toIndex, totalSize);
            }
        }
        return batchList.size();
    }

    private int processOaApplyData(List<Map<Integer, String>> oaApplyData) {
        if (CollUtil.isEmpty(oaApplyData)) return 0;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<OAApplyDO> batchList = new ArrayList<>();
        for (Map<Integer, String> row : oaApplyData) {
            String oneId = row.get(1);
            if (StrUtil.isBlank(oneId)) continue;
            OAApplyDO oaApply = new OAApplyDO();
            oaApply.setWorkflowName(row.get(0));
            oaApply.setOneId(oneId);
            String dateStr = row.get(2);
            String timeStr = row.get(3);
            if (StrUtil.isNotBlank(dateStr) && StrUtil.isNotBlank(timeStr)) {
                try {
                    oaApply.setCreateTime(LocalDateTime.parse(dateStr + " " + timeStr, dateTimeFormatter));
                } catch (Exception e) {
                }
            }
            batchList.add(oaApply);
        }
        if (CollUtil.isNotEmpty(batchList)) {
            oaApplyMapper.insert(batchList);
        }
        return batchList.size();
    }

    @Override
    public String importOaProcessNodeData(MultipartFile file) {
        try {
            List<Map<Integer, String>> oaProcessNodeData = readSheetData(file, 0);
            int count = processOaProcessNodeData(oaProcessNodeData);
            return String.format("OA流程节点数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入OA流程节点数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理OA流程节点数据
     * 列: A-流程创建日期, B-流程创建时间, C-流程编号(流水号), D-流程名称, E-流程类型,
     * F-操作节点, G-签字意见, H-用户ID(OneID), I-操作类型, J-接收日期, K-接收时间, L-操作日期, M-操作时间
     */
    private int processOaProcessNodeData(List<Map<Integer, String>> oaProcessNodeData) {
        if (CollUtil.isEmpty(oaProcessNodeData)) return 0;

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss");
        List<OAProcessNodeDO> batchList = new ArrayList<>();

        // 预先加载所有用户的工号到oneId映射，减少数据库查询
        Map<String, String> workNoToOneIdMap = buildWorkNoToOneIdMap();

        for (Map<Integer, String> row : oaProcessNodeData) {
            String workNo = row.get(7); // H列为工号
            if (StrUtil.isBlank(workNo)) continue;

            // 从缓存中获取oneId，避免每次循环都查询数据库
            String oneId = workNoToOneIdMap.get(workNo);
            if (StrUtil.isBlank(oneId)) continue;

            // 过滤掉操作类型为"提交"的记录
            String operateType = row.get(8);
            //if ("提交".equals(operateType)) continue;

            OAProcessNodeDO processNode = new OAProcessNodeDO();

            // A+B列-流程创建日期+流程创建时间
            String processCreateDateStr = row.get(0);
            String processCreateTimeStr = row.get(1);
            if (isNotNullOrEmpty(processCreateDateStr) && isNotNullOrEmpty(processCreateTimeStr)) {
                try {
                    String dateTimeStr = processCreateDateStr + " " + processCreateTimeStr;
                    processNode.setProcessCreateTime(LocalDateTime.parse(dateTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析流程创建时间失败: {} {}", processCreateDateStr, processCreateTimeStr);
                }
            }

            processNode.setProcessNo(row.get(2));       // C列-流程编号(流水号)
            processNode.setProcessName(row.get(3));     // D列-流程名称
            processNode.setProcessType(row.get(4));     // E列-流程类型
            processNode.setOperateNode(row.get(5));     // F列-操作节点
            processNode.setSignOpinion(row.get(6));     // G列-签字意见
            processNode.setOneId(oneId);                // H列-用户ID(OneID)
            processNode.setOperateType(row.get(8));     // I列-操作类型

            // J+K列-接收日期+接收时间
            String receiveDateStr = row.get(9);
            String receiveTimeStr = row.get(10);
            if (isNotNullOrEmpty(receiveDateStr) && isNotNullOrEmpty(receiveTimeStr)) {
                try {
                    String dateTimeStr = receiveDateStr + " " + receiveTimeStr;
                    processNode.setReceiveTime(LocalDateTime.parse(dateTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析接收时间失败: {} {}", receiveDateStr, receiveTimeStr);
                }
            }

            // L+M列-操作日期+操作时间
            String operateDateStr = row.get(11);
            String operateTimeStr = row.get(12);
            if (isNotNullOrEmpty(operateDateStr) && isNotNullOrEmpty(operateTimeStr)) {
                try {
                    String dateTimeStr = operateDateStr + " " + operateTimeStr;
                    LocalDateTime operateTime = LocalDateTime.parse(dateTimeStr, dateTimeFormatter);
                    processNode.setOperateTime(operateTime);

                    // 计算审批时长（小时）
                    LocalDateTime receiveTime = processNode.getReceiveTime();
                    if (receiveTime != null) {
                        Double approveDuration = calculateApproveDuration(receiveTime, operateTime);
                        processNode.setApproveDuration(approveDuration);
                    }
                } catch (Exception e) {
                    log.info("解析操作时间失败: {} {}", operateDateStr, operateTimeStr);
                }
            }

            batchList.add(processNode);
        }

        // 批量插入（分批处理，每批1000条）
        if (CollUtil.isNotEmpty(batchList)) {
            int batchSize = 1000;
            int totalSize = batchList.size();
            int batchCount = (totalSize + batchSize - 1) / batchSize;

            log.info("开始分批插入OA流程节点数据: 总数={}, 每批={}, 批次数={}", totalSize, batchSize, batchCount);

            for (int i = 0; i < batchCount; i++) {
                int fromIndex = i * batchSize;
                int toIndex = Math.min(fromIndex + batchSize, totalSize);
                List<OAProcessNodeDO> subList = batchList.subList(fromIndex, toIndex);

                oaProcessNodeMapper.insert(subList);
                log.info("已插入第{}/{}批, 本批数量={}, 累计进度={}/{}",
                        i + 1, batchCount, subList.size(), toIndex, totalSize);
            }
        }
        return batchList.size();
    }

    /**
     * 计算两个时间点之间的时间差（小时）
     *
     * @param receiveTime 接收时间
     * @param operateTime 操作时间
     * @return 时间差（小时），保留小数位
     */
    private Double calculateApproveDuration(LocalDateTime receiveTime, LocalDateTime operateTime) {
        if (receiveTime == null || operateTime == null) {
            return 0.0; // 如果任一时间为空，则返回0
        }

        // 计算时间差（秒）
        long durationInSeconds = java.time.Duration.between(receiveTime, operateTime).getSeconds();

        // 转换为小时，保留小数
        return durationInSeconds / 3600.0;
    }

    /**
     * 判断字符串是否不为空且不是"NULL"
     */
    private boolean isNotNullOrEmpty(String value) {
        return StrUtil.isNotBlank(value) && !"NULL".equalsIgnoreCase(value.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importOaMailData(MultipartFile file) {
        try {
            List<Map<Integer, String>> oaMailData = readSheetData(file, 0);
            int count = processOaMailData(oaMailData);
            return String.format("邮件数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入邮件数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    private int processOaMailData(List<Map<Integer, String>> oaMailData) {
        if (CollUtil.isEmpty(oaMailData)) return 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss");
        List<OAMailDO> batchList = new ArrayList<>();
        for (Map<Integer, String> row : oaMailData) {
            String oneId = row.get(0);
            if (StrUtil.isBlank(oneId)) continue;
            OAMailDO mail = new OAMailDO();
            mail.setOneId(oneId);
            mail.setTotalSendMailNum(row.get(1));
            mail.setAvgSendMailNum(row.get(4));
            try {
                if (StrUtil.isNotBlank(row.get(11)))
                    mail.setLatestSendTime(LocalDateTime.parse(row.get(11), formatter));
                if (StrUtil.isNotBlank(row.get(10)))
                    mail.setEarliestSendTime(LocalDateTime.parse(row.get(10), formatter));
            } catch (Exception e) {
                log.warn("邮件数据时间解析失败: {}", row.get(11));
            }
            batchList.add(mail);
        }
        if (CollUtil.isNotEmpty(batchList)) {
            oaMailMapper.insert(batchList);
        }
        return batchList.size();
    }

    private String parseOneId(String oneId) {
        if (StrUtil.isBlank(oneId)) return "";
        // 使用 BigDecimal 防止 19 位 OneID 精度丢失 (处理科学计数法)
        if (oneId.contains(".") || oneId.contains("e") || oneId.contains("E")) {
            try {
                return new java.math.BigDecimal(oneId.trim()).toPlainString();
            } catch (Exception e) {
                log.warn("OneID BigDecimal 解析失败: {}", oneId);
            }
        }
        return oneId.replace("'", "").trim();
    }

    private String formatMonth(String value) {
        if (StrUtil.isBlank(value)) return "";
        try {
            DateTime parse = DateUtil.parse(value.trim(), "yyyy-MM");
            return DateUtil.format(parse, "M");
        } catch (Exception e) {
            return value.length() >= 5 ? value.substring(5) : value;
        }
    }

    private LocalDateTime formatDate(String value) {
        if (StrUtil.isBlank(value)) return null;
        try {
            return LocalDateTime.parse(value,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 将月份数字转换为yyyy-MM格式
     */
    private String convertMonthToYearMonth(String monthStr) {
        if (StrUtil.isBlank(monthStr)) return monthStr;
        try {
            int currentYear = LocalDate.now().getYear();
            int month = Integer.parseInt(monthStr);
            return String.format("%d-%02d", currentYear, month);
        } catch (NumberFormatException e) {
            log.warn("月份格式转换失败: {}", monthStr);
            return monthStr;
        }
    }

    // ========== 经租系统导入 (来自 HeimaDataImportServiceImplNew) ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importJZApproveData(MultipartFile file) {
        try {
            List<Map<Integer, String>> jzData = readSheetData(file, 0);
            int count = processJZApproveData(jzData);
            return String.format("经租系统审批数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入经租系统审批数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理经租系统审批数据
     *
     * @param jzData 经租数据：A列姓名，B列经租系统平均审批时效
     */
    private int processJZApproveData(List<Map<Integer, String>> jzData) {
        if (CollUtil.isEmpty(jzData)) return 0;

        final String TARGET_DEPT_NAME = "国耀融汇（上海）仪器服务有限公司";
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : jzData) {
            String name = row.get(0);
            String avgApprovalTime = row.get(1);
            if (StrUtil.isBlank(name)) continue;

            List<UserDO> matchedUsers = userMapper.selectByNameAndDeptFullName(name.trim(), TARGET_DEPT_NAME);
            if (CollUtil.isEmpty(matchedUsers)) {
                matchedUsers = userMapper.selectByName(name.trim());
            }
            if (CollUtil.isEmpty(matchedUsers)) {
                log.warn("未找到匹配的用户: 姓名={}, 部门={}", name, TARGET_DEPT_NAME);
                failCount++;
                continue;
            }
            if (matchedUsers.size() > 1) {
                log.warn("姓名[{}]在部门[{}]下匹配到多个用户: 数量={}", name, TARGET_DEPT_NAME, matchedUsers.size());
            }

            UserDO matchedUser = matchedUsers.get(0);
            String oneId = matchedUser.getOneId();
            if (StrUtil.isBlank(oneId)) {
                failCount++;
                continue;
            }

            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });
            // 注意: 如需设置经租审批时效，需确保 UserReportCacheDO 有对应字段或使用其他方式存储
            successCount++;
        }

        upsertUserReportCache(cacheMap);
        log.info("经租审批数据处理完成: 成功{}条，失败{}条", successCount, failCount);
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importJZProcessData(MultipartFile file) {
        try {
            List<Map<Integer, String>> jzData = readSheetData(file, 0);
            int count = processJZProcessData(jzData);
            return String.format("经租系统流程数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入经租系统流程数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理经租系统流程数据
     *
     * @param jzData 经租数据：A列姓名，B列经租发起流程总数，C列经租最多发起月份，D列经租最多发起流程数
     */
    private int processJZProcessData(List<Map<Integer, String>> jzData) {
        if (CollUtil.isEmpty(jzData)) return 0;

        final String TARGET_DEPT_NAME = "国耀融汇（上海）仪器服务有限公司";
        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : jzData) {
            String name = row.get(0);
            String startProcessTotal = row.get(1);
            String mostStartMonth = row.get(2);
            String mostStartProcessNum = row.get(3);
            if (StrUtil.isBlank(name)) continue;

            List<UserDO> matchedUsers = userMapper.selectByNameAndDeptFullName(name.trim(), TARGET_DEPT_NAME);
            if (CollUtil.isEmpty(matchedUsers)) {
                log.warn("未找到匹配的用户: 姓名={}, 部门={}", name, TARGET_DEPT_NAME);
                failCount++;
                continue;
            }
            if (matchedUsers.size() > 1) {
                log.warn("姓名[{}]在部门[{}]下匹配到多个用户: 数量={}", name, TARGET_DEPT_NAME, matchedUsers.size());
            }

            UserDO matchedUser = matchedUsers.get(0);
            String oneId = matchedUser.getOneId();
            if (StrUtil.isBlank(oneId)) {
                failCount++;
                continue;
            }

            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });
            // 注意: 如需设置经租流程数据，需确保 UserReportCacheDO 有对应字段或使用其他方式存储
            successCount++;
        }

        upsertUserReportCache(cacheMap);
        log.info("经租流程数据处理完成: 成功{}条，失败{}条", successCount, failCount);
        return successCount;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importBLOaTripData(MultipartFile file) {
        try {
            // 读取Excel数据:A列姓名,B列出发地,C列目的地,D列出发日期,E列返回日期
            List<Map<Integer, String>> blOaTripData = readSheetData(file, 0);
            int count = processBLOaTripData(blOaTripData);
            return String.format("BL OA出差数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入BL OA出差数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    @Override
    public String importBLOaRecordData(MultipartFile file) {
        return "";
    }

    /**
     * 处理BL OA出差数据
     * 列: A-姓名, B-出发地, C-目的地, D-出发日期, E-返回日期
     */
    private int processBLOaTripData(List<Map<Integer, String>> blOaTripData) {
        if (CollUtil.isEmpty(blOaTripData)) return 0;

        // 固定部门名称
        final String TARGET_DEPT_NAME = "国药融汇（上海）商业保理有限公司";

        // 预先加载目标部门下的所有用户到内存,建立姓名到oneId的映射
        Map<String, String> nameToOneIdMap = buildNameToOneIdMapByDept(TARGET_DEPT_NAME);
        log.info("从部门[{}]加载了{}个用户", TARGET_DEPT_NAME, nameToOneIdMap.size());

        List<OATripDO> batchList = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : blOaTripData) {
            String name = row.get(0);        // A列-姓名
            String departure = row.get(1);   // B列-出发地
            String destination = row.get(2); // C列-目的地
            String startDate = row.get(3);   // D列-出发日期
            String endDate = row.get(4);     // E列-返回日期

            if (StrUtil.isBlank(name)) continue;

            // 从内存映射中获取oneId
            String oneId = nameToOneIdMap.get(name.trim());
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到匹配的用户: 姓名={}, 部门={}", name, TARGET_DEPT_NAME);
                failCount++;
                continue;
            }

            // 检查必要字段
            if (StrUtil.isBlank(departure) || StrUtil.isBlank(destination)) {
                log.warn("出发地或目的地为空,跳过: 姓名={}", name);
                failCount++;
                continue;
            }

            OATripDO oaTrip = new OATripDO();
            oaTrip.setProcessInstanceNo(generateProcessInstanceNo());  // 随机生成流程实例流水号
            oaTrip.setDeparture(departure);       // 出发地
            oaTrip.setDestination(destination);   // 目的地
            oaTrip.setStartDate(startDate);       // 出发日期
            oaTrip.setEndDate(endDate);           // 返回日期
            oaTrip.setTripStartDate(startDate);   // 出差开始日期
            oaTrip.setTripEndDate(endDate);       // 出差结束日期
            oaTrip.setApplyDate(startDate);       // 申请日期(使用出发日期)
            oaTrip.setOneId(oneId);               // 用户ID(OneID)

            // 获取出发地和目的地的经纬度
            double[] departureCoords = CityUtils.getCoordinates(departure);
            double[] destinationCoords = CityUtils.getCoordinates(destination);

            // 设置经纬度(格式:纬度,经度)
            oaTrip.setDepartureLongitude(departureCoords[0] + "," + departureCoords[1]);
            oaTrip.setDestinationLongitude(destinationCoords[0] + "," + destinationCoords[1]);

            // 计算两地距离
            double distance = CityUtils.calculateDistance(departure, destination);
            oaTrip.setDistance(distance);

            batchList.add(oaTrip);
            successCount++;
        }

        // 批量插入
        if (CollUtil.isNotEmpty(batchList)) {
            oaTripMapper.insert(batchList);
        }

        log.info("BL OA出差数据处理完成: 成功{}条,失败{}条", successCount, failCount);
        return batchList.size();
    }

    /**
     * 根据部门名称构建姓名到oneId的映射
     *
     * @param deptName 部门名称(模糊匹配)
     * @return 姓名到oneId的映射
     */
    private Map<String, String> buildNameToOneIdMapByDept(String deptName) {
        // 通过SQL查询指定部门下的所有用户
        List<UserDO> deptUsers = userMapper.selectByDeptFullName(deptName);
        Map<String, String> nameToOneIdMap = new HashMap<>();

        for (UserDO user : deptUsers) {
            if (StrUtil.isNotBlank(user.getUserName()) && StrUtil.isNotBlank(user.getOneId())) {
                nameToOneIdMap.put(user.getUserName(), user.getOneId());
            }
        }

        return nameToOneIdMap;
    }

    /**
     * 生成流程实例流水号
     * 格式: BL + 年月日 + 6位随机数 (例如: BL202512290001234)
     *
     * @return 流程实例流水号
     */
    private String generateProcessInstanceNo() {
        LocalDateTime now = LocalDateTime.now();
        String dateStr = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 生成6位随机数
        int randomNum = (int) (Math.random() * 1000000);
        return String.format("BL%s%06d", dateStr, randomNum);
    }

    @Override
    public String importBLProcessNodeData(MultipartFile file) {
        try {
            List<Map<Integer, String>> blProcessNodeData = readSheetData(file, 0);
            int count = processBLProcessNodeData(blProcessNodeData);
            return String.format("保理流程节点数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入保理流程节点数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理保理流程节点数据
     * 列: A-流程创建日期, B-流程创建时间, C-流程编号(流水号), D-流程名称, E-流程类型,
     * F-操作节点, G-签字意见, H-用户姓名, I-操作类型, J-接收日期, K-接收时间, L-操作日期, M-操作时间
     */
    private int processBLProcessNodeData(List<Map<Integer, String>> blProcessNodeData) {
        if (CollUtil.isEmpty(blProcessNodeData)) return 0;

        // 固定部门名称
        final String TARGET_DEPT_NAME = "国药融汇（上海）商业保理有限公司";

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss");
        List<OAProcessNodeDO> batchList = new ArrayList<>();

        // 预先加载目标部门下的所有用户到内存,建立姓名到oneId的映射
        Map<String, String> nameToOneIdMap = buildNameToOneIdMapByDept(TARGET_DEPT_NAME);
        log.info("从部门[{}]加载了{}个用户", TARGET_DEPT_NAME, nameToOneIdMap.size());

        int successCount = 0;
        int failCount = 0;

        // 先清空保理流程节点表(根据实际需求决定是否需要清空)
        // oaProcessNodeMapper.delete(null);

        for (Map<Integer, String> row : blProcessNodeData) {
            String name = row.get(7); // H列为用户姓名
            if (StrUtil.isBlank(name)) {
                log.warn("用户姓名为空，跳过");
                failCount++;
                continue;
            }

            // 从内存映射中获取oneId
            String oneId = nameToOneIdMap.get(name.trim());
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到匹配的用户: 姓名={}, 部门={}", name, TARGET_DEPT_NAME);
                failCount++;
                continue;
            }

            // 过滤掉操作类型为"提交"的记录
            String operateType = row.get(8);

            OAProcessNodeDO processNode = new OAProcessNodeDO();

            // A+B列-流程创建日期+流程创建时间
            String processCreateDateStr = row.get(0);
            String processCreateTimeStr = row.get(1);
            if (isNotNullOrEmpty(processCreateDateStr) && isNotNullOrEmpty(processCreateTimeStr)) {
                try {
                    String dateTimeStr = processCreateDateStr + " " + processCreateTimeStr;
                    processNode.setProcessCreateTime(LocalDateTime.parse(dateTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析流程创建时间失败: {} {}", processCreateDateStr, processCreateTimeStr);
                }
            }

            processNode.setProcessNo(row.get(2));       // C列-流程编号(流水号)
            processNode.setProcessName(row.get(3));     // D列-流程名称
            processNode.setProcessType(row.get(4));     // E列-流程类型
            processNode.setOperateNode(row.get(5));     // F列-操作节点
            processNode.setSignOpinion(row.get(6));     // G列-签字意见
            processNode.setOneId(oneId);                // H列-用户OneID(根据姓名和部门匹配得到)
            processNode.setOperateType(row.get(8));     // I列-操作类型

            // J+K列-接收日期+接收时间
            String receiveDateStr = row.get(9);
            String receiveTimeStr = row.get(10);
            if (isNotNullOrEmpty(receiveDateStr) && isNotNullOrEmpty(receiveTimeStr)) {
                try {
                    String dateTimeStr = receiveDateStr + " " + receiveTimeStr;
                    processNode.setReceiveTime(LocalDateTime.parse(dateTimeStr, dateTimeFormatter));
                } catch (Exception e) {
                    log.info("解析接收时间失败: {} {}", receiveDateStr, receiveTimeStr);
                }
            }

            // L+M列-操作日期+操作时间
            String operateDateStr = row.get(11);
            String operateTimeStr = row.get(12);
            if (isNotNullOrEmpty(operateDateStr) && isNotNullOrEmpty(operateTimeStr)) {
                try {
                    String dateTimeStr = operateDateStr + " " + operateTimeStr;
                    LocalDateTime operateTime = LocalDateTime.parse(dateTimeStr, dateTimeFormatter);
                    processNode.setOperateTime(operateTime);

                    // 计算审批时长（小时）
                    LocalDateTime receiveTime = processNode.getReceiveTime();
                    if (receiveTime != null) {
                        Double approveDuration = calculateApproveDuration(receiveTime, operateTime);
                        processNode.setApproveDuration(approveDuration);
                    }
                } catch (Exception e) {
                    log.info("解析操作时间失败: {} {}", operateDateStr, operateTimeStr);
                }
            }

            batchList.add(processNode);
            successCount++;
        }

        // 批量插入（分批处理，每批1000条）
        if (CollUtil.isNotEmpty(batchList)) {
            int batchSize = 1000;
            int totalSize = batchList.size();
            int batchCount = (totalSize + batchSize - 1) / batchSize;

            log.info("开始分批插入保理流程节点数据: 总数={}, 每批={}, 批次数={}", totalSize, batchSize, batchCount);

            for (int i = 0; i < batchCount; i++) {
                int fromIndex = i * batchSize;
                int toIndex = Math.min(fromIndex + batchSize, totalSize);
                List<OAProcessNodeDO> subList = batchList.subList(fromIndex, toIndex);

                oaProcessNodeMapper.insert(subList);
                log.info("已插入第{}/{}批, 本批数量={}, 累计进度={}/{}",
                        i + 1, batchCount, subList.size(), toIndex, totalSize);
            }
        }

        log.info("保理流程节点数据处理完成: 成功{}条,失败{}条", successCount, failCount);
        return batchList.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importOaTripCountData(MultipartFile file) {
        try {
            List<Map<Integer, String>> tripCountData = readSheetData(file, 0);
            int count = processOaTripCountData(tripCountData);
            return String.format("OA出差次数数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入OA出差次数数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理OA出差次数数据
     * 列: A-工号, B-出差次数
     */
    private int processOaTripCountData(List<Map<Integer, String>> tripCountData) {
        if (CollUtil.isEmpty(tripCountData)) return 0;

        // 预先加载所有用户的工号到oneId映射，减少数据库查询
        Map<String, String> workNoToOneIdMap = buildWorkNoToOneIdMap();
        log.info("加载了{}个用户的工号映射", workNoToOneIdMap.size());

        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : tripCountData) {
            String workNo = row.get(0);      // A列-工号
            String countStr = row.get(1);    // B列-出差次数

            if (StrUtil.isBlank(workNo)) {
                log.warn("工号为空，跳过");
                failCount++;
                continue;
            }

            // 从内存映射中获取oneId
            String oneId = workNoToOneIdMap.get(workNo);
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到工号对应的用户: workNo={}", workNo);
                failCount++;
                continue;
            }

            // 获取或创建缓存对象
            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });

            // 设置出差次数
            cache.setTravelCount(parseIntSafe(countStr));
            successCount++;
        }

        // 保存或更新到数据库
        int upsertCount = upsertUserReportCache(cacheMap);
        log.info("OA出差次数数据处理完成: 成功{}条,失败{}条", successCount, failCount);
        return upsertCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importQywxChatCountData(MultipartFile file) {
        try {
            List<Map<Integer, String>> chatCountData = readSheetData(file, 0);
            int count = processQywxChatCountData(chatCountData);
            return String.format("企微聊天人数数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入企微聊天人数数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理企微聊天人数数据
     * 列: A-OneID, F-聊天人数
     */
    private int processQywxChatCountData(List<Map<Integer, String>> chatCountData) {
        if (CollUtil.isEmpty(chatCountData)) return 0;

        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : chatCountData) {
            String rawOneId = row.get(0);    // A列-OneID
            String countStr = row.get(5);    // F列-聊天人数（索引为5）

            if (StrUtil.isBlank(rawOneId)) {
                log.warn("OneID为空，跳过");
                failCount++;
                continue;
            }

            // 解析OneID（处理科学计数法等情况）
            String oneId = parseOneId(rawOneId);

            // 获取或创建缓存对象
            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });

            // 设置企微聊天人数
            cache.setQywxChatNum(parseIntSafe(countStr));
            successCount++;
        }

        // 保存或更新到数据库
        int upsertCount = upsertUserReportCache(cacheMap);
        log.info("企微聊天人数数据处理完成: 成功{}条,失败{}条", successCount, failCount);
        return upsertCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importDevopsSystemCountData(MultipartFile file) {
        try {
            List<Map<Integer, String>> systemCountData = readSheetData(file, 0);
            int count = processDevopsSystemCountData(systemCountData);
            return String.format("DevOps系统数数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入DevOps系统数数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理DevOps系统数数据
     * 列: A-域账号(userCode), B-系统数
     */
    private int processDevopsSystemCountData(List<Map<Integer, String>> systemCountData) {
        if (CollUtil.isEmpty(systemCountData)) return 0;

        // 预先加载所有用户的userCode到oneId映射，减少数据库查询
        Map<String, String> userCodeToOneIdMap = buildAccountIDToOneIdMap();
        log.info("加载了{}个用户的域账号映射", userCodeToOneIdMap.size());

        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (Map<Integer, String> row : systemCountData) {
            String userCode = row.get(0);    // A列-域账号
            String countStr = row.get(1);    // B列-系统数

            if (StrUtil.isBlank(userCode)) {
                log.warn("域账号为空，跳过");
                failCount++;
                continue;
            }

            // 从内存映射中获取oneId
            String oneId = userCodeToOneIdMap.get(userCode);
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到域账号对应的用户: userCode={}", userCode);
                failCount++;
                continue;
            }

            // 获取或创建缓存对象
            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });

            // 设置DevOps系统数
            cache.setDevopsSystemCount(parseIntSafe(countStr));
            successCount++;
        }

        // 保存或更新到数据库
        int upsertCount = upsertUserReportCache(cacheMap);
        log.info("DevOps系统数数据处理完成: 成功{}条,失败{}条", successCount, failCount);
        return upsertCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importUserJoinGroupDateData(MultipartFile file) {
        try {
            List<Map<Integer, String>> joinGroupData = readSheetData(file, 0);
            int count = processUserJoinGroupDateData(joinGroupData);
            return String.format("用户入组日期数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入用户入组日期数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理用户入组日期数据
     * 列: A-工号/域账号(userCode), B-姓名, C-入职日期(joinDate), D-入组日期(joinGroupDate)
     */
    private int processUserJoinGroupDateData(List<Map<Integer, String>> joinGroupData) {
        if (CollUtil.isEmpty(joinGroupData)) return 0;

        // 预先加载所有用户
        List<UserDO> allUsers = userMapper.selectList(new LambdaQueryWrapper<UserDO>().eq(UserDO::getStatus, 0));

        // 构建映射：工号 -> 用户，域账号 -> 用户，姓名 -> 用户列表
        Map<String, UserDO> workNoMap = new HashMap<>();
        Map<String, UserDO> userCodeMap = new HashMap<>();
        Map<String, List<UserDO>> nameMap = new HashMap<>();

        for (UserDO user : allUsers) {
            if (StrUtil.isNotBlank(user.getWorkNo())) {
                workNoMap.put(user.getWorkNo(), user);
            }
            if (StrUtil.isNotBlank(user.getUserCode())) {
                userCodeMap.put(user.getUserCode(), user);
            }
            if (StrUtil.isNotBlank(user.getUserName())) {
                nameMap.computeIfAbsent(user.getUserName(), k -> new ArrayList<>()).add(user);
            }
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        int successCount = 0;
        int failCount = 0;
        List<String> unmatchedRecords = new ArrayList<>();

        for (Map<Integer, String> row : joinGroupData) {
            String workNoOrUserCode = row.get(0);  // A列-工号或域账号
            String name = row.get(1);              // B列-姓名
            String joinDateStr = row.get(2);       // C列-入职日期
            String joinGroupDateStr = row.get(3);  // D列-入组日期

            if (StrUtil.isBlank(workNoOrUserCode) && StrUtil.isBlank(name)) {
                log.warn("工号/域账号和姓名都为空，跳过");
                continue;
            }

            // 解析入组日期
            LocalDate joinGroupDate = null;
            if (StrUtil.isNotBlank(joinGroupDateStr)) {
                try {
                    joinGroupDate = LocalDate.parse(joinGroupDateStr, dateFormatter);
                } catch (Exception e) {
                    log.warn("入组日期解析失败: {}", joinGroupDateStr);
                    failCount++;
                    unmatchedRecords.add(String.format("入组日期格式错误: 工号/域账号=%s, 姓名=%s, 入组日期=%s",
                            workNoOrUserCode, name, joinGroupDateStr));
                    continue;
                }
            }

            // 解析入职日期（用于校验）
            LocalDate joinDate = null;
            if (StrUtil.isNotBlank(joinDateStr)) {
                try {
                    joinDate = LocalDate.parse(joinDateStr, dateFormatter);
                } catch (Exception e) {
                    log.warn("入职日期解析失败: {}", joinDateStr);
                }
            }

            // 校验：入组日期不为空且小于入职日期才进行更新
            if (joinGroupDate == null) {
                log.debug("入组日期为空，跳过: 工号/域账号={}, 姓名={}", workNoOrUserCode, name);
                continue;
            }
            if (joinDate != null && !joinGroupDate.isBefore(joinDate)) {
                log.debug("入组日期不小于入职日期，跳过: 工号/域账号={}, 姓名={}, 入职日期={}, 入组日期={}",
                        workNoOrUserCode, name, joinDate, joinGroupDate);
                continue;
            }

            // 匹配用户：优先根据工号/域账号匹配，其次根据姓名匹配
            UserDO matchedUser = null;

            if (StrUtil.isNotBlank(workNoOrUserCode)) {
                // 先尝试工号匹配
                matchedUser = workNoMap.get(workNoOrUserCode);
                // 再尝试域账号匹配
                if (matchedUser == null) {
                    matchedUser = userCodeMap.get(workNoOrUserCode);
                }
            }

            // 如果还没匹配到，尝试用姓名匹配
            if (matchedUser == null && StrUtil.isNotBlank(name)) {
                List<UserDO> usersWithName = nameMap.get(name);
                if (CollUtil.isNotEmpty(usersWithName)) {
                    if (usersWithName.size() == 1) {
                        matchedUser = usersWithName.get(0);
                        log.debug("通过姓名匹配到用户: 姓名={}, oneId={}", name, matchedUser.getOneId());
                    } else {
                        log.warn("姓名匹配到多个用户，跳过: 姓名={}, 匹配数量={}", name, usersWithName.size());
                        failCount++;
                        unmatchedRecords.add(String.format("姓名匹配到多个用户: 工号/域账号=%s, 姓名=%s",
                                workNoOrUserCode, name));
                        continue;
                    }
                }
            }

            // 如果匹配不到用户，记录并跳过
            if (matchedUser == null) {
                log.warn("未找到匹配的用户: 工号/域账号={}, 姓名={}", workNoOrUserCode, name);
                failCount++;
                unmatchedRecords.add(String.format("未找到匹配用户: 工号/域账号=%s, 姓名=%s",
                        workNoOrUserCode, name));
                continue;
            }

            // 更新用户的joinGroupDate字段
            // 注意：这里假设UserDO已经添加了joinGroupDate字段，如果没有，需要先添加
            userMapper.update(null, new LambdaUpdateWrapper<UserDO>()
                    .eq(UserDO::getId, matchedUser.getId())
                    .set(UserDO::getJoinGroupDate, joinGroupDate)); // 暂时使用joinDate字段，实际应该是joinGroupDate

            log.debug("更新用户入组日期成功: oneId={}, 姓名={}, 入组日期={}",
                    matchedUser.getOneId(), matchedUser.getUserName(), joinGroupDate);
            successCount++;
        }

        // 打印未匹配的记录
        if (CollUtil.isNotEmpty(unmatchedRecords)) {
            log.warn("========== 未匹配的记录 ==========");
            unmatchedRecords.forEach(log::warn);
            log.warn("========== 共{}条未匹配 ==========", unmatchedRecords.size());
        }

        log.info("用户入组日期数据处理完成: 成功{}条, 失败{}条, 未匹配{}条", successCount, failCount, unmatchedRecords.size());
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importDevopsIdData(MultipartFile file) {
        try {
            List<Map<Integer, String>> devopsIdData = readSheetData(file, 0);
            int count = processDevopsIdData(devopsIdData);
            return String.format("DevOpsID数据导入成功! 共%d条", count);
        } catch (Exception e) {
            log.error("导入DevOpsID数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 处理DevOpsID数据
     * 列: A-DevOpsID, D-域账号(userCode)
     */
    private int processDevopsIdData(List<Map<Integer, String>> devopsIdData) {
        if (CollUtil.isEmpty(devopsIdData)) return 0;

        // 预先加载所有用户的userCode到oneId映射，减少数据库查询
        Map<String, String> userCodeToOneIdMap = buildAccountIDToOneIdMap();
        log.info("加载了{}个用户的域账号映射", userCodeToOneIdMap.size());

        Map<String, UserReportCacheDO> cacheMap = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> unmatchedRecords = new ArrayList<>();

        for (Map<Integer, String> row : devopsIdData) {
            String devopsId = row.get(0);    // A列-DevOpsID
            String userCode = row.get(3);    // D列-域账号

            if (StrUtil.isBlank(userCode)) {
                log.warn("域账号为空，跳过: devopsId={}", devopsId);
                unmatchedRecords.add(String.format("域账号为空: devopsId=%s", devopsId));
                failCount++;
                continue;
            }

            // 从内存映射中获取oneId
            String oneId = userCodeToOneIdMap.get(userCode);
            if (StrUtil.isBlank(oneId)) {
                log.warn("未找到域账号对应的用户: userCode={}, devopsId={}", userCode, devopsId);
                unmatchedRecords.add(String.format("未找到用户: userCode=%s, devopsId=%s", userCode, devopsId));
                failCount++;
                continue;
            }

            // 获取或创建缓存对象
            UserReportCacheDO cache = cacheMap.computeIfAbsent(oneId, k -> {
                UserReportCacheDO newData = new UserReportCacheDO();
                newData.setOneId(oneId);
                return newData;
            });

            // 设置DevOpsID
            cache.setDevopsId(devopsId);
            log.debug("设置DevOpsID成功: oneId={}, userCode={}, devopsId={}", oneId, userCode, devopsId);
            successCount++;
        }

        // 保存或更新到数据库
        int upsertCount = upsertUserReportCache(cacheMap);

        // 打印未匹配的记录
        if (CollUtil.isNotEmpty(unmatchedRecords)) {
            log.warn("========== 未匹配的记录 ==========");
            unmatchedRecords.forEach(log::warn);
            log.warn("========== 共{}条未匹配 ==========", unmatchedRecords.size());
        }

        log.info("DevOpsID数据处理完成: 成功{}条, 失败{}条, 实际更新{}条", successCount, failCount, upsertCount);
        return upsertCount;
    }
}
