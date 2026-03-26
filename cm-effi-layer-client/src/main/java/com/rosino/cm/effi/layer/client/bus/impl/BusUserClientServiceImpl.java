package com.rosino.cm.effi.layer.client.bus.impl;

import com.rosino.biz.mit.bus.common.vo.OneIDUserRespVO;
import com.rosino.biz.mit.bus.facade.oneID.OneIDApi;
import com.rosino.cm.effi.layer.client.bus.BusUserClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-03 14:24
 * @Description：
 */
@Service
@Slf4j
public class BusUserClientServiceImpl implements BusUserClientService {

    @Autowired
    private OneIDApi oneIDApi;

    @Override
    public List<OneIDUserRespVO> getAllUserList(){
        List<OneIDUserRespVO> userList = oneIDApi.getAllUser();
        log.info(">>>>>获取用户列表成功<<<<<,共计{}条",userList.size());
        return userList;
    }
}
