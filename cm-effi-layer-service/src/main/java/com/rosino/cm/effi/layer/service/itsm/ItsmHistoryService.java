package com.rosino.cm.effi.layer.service.itsm;

import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmHistoryDO;

import java.util.List;

public interface ItsmHistoryService {
    List<ItsmHistoryDO> selectByRequestIds(List<String> requestIds);
}
