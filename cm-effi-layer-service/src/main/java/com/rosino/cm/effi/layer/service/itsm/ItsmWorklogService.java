package com.rosino.cm.effi.layer.service.itsm;

import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmWorklogDO;

import java.util.List;

public interface ItsmWorklogService {
    List<ItsmWorklogDO> selectByRequestIds(List<String> requestIds);
}
