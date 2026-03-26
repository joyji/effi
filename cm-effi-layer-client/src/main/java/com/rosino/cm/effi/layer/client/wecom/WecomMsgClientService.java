package com.rosino.cm.effi.layer.client.wecom;

import com.rosino.biz.mit.wecom.common.dto.tencent.WecomMarkDownMsgReqDTO;

public interface WecomMsgClientService {
    void sendMarkDownMsg(WecomMarkDownMsgReqDTO msg);
}