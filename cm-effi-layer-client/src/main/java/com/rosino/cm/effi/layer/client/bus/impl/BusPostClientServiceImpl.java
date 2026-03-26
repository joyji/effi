package com.rosino.cm.effi.layer.client.bus.impl;

import com.rosino.biz.mit.bus.common.dto.SyncPostReqDTO;
import com.rosino.biz.mit.bus.facade.oneID.OneIDApi;
import com.rosino.cm.effi.layer.client.bus.BusPostClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-23 14:19
 * @Description：
 */
@Service
@Slf4j
public class BusPostClientServiceImpl implements BusPostClientService {


    @Autowired
    private OneIDApi oneIDApi;

    @Override
    public List<SyncPostReqDTO> getAllOrgList(){
        List<SyncPostReqDTO> jobList = oneIDApi.getAllPost();
        log.info(">>>>>获取岗位列表成功<<<<<,共计{}条",jobList.size());
        return jobList;
    }

}
