package com.rosino.cm.effi.layer.client.third.impl;

import cn.hutool.core.util.IdUtil;
import com.flcloud.common.api.BaseResponse;
import com.rosino.cm.effi.layer.client.third.WecomAccessTokenClientService;
import com.rosino.cm.effi.layer.dal.config.BaseInterfProperties;
import com.spholdingfl.base.interf.facade.external.feign.dto.tools.wecom.common.WeComAccessTokenReqDTO;
import com.spholdingfl.base.interf.facade.external.feign.dto.tools.wecom.res.common.WeComAccessTokenResDTO;
import com.spholdingfl.base.interf.facade.external.feign.tools.wecom.InterfaceWeComCommonToolsClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-11 11:30
 * @Description：
 */
@Service
@Slf4j
public class WecomAccessTokenClientServiceImpl implements WecomAccessTokenClientService {

    @Autowired
    private InterfaceWeComCommonToolsClient wechatClient;

    @Autowired
    private BaseInterfProperties baseInterfProperties;

    @Override
    public WeComAccessTokenResDTO getWeComAccessTokenByAgentId(String agentId) {
        WeComAccessTokenReqDTO weComAccessTokenReqDTO = new WeComAccessTokenReqDTO() {{
            setAgentId(agentId);
            setDictCode(baseInterfProperties.getDictCode());
            setUuid(IdUtil.fastSimpleUUID());
            setIsCache(false);
            setGkDepartmentId(baseInterfProperties.getGkDepartmentId());
            setGkDepartmentName(baseInterfProperties.getGkDepartmentName());
            setGkUserId(baseInterfProperties.getGkUserId());
            setGkUserName(baseInterfProperties.getGkUserName());
            setSystemCode(baseInterfProperties.getSystemCode());
            setSystemCodeKey(baseInterfProperties.getSystemCodeKey());
        }};
        log.info("getWeComAccessTokenByAgentId request:{}", weComAccessTokenReqDTO);
        BaseResponse<WeComAccessTokenResDTO> weComAccessTokenResDTO = wechatClient.getWeComAccessTokenByAgentId(weComAccessTokenReqDTO);
        log.info("getWeComAccessTokenByAgentId response:{}", weComAccessTokenResDTO);
        return weComAccessTokenResDTO.getData();
    }


}
