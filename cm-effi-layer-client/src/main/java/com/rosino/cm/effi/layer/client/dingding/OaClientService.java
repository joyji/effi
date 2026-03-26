package com.rosino.cm.effi.layer.client.dingding;

import com.dingtalk.api.response.OapiProcessinstanceGetResponse;
import com.dingtalk.api.response.OapiV2UserGetResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface OaClientService {
    String getAccessToken();

    List<String> getProcessList(String processCode, LocalDateTime startTime, LocalDateTime endTime);

    OapiProcessinstanceGetResponse.ProcessInstanceTopVo getProcessinstance(String instanceId);

    OapiV2UserGetResponse.UserGetResponse getUserInfo(String uerId);

    String getDimissionUserInfo(String userId);
}
