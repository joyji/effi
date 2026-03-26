package com.rosino.cm.effi.layer.client.bus;

import com.rosino.biz.mit.bus.common.dto.SyncPostReqDTO;

import java.util.List;

public interface BusPostClientService {
    List<SyncPostReqDTO> getAllOrgList();
}
