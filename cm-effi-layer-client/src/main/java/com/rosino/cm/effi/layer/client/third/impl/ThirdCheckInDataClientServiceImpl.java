package com.rosino.cm.effi.layer.client.third.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.flcloud.common.api.BaseResponse;
import com.rosino.cm.effi.layer.client.third.ThirdCheckInDataClientService;
import com.rosino.cm.effi.layer.dal.config.BaseInterfProperties;
import com.spholdingfl.base.interf.facade.external.feign.dto.BaseRequestDto;
import com.spholdingfl.base.interf.facade.external.feign.dto.internal.checkin.ShrCheckInInfoDTO;
import com.spholdingfl.base.interf.facade.external.feign.dto.internal.checkin.req.ShrCheckInInfoReqDTO;
import com.spholdingfl.base.interf.facade.internal.feign.checkin.ShrCheckInInternalClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-22 13:32
 * @Description：
 */
@Service
@Slf4j
public class ThirdCheckInDataClientServiceImpl implements ThirdCheckInDataClientService {

    @Autowired
    private ShrCheckInInternalClient shrCheckInInternalClient;

    @Autowired
    private BaseInterfProperties baseInterfProperties;

    @Override
    public List<ShrCheckInInfoDTO> getUserCheckInDataByDate(List<Long> oneId, String startDate, String endDate) {
        ShrCheckInInfoReqDTO reqDTO = new ShrCheckInInfoReqDTO();
        reqDTO.setUserIds(oneId);
        reqDTO.setStartDate(startDate);
        reqDTO.setEndDate(endDate);
        List<ShrCheckInInfoDTO> data = null;
        setPublicRequest(reqDTO);

        log.info("ShrCheckInInfoReqDTO:{}", JSON.toJSONString(reqDTO));
        BaseResponse<List<ShrCheckInInfoDTO>> response = shrCheckInInternalClient.getShrCheckInInfos(reqDTO);
        log.info("ThirdCheckInDataClientServiceImpl getUserCheckInDataByDate  response:{}", response);
        if ("00000000".equals(response.getCode())) {
            data = response.getData();
        } else {
            log.error("ThirdCheckInDataClientServiceImpl getUserCheckInDataByDate   异常:{}", response.getMsg());
            throw new RuntimeException(response.getMsg());
        }

        return data;
    }


    private void setPublicRequest(BaseRequestDto requestDto) {
        //获取当前登录角色
        requestDto.setSystemCode(baseInterfProperties.getSystemCode());
        requestDto.setDictCode(baseInterfProperties.getDictCode());
        requestDto.setGkDepartmentId(baseInterfProperties.getGkDepartmentId());
        requestDto.setGkDepartmentName(baseInterfProperties.getGkDepartmentName());
        requestDto.setGkUserId(baseInterfProperties.getGkUserId());
        requestDto.setGkUserName(baseInterfProperties.getGkUserName());
        requestDto.setSystemCodeKey(baseInterfProperties.getSystemCodeKey());
        requestDto.setUuid(IdUtil.fastSimpleUUID());
        requestDto.setIsCache(false);
    }
}
