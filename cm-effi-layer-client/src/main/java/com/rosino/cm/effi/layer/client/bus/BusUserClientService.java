package com.rosino.cm.effi.layer.client.bus;

import com.rosino.biz.mit.bus.common.dto.SyncUserReqDTO;
import com.rosino.biz.mit.bus.common.vo.OneIDUserRespVO;

import java.util.List;

public interface BusUserClientService {
    List<OneIDUserRespVO> getAllUserList();
}
