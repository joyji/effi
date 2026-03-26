package com.rosino.cm.effi.layer.client.bus.impl;

import com.rosino.biz.mit.bus.common.dto.SyncDeptReqDTO;
import com.rosino.biz.mit.bus.facade.oneID.OneIDApi;
import com.rosino.cm.effi.layer.client.bus.BusOrgClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-23 10:28
 * @Description：
 */
@Service
@Slf4j
public class BusOrgClientServiceImpl implements BusOrgClientService {

    @Autowired
    private OneIDApi oneIDApi;

    @Override
    public List<SyncDeptReqDTO> getAllOrgList(){
        List<SyncDeptReqDTO> dept = oneIDApi.getDept();
        log.info(">>>>>获取部门列表成功<<<<<,共计{}条",dept.size());
        return dept;
    }
}
