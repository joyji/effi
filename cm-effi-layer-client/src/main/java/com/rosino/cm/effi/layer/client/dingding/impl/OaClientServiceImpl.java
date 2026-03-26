package com.rosino.cm.effi.layer.client.dingding.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiProcessinstanceGetRequest;
import com.dingtalk.api.request.OapiProcessinstanceListidsRequest;
import com.dingtalk.api.request.OapiV2UserGetRequest;
import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.dingtalk.api.response.OapiProcessinstanceListidsResponse;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.rosino.biz.mit.framework.common.util.http.HttpUtils;
import com.rosino.cm.effi.layer.client.dingding.OaClientService;
import com.rosino.cm.effi.layer.dal.config.DingDingProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-03 19:17
 * @Description：
 */
@Service
@Slf4j
public class OaClientServiceImpl implements OaClientService {

    @Autowired
    private DingDingProperties dingDingProperties;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public String getAccessToken() {

        String token = stringRedisTemplate.opsForValue().get("dingding:access_token");
        if (token != null) {
            return token;
        }

        try {
            // 使用新版API获取access_token
            String url = "https://api.dingtalk.com/v1.0/oauth2/accessToken";
            JSONObject params = new JSONObject();
            params.put("appKey", dingDingProperties.getAppKey());
            params.put("appSecret", dingDingProperties.getAppSecret());

            String responseStr = HttpUtil.post(url, params.toJSONString());
            JSONObject response = JSONObject.parseObject(responseStr);

            if (response.containsKey("accessToken")) {
                String accessToken = response.getString("accessToken");
                Long expireIn = response.getLong("expireIn");
                // 将token存入Redis缓存
                stringRedisTemplate.opsForValue().set("dingding:access_token",
                        accessToken, expireIn - 60, TimeUnit.SECONDS);
                return accessToken;
            }
        } catch (Exception e) {
            log.error("获取access_token失败", e);
        }
        return null;
    }

    @Override
    public List<String> getProcessList(String processCode, LocalDateTime startTime, LocalDateTime endTime) {
        List<String> allInstanceIds = new ArrayList<>();
        String token = getAccessToken();
        Long cursor = 0L;
        Long size = 10L;

        try {
            do {
                DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/listids");
                OapiProcessinstanceListidsRequest req = new OapiProcessinstanceListidsRequest();
                req.setProcessCode(processCode);
                req.setStartTime(startTime.toInstant(ZoneOffset.UTC).toEpochMilli());
                req.setEndTime(endTime.toInstant(ZoneOffset.UTC).toEpochMilli());
                req.setSize(size);
                req.setCursor(cursor);

                OapiProcessinstanceListidsResponse response = client.execute(req, token);

                if (response == null || !response.isSuccess()) {
                    log.error("获取审批实例列表失败 response:{}", response);
                    break;
                }

                // 添加当前页的实例ID
                if (response.getResult() != null && response.getResult().getList() != null) {
                    allInstanceIds.addAll(response.getResult().getList());
                }

                // 更新游标，准备下一页
                if (response.getResult() != null) {
                    cursor = response.getResult().getNextCursor();
                }

            } while (cursor != null);

        } catch (Exception e) {
            log.error("获取审批实例列表失败", e);
        }

        return allInstanceIds;
    }

    @Override
    public OapiProcessinstanceGetResponse.ProcessInstanceTopVo getProcessinstance(String instanceId) {
        String token = getAccessToken();
        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/processinstance/get");
        OapiProcessinstanceGetRequest req = new OapiProcessinstanceGetRequest();
        req.setProcessInstanceId(instanceId);
        try {
            OapiProcessinstanceGetResponse rsp = client.execute(req, token);
            if (!rsp.isSuccess()) {
                log.error("获取审批详情失败 response:{}", rsp);
            }

            return rsp.getProcessInstance();
        } catch (Exception e) {
            log.error("获取审批详情失败", e);
        }
        return null;
    }

    @Override
    public OapiV2UserGetResponse.UserGetResponse getUserInfo(String uerId) {
        String token = getAccessToken();
        try {
            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/get");
            OapiV2UserGetRequest req = new OapiV2UserGetRequest();
            req.setUserid(uerId);
            req.setLanguage("zh_CN");
            OapiV2UserGetResponse rsp = client.execute(req, token);
            return rsp.getResult();
        } catch (Exception e) {
            log.error("获取用户详情失败", e);
        }
        return null;
    }

    @Override
    public String getDimissionUserInfo(String userId) {
        String token = getAccessToken();
        try {
            // 使用钉钉离职员工信息API
            String url = "https://api.dingtalk.com/v1.0/hrm/employees/dimissionInfos";
            JSONObject params = new JSONObject();
            params.put("userIdList", "[\"" + userId + "\"]");

            // 设置请求头
            HashMap<String, String> headers = new HashMap<>();
            headers.put("x-acs-dingtalk-access-token", token);
            headers.put("Content-Type", "application/json");

            String responseStr = HttpUtils.get(url + "?userIdList=[\"" + userId + "\"]", headers);
            JSONObject response = JSONObject.parseObject(responseStr);

            // 解析返回结果，提取姓名
            if (response.containsKey("result") && response.getJSONArray("result").size() > 0) {
                JSONObject userInfo = response.getJSONArray("result").getJSONObject(0);
                if (userInfo.containsKey("name")) {
                    return userInfo.getString("name");
                }
            }
        } catch (Exception e) {
            log.error("获取离职用户详情失败", e);
        }
        return null;
    }


}
