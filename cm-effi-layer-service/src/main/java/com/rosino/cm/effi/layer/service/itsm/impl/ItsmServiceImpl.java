package com.rosino.cm.effi.layer.service.itsm.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.rosino.cm.effi.layer.client.itsm.ItsmClientService;
import com.rosino.cm.effi.layer.client.itsm.config.ItsmConfig;
import com.rosino.cm.effi.layer.client.itsm.vo.ItsmRequestsResp;
import com.rosino.cm.effi.layer.common.enums.ItsmHistoryCategoryEnum;
import com.rosino.cm.effi.layer.common.utils.JsonUtil;
import com.rosino.cm.effi.layer.common.utils.ObjectComparisonUtil;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmBugDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmHistoryDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmWorklogDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmBugMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmHistoryMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmRecordMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmWorklogMapper;
import com.rosino.cm.effi.layer.service.itsm.ItsmBugService;
import com.rosino.cm.effi.layer.service.itsm.ItsmHistoryService;
import com.rosino.cm.effi.layer.service.itsm.ItsmRecordService;
import com.rosino.cm.effi.layer.service.itsm.ItsmService;
import com.rosino.cm.effi.layer.service.itsm.ItsmWorklogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ItsmServiceImpl implements ItsmService {

    @Autowired
    private ItsmClientService itsmClientService;
    @Autowired
    private ItsmConfig itsmConfig;
    @Autowired
    private ItsmBugMapper itsmBugMapper;
    @Autowired
    private ItsmRecordMapper itsmRecordMapper;
    @Autowired
    private ItsmWorklogMapper itsmWorklogMapper;
    @Autowired
    private ItsmHistoryMapper itsmHistoryMapper;
    @Autowired
    private ItsmBugService itsmBugService;
    @Autowired
    private ItsmRecordService itsmRecordService;
    @Autowired
    private ItsmHistoryService itsmHistoryService;
    @Autowired
    private ItsmWorklogService itsmWorklogService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;


    public static final String INPUT_DATA = "input_data";


    @Override
    public void dispatcher() {
        StopWatch stopWatch = StopWatch.create(IdUtil.fastUUID());
        try {
            stopWatch.start("ITSM 同步工单请求");
            if (StrUtil.isBlank(itsmConfig.getInputDataParam())) {
                throw new RuntimeException("未配置inputDataParam参数");
            }
            Map<String, String> params = new HashMap<>();
            params.put(INPUT_DATA, itsmConfig.getInputDataParam());
            ItsmRequestsResp requests = null;
            do {
                requests = itsmClientService.requests(params);
                if (requests == null || requests.getRequests() == null || requests.getRequests().isEmpty()) {
                    break;
                }

                // 批量查询详情
                ConcurrentHashMap<String, JSONArray> reqDetailsMap = new ConcurrentHashMap<>();
                List<CompletableFuture<Void>> futures2 = requests.getRequests()
                                                                 .stream()
                                                                 .map(request -> CompletableFuture.runAsync(() -> getAndSetSubcategory(request, reqDetailsMap), taskExecutor))
                                                                 .collect(Collectors.toList());
                CompletableFuture.allOf(futures2.toArray(new CompletableFuture[0])).join();

                // 批量查询数据及并发处理每个请求
                List<ItsmRecordDO> dbRecords = this.getRecordsByItsmRequestsResp(requests);
                List<ItsmBugDO> dbBugs = this.getBugsByItsmRequestsResp(requests);
                List<ItsmHistoryDO> dbHistorys = this.getHistorysByItsmRequestsResp(requests);
                List<ItsmWorklogDO> dbWorklogs = this.getWorklogsByItsmRequestsResp(requests);
                List<CompletableFuture<Void>> futures = requests.getRequests()
                                                                .stream()
                                                                .map(request -> CompletableFuture.runAsync(() -> processSingleRequest(request, reqDetailsMap.get(request.getId()), dbRecords, dbBugs, dbHistorys, dbWorklogs), taskExecutor))
                                                                .collect(Collectors.toList());
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();// 等待所有任务完成

                // 刷新下一页参数
                this.refreshPageParam(params);
            } while (requests != null && Optional.ofNullable(requests.getList_info()).map(ItsmRequestsResp.ListInfo::getHas_more_rows).orElse(false));
        } finally {
            stopWatch.stop();
            log.info("耗时：{}", stopWatch.prettyPrint(TimeUnit.MINUTES));
        }
    }

    private void getAndSetSubcategory(ItsmRequestsResp.RequestInfo request, ConcurrentHashMap<String, JSONArray> reqDetailsMap) {
        // 异步实现
        String detailResp = itsmClientService.requestDetail(Collections.EMPTY_MAP, request.getId());
        JSONArray reqDetails = (JSONArray) JSONPath.eval(detailResp, "$.request_detail");
        if (reqDetails.size() > 0) {
            request.setSubcategoryName(JsonUtil.getValOrElseNullByPath((JSONObject) reqDetails.get(0), "request.subcategory.name"));
        }
        reqDetailsMap.put(request.getId(), reqDetails);
    }

    /**
     * 处理单个请求
     */
    private void processSingleRequest(ItsmRequestsResp.RequestInfo request
                                    , JSONArray reqDetails
                                    , List<ItsmRecordDO> dbRecords
                                    , List<ItsmBugDO> dbBugs
                                    , List<ItsmHistoryDO> dbHistorys
                                    , List<ItsmWorklogDO> dbWorklogs) {
        try {
            if (this.isBug(request.getSubcategoryName())) {
                this.syncBug(request, reqDetails, dbBugs.stream().filter(t -> t.getRequestId().equals(request.getId())).toList());
                this.syncHistory(request, dbHistorys.stream()
                                                    .filter(t -> ItsmHistoryCategoryEnum.BUG.getValue().equals(t.getCategory()) && t.getRequestId().equals(request.getId()))
                                                    .collect(Collectors.toList()), ItsmHistoryCategoryEnum.BUG);
            } else {
                this.syncRecord(request, reqDetails, dbRecords.stream().filter(t -> t.getRequestId().equals(request.getId())).toList());
                this.syncHistory(request, dbHistorys.stream()
                                                    .filter(t -> ItsmHistoryCategoryEnum.RECORD.getValue().equals(t.getCategory()) && t.getRequestId().equals(request.getId()))
                                                    .collect(Collectors.toList()), ItsmHistoryCategoryEnum.RECORD);
                this.syncWorklogs(request, dbWorklogs.stream().filter(t -> t.getRequestId().equals(request.getId())).toList());
            }
        } catch (Exception e) {
            log.error("ITSM同步{}异常：{}", JSONObject.toJSONString(request), e);
        }
    }

    private void refreshPageParam(Map<String, String> params) {
        JSONObject oldParamValue = JSONObject.parseObject(params.get(INPUT_DATA));
        int newStartIndex = oldParamValue.getJSONObject("list_info").getIntValue("start_index")
                            + oldParamValue.getJSONObject("list_info").getIntValue("row_count");
        oldParamValue.getJSONObject("list_info").put("start_index", newStartIndex);
        params.put(INPUT_DATA, oldParamValue.toJSONString());
    }

    private List<ItsmWorklogDO> getWorklogsByItsmRequestsResp(ItsmRequestsResp requests) {
        List<String> requestIds = requests.getRequests().stream().map(ItsmRequestsResp.RequestInfo::getId).toList();
        return CollUtil.isNotEmpty(requestIds) ? itsmWorklogService.selectByRequestIds(requestIds) : Collections.emptyList();
    }

    private List<ItsmHistoryDO> getHistorysByItsmRequestsResp(ItsmRequestsResp requests) {
        List<String> requestIds = requests.getRequests().stream().map(ItsmRequestsResp.RequestInfo::getId).toList();
        return CollUtil.isNotEmpty(requestIds) ? itsmHistoryService.selectByRequestIds(requestIds) : Collections.emptyList();
    }

    private List<ItsmBugDO> getBugsByItsmRequestsResp(ItsmRequestsResp requests) {
        List<String> requestIds = requests.getRequests().stream().filter(t-> isBug(t.getSubcategoryName())).map(ItsmRequestsResp.RequestInfo::getId).toList();
        return CollUtil.isNotEmpty(requestIds) ? itsmBugService.selectByRequestIds(requestIds) : Collections.emptyList();
    }

    private List<ItsmRecordDO> getRecordsByItsmRequestsResp(ItsmRequestsResp requests) {
        List<String> requestIds = requests.getRequests().stream().filter(t-> !isBug(t.getSubcategoryName())).map(ItsmRequestsResp.RequestInfo::getId).toList();
        return CollUtil.isNotEmpty(requestIds) ? itsmRecordService.selectByRequestIds(requestIds) : Collections.emptyList();
    }

    /**
     * 判断是否是缺陷工单
     *
     * @param subcategoryName
     * @return
     */
    private boolean isBug(String subcategoryName) {
        if (StrUtil.isBlank(subcategoryName)) {
            return false;
        }
        String bugCategoryNames = itsmConfig.getBugCategoryNames();
        return Arrays.stream(bugCategoryNames.split(",")).anyMatch(name -> subcategoryName.contains(name));
    }

    @Override
    public void syncRecord(ItsmRequestsResp.RequestInfo request, JSONArray reqDetails, List<ItsmRecordDO> dbRecords) {
        if (ObjectUtil.isNotNull(reqDetails)) {
            // 假如该请求下的所有缺陷内容都一致，但凡有一个不一致的话，则将原来该请求下缺陷全部删除，以最新的为准
            List<ItsmRecordDO> tempNeedInserts = new ArrayList<>();
            for (int i = 0; i < reqDetails.size(); i++) {
                ItsmRecordDO bean = convertToItsmRecordDO(request, (JSONObject) reqDetails.get(i));
                tempNeedInserts.add(bean);
            }
            Boolean isAllSame = ObjectComparisonUtil.areObjectsEqual(tempNeedInserts, dbRecords, true, null);
            if (!isAllSame && CollUtil.isNotEmpty(tempNeedInserts)) {
                if (CollUtil.isNotEmpty(dbRecords)) {
                    itsmRecordMapper.realDeleteByIds(dbRecords.stream().map(ItsmRecordDO::getId).toList());
                }
                itsmRecordMapper.insert(tempNeedInserts);
            }
        }
    }

    private ItsmRecordDO convertToItsmRecordDO(ItsmRequestsResp.RequestInfo req, JSONObject detail) {
        ItsmRecordDO bean = new ItsmRecordDO();
        bean.setRequestId(req.getId());
        bean.setTitle(req.getSubject());
        bean.setStatus(Optional.ofNullable(req.getStatus()).map(ItsmRequestsResp.Status ::getName).orElse(null));
        if (ObjectUtil.isNotNull(req.getRequester())) {
            bean.setRequester(req.getRequester().getName());
            bean.setRequesterId(req.getRequester().getId());
            bean.setDepartment(Optional.ofNullable(req.getRequester().getDepartment()).map(ItsmRequestsResp.Department ::getName).orElse(null));
        }
        bean.setCategory(Optional.ofNullable(req.getCategory()).map(ItsmRequestsResp.Category ::getName).orElse( null));
        bean.setTemplate(Optional.ofNullable(req.getTemplate()).map(ItsmRequestsResp.Template ::getName).orElse( null));
        bean.setPriority(Optional.ofNullable(req.getPriority()).map(ItsmRequestsResp.Priority ::getName).orElse(null));
        JSONObject detailReq = (JSONObject) detail.get("request");
        bean.setSubcategory(JsonUtil.getValOrElseNullByPath(detailReq, "subcategory.name"));
        DateTime parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "resolved_time.value"));
        bean.setResolvedTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "due_by_time.value"));
        bean.setDueByTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "completed_time.value"));
        bean.setCompletedTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "first_response_due_by_time.value"));
        bean.setFirstResponseDueByTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "created_time.value"));
        bean.setCreateTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        bean.setCreator(JsonUtil.getValOrElseNullByPath(detailReq, "created_by.name"));
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "last_updated_time.value"));
        bean.setUpdateTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        return bean;
    }

    @Override
    public void syncBug(ItsmRequestsResp.RequestInfo request, JSONArray reqDetails, List<ItsmBugDO> dbBugs) {
        if (ObjectUtil.isNotNull(reqDetails)) {
            // 假如该请求下的所有缺陷内容都一致，但凡有一个不一致的话，则将原来该请求下缺陷全部删除，以最新的为准
            List<ItsmBugDO> tempNeedInserts = new ArrayList<>();
            for (int i = 0; i < reqDetails.size(); i++) {
                ItsmBugDO bean = convertToItsmBugDO(request, (JSONObject) reqDetails.get(i));
                tempNeedInserts.add(bean);
            }
            Boolean isAllSame = ObjectComparisonUtil.areObjectsEqual(tempNeedInserts, dbBugs, true, null);
            if (!isAllSame && CollUtil.isNotEmpty(tempNeedInserts)) {
                if (CollUtil.isNotEmpty(dbBugs)) {
                    itsmBugMapper.realDeleteByIds(dbBugs.stream().map(ItsmBugDO::getId).toList());
                }
                itsmBugMapper.insert(tempNeedInserts);
            }
        }
    }

    private ItsmBugDO convertToItsmBugDO(ItsmRequestsResp.RequestInfo req, JSONObject detail) {
        ItsmBugDO bean = new ItsmBugDO();
        bean.setRequestId(req.getId());
        bean.setTitle(req.getSubject());
        bean.setStatus(Optional.ofNullable(req.getStatus()).map(ItsmRequestsResp.Status ::getName).orElse(null));
        if (ObjectUtil.isNotNull(req.getRequester())) {
            bean.setRequester(req.getRequester().getName());
            bean.setRequesterId(req.getRequester().getId());
            bean.setDepartment(Optional.ofNullable(req.getRequester().getDepartment()).map(ItsmRequestsResp.Department ::getName).orElse(null));
        }
        bean.setDescription(req.getShort_description());
        bean.setCategory(Optional.ofNullable(req.getCategory()).map(ItsmRequestsResp.Category ::getName).orElse( null));
        bean.setTemplate(Optional.ofNullable(req.getTemplate()).map(ItsmRequestsResp.Template ::getName).orElse( null));
        JSONObject detailReq = (JSONObject) detail.get("request");
        bean.setSubcategory(JsonUtil.getValOrElseNullByPath(detailReq, "subcategory.name"));
        bean.setIssueCategory(JsonUtil.getValOrElseNullByPath(detailReq, "udf_fields.udf_pick_605"));
        bean.setSeverity(JsonUtil.getValOrElseNullByPath(detailReq, "udf_fields.udf_pick_604"));
        bean.setResolveVersion(JsonUtil.getValOrElseNullByPath(detailReq, "udf_fields.udf_sline_906"));
        bean.setBusinessSystem(JsonUtil.getValOrElseNullByPath(detailReq, "udf_fields.udf_pick_904"));
        bean.setIntroduceVersion(JsonUtil.getValOrElseNullByPath(detailReq, "udf_fields.udf_sline_905"));
        bean.setSubmittedBy(JsonUtil.getValOrElseNullByPath(detailReq, "resolution.submitted_by.name"));
        DateTime parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "resolution.submitted_on.display_value"));
        bean.setSubmittedTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        bean.setCauseAndSolution(JsonUtil.getValOrElseNullByPath(detailReq, "resolution.content"));
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "created_time.value"));
        bean.setCreateTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        bean.setCreator(JsonUtil.getValOrElseNullByPath(detailReq, "created_by.name"));
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(detailReq, "last_updated_time.value"));
        bean.setUpdateTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        return bean;
    }

    private List<ItsmHistoryDO> convertToItsmHistoryDO(ItsmRequestsResp.RequestInfo request, JSONObject history, String category) {
        List<ItsmHistoryDO> historyDOList = new ArrayList<>();
        JSONArray diffs = history.getJSONArray("diff");
        if (ObjectUtil.isNotNull(diffs)) {
            for (int i = 0; i < diffs.size(); i++) {
                JSONObject diff = (JSONObject) diffs.get(i);
                ItsmHistoryDO his = new ItsmHistoryDO();
                his.setRequestId(request.getId());
                his.setChangeItem(JsonUtil.getValOrElseNullByPath(diff, "field"));
                DateTime parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(history, "time.value"));
                his.setChangeTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
                his.setOperationId(JsonUtil.getValOrElseNullByPath(history, "id"));
                his.setOperationName(JsonUtil.getValOrElseNullByPath(history, "operation_name"));
                his.setPreviousValue(JsonUtil.getValOrElseNullByPath(diff, "previous_value"));
                his.setCurrentValue(JsonUtil.getValOrElseNullByPath(diff, "current_value"));
                his.setChangeBy(JsonUtil.getValOrElseNullByPath(history, "by.name"));
                his.setCategory(category);
                historyDOList.add(his);
            }
        }
        return historyDOList;
    }

    @Override
    public void syncHistory(ItsmRequestsResp.RequestInfo request, List<ItsmHistoryDO> dbHistorys, ItsmHistoryCategoryEnum category) {
        String historyResp = itsmClientService.requestHistory(Collections.EMPTY_MAP, request.getId());
        JSONArray eval = (JSONArray) JSONPath.eval(historyResp, "$.history");
        if (ObjectUtil.isNotNull(eval)) {
            // 假如该请求下的所有内容都一致，但凡有一个不一致的话，则将原来该请求下缺陷全部删除，以最新的为准
            List<ItsmHistoryDO> tempNeedInserts = new ArrayList<>();
            for (int i = 0; i < eval.size(); i++) {
                List<ItsmHistoryDO> historyList = convertToItsmHistoryDO(request, (JSONObject) eval.get(i), category.getValue());
                tempNeedInserts.addAll(historyList);
            }
            Boolean isAllSame = ObjectComparisonUtil.areObjectsEqual(tempNeedInserts, dbHistorys, true, null);
            if (!isAllSame && CollUtil.isNotEmpty(tempNeedInserts)) {
                if (CollUtil.isNotEmpty(dbHistorys)) {
                    itsmHistoryMapper.realDeleteByIds(dbHistorys.stream().map(ItsmHistoryDO::getId).toList());
                }
                itsmHistoryMapper.insert(tempNeedInserts);
            }
        }
    }

    @Override
    public void syncWorklogs(ItsmRequestsResp.RequestInfo request, List<ItsmWorklogDO> dbWorklogs) {
        String worklogsResp = itsmClientService.requestWorklogs(Collections.EMPTY_MAP, request.getId());
        JSONArray eval = (JSONArray) JSONPath.eval(worklogsResp, "$.worklogs");
        if (ObjectUtil.isNotNull(eval)) {
            List<ItsmWorklogDO> tempNeedInserts = new ArrayList<>();
            for (int i = 0; i < eval.size(); i++) {
                ItsmWorklogDO bean = convertToItsmWorklogDO(request, (JSONObject) eval.get(i));
                tempNeedInserts.add(bean);
            }
            Boolean isAllSame = ObjectComparisonUtil.areObjectsEqual(tempNeedInserts, dbWorklogs, true, null);
            if (!isAllSame && CollUtil.isNotEmpty(tempNeedInserts)) {
                if (CollUtil.isNotEmpty(dbWorklogs)) {
                    itsmWorklogMapper.realDeleteByIds(dbWorklogs.stream().map(ItsmWorklogDO::getId).toList());
                }
                itsmWorklogMapper.insert(tempNeedInserts);
            }
        }
    }

    private ItsmWorklogDO convertToItsmWorklogDO(ItsmRequestsResp.RequestInfo request, JSONObject worklog) {
        ItsmWorklogDO bean = new ItsmWorklogDO();
        bean.setRequestId(request.getId());
        bean.setOwnerName(JsonUtil.getValOrElseNullByPath(worklog, "owner.name"));
        DateTime parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(worklog, "start_time.value"));
        bean.setStartTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        parse = DateUtil.parse(JsonUtil.getValOrElseNullByPath(worklog, "end_time.value"));
        bean.setEndTime(ObjectUtil.isNotNull(parse) ? parse.toLocalDateTime() : null);
        bean.setSpentHour(JsonUtil.getValOrElseNullByPath(worklog, "time_spent.hours"));
        bean.setDescription(StrUtil.sub(JsonUtil.getValOrElseNullByPath(worklog, "description"), 0, 400));
        return bean;
    }
}
