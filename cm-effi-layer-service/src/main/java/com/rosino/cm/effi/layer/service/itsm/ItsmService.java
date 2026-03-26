package com.rosino.cm.effi.layer.service.itsm;

import com.alibaba.fastjson.JSONArray;
import com.rosino.cm.effi.layer.client.itsm.vo.ItsmRequestsResp;
import com.rosino.cm.effi.layer.common.enums.ItsmHistoryCategoryEnum;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmBugDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmHistoryDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmRecordDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmWorklogDO;

import java.util.List;

public interface ItsmService {
    void dispatcher();

    void syncRecord(ItsmRequestsResp.RequestInfo request, JSONArray reqDetails, List<ItsmRecordDO> dbRecords);

    void syncBug(ItsmRequestsResp.RequestInfo request, JSONArray reqDetails, List<ItsmBugDO> dbBugs);

    void syncHistory(ItsmRequestsResp.RequestInfo request, List<ItsmHistoryDO> dbHistorys, ItsmHistoryCategoryEnum category);

    void syncWorklogs(ItsmRequestsResp.RequestInfo request, List<ItsmWorklogDO> dbWorklogs);
}
