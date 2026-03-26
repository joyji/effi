package com.rosino.cm.effi.layer.client.itsm.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.rosino.cm.effi.layer.client.itsm.ItsmClientService;
import com.rosino.cm.effi.layer.client.itsm.config.ItsmConfig;
import com.rosino.cm.effi.layer.client.itsm.vo.ItsmRequestsResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ItsmClientServiceImpl extends AbstractItsmApiReqService implements ItsmClientService {
    @Autowired
    private ItsmConfig itsmConfig;

    @Override
    public ItsmRequestsResp requests(Map<String, String> params) {
        String resp = this.sendGetRequest(params, itsmConfig.getApiRequestsUrl());
        return JSONUtil.toBean(resp, ItsmRequestsResp.class);
    }

    @Override
    public String requestDetail(Map<String, String> params, String requestId) {
        String resp = this.sendGetRequest(params, StrUtil.format(itsmConfig.getApiRequestDetailUrl(), requestId));
        return resp;
    }

    @Override
    public String requestHistory(Map<String, String> params, String requestId) {
        Map<String, String> headers = new HashMap<>(){
            {
                put("Accept-Language", "zh-CN,zh;q=0.9");
            }
        };
        return this.sendGetRequest(params, headers, StrUtil.format(itsmConfig.getApiRequestHistoryUrl(), requestId));
    }

    @Override
    public String requestWorklogs(Map<String, String> params, String requestId) {
        return this.sendGetRequest(params, StrUtil.format(itsmConfig.getApiRequestWorklogUrl(), requestId));
    }
}
