package com.rosino.cm.effi.layer.client.itsm;

import com.rosino.cm.effi.layer.client.itsm.vo.ItsmRequestsResp;

import java.util.Map;

public interface ItsmClientService {
    ItsmRequestsResp requests(Map<String, String> params);

    String requestDetail(Map<String, String> params, String requestId);

    String requestHistory(Map<String, String> params, String requestId);

    String requestWorklogs(Map<String, String> params, String requestId);
}
