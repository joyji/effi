package com.rosino.cm.effi.layer.client.third;

import com.spholdingfl.base.interf.facade.external.feign.dto.tools.wecom.res.common.WeComAccessTokenResDTO;

public interface WecomAccessTokenClientService {
    WeComAccessTokenResDTO getWeComAccessTokenByAgentId(String agentId);
}
