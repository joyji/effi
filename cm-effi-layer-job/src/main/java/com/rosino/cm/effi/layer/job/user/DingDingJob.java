package com.rosino.cm.effi.layer.job.user;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.rosino.cm.effi.layer.client.dingding.OaClientService;
import com.rosino.cm.effi.layer.dal.config.DingDingProperties;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAbsenceDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserAbsenceMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-14 11:04
 * @Description：
 */
@Slf4j
@Component
public class DingDingJob {

    @Autowired
    private DingDingProperties dingDingProperties;

    @Autowired
    private OaClientService oaClientService;

    @Autowired
    private UserAbsenceMapper userAbsenceMapper;

    @Autowired
    private UserMapper userMapper;

    @XxlJob("dingdingJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始同步钉钉假单数据<<<<<");
        log.info(">>>>>开始同步钉钉假单数据<<<<<---{}", new Date());

        String param = XxlJobHelper.getJobParam(); // 获取参数
        log.info("参数：{}", param);
        JSONObject jsonObject = null;
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        try {
            // 判断参数是否为空
            if (param != null && !param.trim().isEmpty()) {
                try {
                    jsonObject = JSONObject.parseObject(param);
                } catch (Exception e) {
                    log.warn("参数解析失败，将使用默认时间范围: {}", e.getMessage());
                }
            }
            // 如果jsonObject为空或没有startTime/endTIme，则使用默认值
            if (jsonObject == null) {
                // 默认startTime为前1天
                startTime = LocalDate.now().minusDays(30).atStartOfDay();
                // 默认endTime为今天
                endTime = LocalDate.now().atStartOfDay();
            } else {
                // 使用LocalDate.parse()解析日期字符串
                LocalDate startLocalDate = LocalDate.parse(jsonObject.getString("startTime"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                LocalDate endLocalDate = LocalDate.parse(jsonObject.getString("endTime"),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                // 转换为LocalDateTime
                startTime = startLocalDate.atStartOfDay();
                endTime = endLocalDate.atStartOfDay();
                if (StringUtils.isNotBlank(jsonObject.getString("batch"))) {
                    batchUpdate(jsonObject.getString("batch"));
                }
            }


            log.info(">>>>>请假数据开始<<<<<---{}", new Date());
            List<String> processList = oaClientService.getProcessList(dingDingProperties.getLeaveProcessCode(), startTime, endTime);
            if (CollectionUtil.isNotEmpty(processList)) {
                for (String instanceId : processList) {
                    OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance = oaClientService.getProcessinstance(instanceId);
                    //处理请假数据
                    if ("agree".equalsIgnoreCase(processinstance.getResult()) && "COMPLETED".equalsIgnoreCase(processinstance.getStatus())) {
                        processLeaveData(instanceId, processinstance);
                    }

                }
            }

            log.info(">>>>>请假数据同步结束<<<<<---{},共处理{}条", new Date(), processList.size());

            log.info(">>>>>补卡数据开始<<<<<---{}", new Date());
            List<String> missProcessList = oaClientService.getProcessList(dingDingProperties.getMissProcessCode(), startTime, endTime);
            if (CollectionUtil.isNotEmpty(missProcessList)) {
                for (String instanceId : missProcessList) {
                    OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance = oaClientService.getProcessinstance(instanceId);
                    //处理请假数据
                    if ("agree".equalsIgnoreCase(processinstance.getResult()) && "COMPLETED".equalsIgnoreCase(processinstance.getStatus())) {
                        processMissData(instanceId, processinstance);
                    }

                }
            }
            log.info(">>>>>补卡数据同步结束<<<<<---{}", new Date());

            log.info(">>>>>调休数据开始<<<<<---{}", new Date());
            List<String> compensationProcessList = oaClientService.getProcessList(dingDingProperties.getCompensationProcessCode(), startTime, endTime);
            if (CollectionUtil.isNotEmpty(compensationProcessList)) {
                for (String instanceId : compensationProcessList) {
                    OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance = oaClientService.getProcessinstance(instanceId);
                    //处理请假数据
                    if ("agree".equalsIgnoreCase(processinstance.getResult()) && "COMPLETED".equalsIgnoreCase(processinstance.getStatus())) {
                        processCompensationData(instanceId, processinstance);
                    }
                }
            }

            log.info(">>>>>调休数据同步结束<<<<<---{}", new Date());


            log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> 结束钉钉假单数据<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<  {}", new Date());
            XxlJobHelper.log(">>>>>结束钉钉假单数据<<<<<");
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("钉钉假单数据异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }


    }

    @Transactional
    protected void batchUpdate(String batch) {
        List<UserAbsenceDO> userAbsenceDOS = userAbsenceMapper.selectList(new LambdaQueryWrapper<>());
        userAbsenceMapper.deleteDINGDING();
        userAbsenceDOS.forEach(userAbsenceDO -> {
            userAbsenceDO.setId(null);
            userAbsenceMapper.insert(userAbsenceDO);
        });
    }

    private void processCompensationData(String instanceId, OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance) {
        UserAbsenceDO userAbsenceDO = new UserAbsenceDO();
        UserAbsenceDO oa = userAbsenceMapper.selectByProcessId(instanceId, "DINGDING");
        if (oa == null) {
            try {
                String dingdingUserId = processinstance.getOriginatorUserid();
                OapiV2UserGetResponse.UserGetResponse userInfo = oaClientService.getUserInfo(dingdingUserId);
                if (userInfo == null) {
                    String name = oaClientService.getDimissionUserInfo(dingdingUserId);
                    userAbsenceDO.setUserName(name);
                } else {
                    String mobile = userInfo.getMobile();
                    UserDO userDO = userMapper.selectByMobile(mobile);
                    if (userDO != null) {
                        userAbsenceDO.setUserId(userDO.getUserCode());
                        userAbsenceDO.setUserName(userDO.getUserName());
                    } else {
                        userAbsenceDO.setUserName(userInfo.getName());
                    }
                }


                // 从表单组件值中提取调休时间
                List<OapiProcessinstanceGetResponse.FormComponentValueVo> formValues = processinstance.getFormComponentValues();
                for (OapiProcessinstanceGetResponse.FormComponentValueVo formValue : formValues) {
                    if ("DDHolidayField".equals(formValue.getComponentType())) {
                        String value = formValue.getValue();
                        // value 格式: "["2025-09-26 下午","2025-09-26 下午",0.5,"halfDay","调休","请假类型"]"
                        if (value != null && !value.isEmpty()) {
                            try {
                                // 解析JSON数组
                                JSONArray jsonArray = JSONArray.parseArray(value);
                                if (jsonArray.size() >= 2) {
                                    String startTimeStr = jsonArray.getString(0); // "2025-09-26 下午"
                                    String endTimeStr = jsonArray.getString(1);   // "2025-09-26 下午"

                                    // 解析开始时间和结束时间
                                    LocalDateTime startTime = parseInTime(startTimeStr);
                                    LocalDateTime endTime = parseLeaveTime(endTimeStr);
                                    userAbsenceDO.setStartTime(startTime);
                                    userAbsenceDO.setEndTime(endTime);
                                }
                            } catch (Exception e) {
                                log.error("解析调休时间失败: {}", e.getMessage(), e);
                            }
                        }
                        break;
                    }
                }
                userAbsenceDO.setAbsenceType("调休");
                userAbsenceDO.setClient("DINGDING");
                userAbsenceDO.setFlowKey(instanceId);
                userAbsenceMapper.insert(userAbsenceDO);
            } catch (Exception e) {
                log.error("处理调休数据失败: {}", e.getMessage(), e);
            }
        }
    }


    private void processMissData(String instanceId, OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance) {
        UserAbsenceDO userAbsenceDO = new UserAbsenceDO();
        UserAbsenceDO oa = userAbsenceMapper.selectByProcessId(instanceId, "DINGDING");
        if (oa == null) {
            try {
                String dingdingUserId = processinstance.getOriginatorUserid();
                OapiV2UserGetResponse.UserGetResponse userInfo = oaClientService.getUserInfo(dingdingUserId);
                if (userInfo == null) {
                    String name = oaClientService.getDimissionUserInfo(dingdingUserId);
                    userAbsenceDO.setUserName(name);
                } else {
                    String mobile = userInfo.getMobile();
                    UserDO userDO = userMapper.selectByMobile(mobile);
                    if (userDO != null) {
                        userAbsenceDO.setUserId(userDO.getUserCode());
                        userAbsenceDO.setUserName(userDO.getUserName());
                    } else {
                        userAbsenceDO.setUserName(userInfo.getName());
                    }
                }


                // 从表单组件值中提取补卡时间
                List<OapiProcessinstanceGetResponse.FormComponentValueVo> formValues = processinstance.getFormComponentValues();
                for (OapiProcessinstanceGetResponse.FormComponentValueVo formValue : formValues) {
                    // 处理DDBizSuite类型的补卡时间
                    if ("DDBizSuite".equals(formValue.getComponentType())) {
                        String value = formValue.getValue();
                        if (value != null && !value.isEmpty()) {

                            // 解析JSON数组
                            JSONArray jsonArray = JSONArray.parseArray(value);
                            if (jsonArray.size() > 0) {
                                JSONObject component = jsonArray.getJSONObject(0);
                                String componentValue = component.getString("value"); // "2025-06-23 12:00"
                                if (componentValue != null) {
                                    LocalDateTime missTime = LocalDateTime.parse(componentValue,
                                            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                                    LocalDateTime time = missTime.toLocalDate().atStartOfDay();
                                    userAbsenceDO.setStartTime(time);
                                    userAbsenceDO.setEndTime(missTime);
                                }
                            }

                        }
                        break;
                    }
                }
                userAbsenceDO.setAbsenceType("补签卡");
                userAbsenceDO.setClient("DINGDING");
                userAbsenceDO.setFlowKey(instanceId);
                userAbsenceMapper.insert(userAbsenceDO);
            } catch (Exception e) {
                log.error("解析补卡时间失败: {}", e.getMessage(), e);
            }
        }
    }


    private void processLeaveData(String instanceId, OapiProcessinstanceGetResponse.ProcessInstanceTopVo processinstance) {
        UserAbsenceDO userAbsenceDO = new UserAbsenceDO();
        UserAbsenceDO oa = userAbsenceMapper.selectByProcessId(instanceId, "DINGDING");
        if (oa == null) {
            try {
                String dingdingUserId = processinstance.getOriginatorUserid();
                OapiV2UserGetResponse.UserGetResponse userInfo = oaClientService.getUserInfo(dingdingUserId);
                if (userInfo == null) {
                    String name = oaClientService.getDimissionUserInfo(dingdingUserId);
                    userAbsenceDO.setUserName(name);
                } else {
                    String mobile = userInfo.getMobile();
                    UserDO userDO = userMapper.selectByMobile(mobile);
                    if (userDO != null) {
                        userAbsenceDO.setUserId(userDO.getUserCode());
                        userAbsenceDO.setUserName(userDO.getUserName());
                    } else {
                        userAbsenceDO.setUserName(userInfo.getName());
                    }
                }

                // 从表单组件值中提取请假时间
                List<OapiProcessinstanceGetResponse.FormComponentValueVo> formValues = processinstance.getFormComponentValues();
                for (OapiProcessinstanceGetResponse.FormComponentValueVo formValue : formValues) {
                    if ("DDHolidayField".equals(formValue.getComponentType())) {
                        String value = formValue.getValue();
                        // value 格式: "["2025-07-01 上午","2025-07-04 上午",3.5,"halfDay","事假","请假类型"]"
                        if (value != null && !value.isEmpty()) {

                            // 解析JSON数组
                            JSONArray jsonArray = JSONArray.parseArray(value);
                            if (jsonArray.size() >= 2) {
                                String startTimeStr = jsonArray.getString(0); // "2025-07-01 上午"
                                String endTimeStr = jsonArray.getString(1);   // "2025-07-04 上午"

                                // 解析开始时间和结束时间
                                LocalDateTime startTime = parseInTime(startTimeStr);
                                LocalDateTime endTime = parseLeaveTime(endTimeStr);
                                userAbsenceDO.setAbsenceType(jsonArray.getString(4));
                                userAbsenceDO.setStartTime(startTime);
                                userAbsenceDO.setEndTime(endTime);
                            }

                        }
                        break;
                    }
                }
                userAbsenceDO.setClient("DINGDING");
                userAbsenceDO.setFlowKey(instanceId);
                userAbsenceMapper.insert(userAbsenceDO);
            } catch (Exception e) {
                log.error("解析请假时间失败: {}", e.getMessage(), e);
            }
        }

    }

    // 解析请假时间字符串
    private LocalDateTime parseInTime(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) {
            return null;
        }

        try {
            // 处理 "2025-07-01 上午" 格式
            String[] parts = timeStr.split(" ");
            if (parts.length == 2) {
                LocalDate date = LocalDate.parse(parts[0]);
                // 根据上午/下午设置具体时间
                if ("上午".equals(parts[1])) {
                    return date.atTime(9, 0); // 上午9点
                } else if ("下午".equals(parts[1])) {
                    return date.atTime(13, 0); // 下午2点
                }
            }
        } catch (Exception e) {
            log.error("解析时间字符串失败: {}", timeStr, e);
        }

        return null;
    }

    // 解析请假时间字符串
    private LocalDateTime parseLeaveTime(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) {
            return null;
        }

        try {
            // 处理 "2025-07-01 上午" 格式
            String[] parts = timeStr.split(" ");
            if (parts.length == 2) {
                LocalDate date = LocalDate.parse(parts[0]);
                // 根据上午/下午设置具体时间
                if ("上午".equals(parts[1])) {
                    return date.atTime(12, 0); // 上午9点
                } else if ("下午".equals(parts[1])) {
                    return date.atTime(17, 30); // 下午2点
                }
            }
        } catch (Exception e) {
            log.error("解析时间字符串失败: {}", timeStr, e);
        }

        return null;
    }
}
