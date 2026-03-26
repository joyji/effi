package com.rosino.cm.effi.layer.service.itsm;

import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmRecordDO;

import java.util.List;

public interface ItsmRecordService {
    List<ItsmRecordDO> selectByRequestIds(List<String> requestIds);
}
