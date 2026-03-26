package com.rosino.cm.effi.layer.client.bus;

import com.rosino.biz.mit.bus.common.dto.SyncDeptReqDTO;

import java.util.List;

public interface BusOrgClientService {
    List<SyncDeptReqDTO> getAllOrgList();
}
