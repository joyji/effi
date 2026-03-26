package com.rosino.cm.effi.layer.service.itsm;

import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmBugDO;

import java.util.List;

public interface ItsmBugService {
    List<ItsmBugDO> selectByRequestIds(List<String> requestIds);
}
