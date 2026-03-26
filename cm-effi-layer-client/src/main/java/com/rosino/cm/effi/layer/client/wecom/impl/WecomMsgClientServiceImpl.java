package com.rosino.cm.effi.layer.client.wecom.impl;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.wecom.common.dto.tencent.WecomMarkDownMsgReqDTO;
import com.rosino.biz.mit.wecom.facade.msg.WecomMsgApi;
import com.rosino.cm.effi.layer.client.wecom.WecomMsgClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-18 14:44
 * @Description：
 */
@Service
@Slf4j
public class WecomMsgClientServiceImpl implements WecomMsgClientService {

    @Autowired
    private WecomMsgApi wecomMsgApi;

    @Override
    public void sendMarkDownMsg(WecomMarkDownMsgReqDTO msg) {
        CommonResult<Boolean> result = wecomMsgApi.sendMarkDownMsg(msg);
        log.info("发送企微Markdown消息结果：{}", result, msg);
    }

}
