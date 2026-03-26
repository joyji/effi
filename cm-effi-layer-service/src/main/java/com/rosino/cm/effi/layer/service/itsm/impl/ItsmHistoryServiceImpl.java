package com.rosino.cm.effi.layer.service.itsm.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmHistoryDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmRecordDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmHistoryMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmRecordMapper;
import com.rosino.cm.effi.layer.service.itsm.ItsmHistoryService;
import com.rosino.cm.effi.layer.service.itsm.ItsmRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ItsmHistoryServiceImpl implements ItsmHistoryService {

    @Autowired
    private ItsmHistoryMapper itsmHistoryMapper;

    @Override
    public List<ItsmHistoryDO> selectByRequestIds(List<String> requestIds) {
        return itsmHistoryMapper.selectList(new LambdaQueryWrapper<ItsmHistoryDO>()
                .eq(ItsmHistoryDO::getDeleted, 0)
                .in(ItsmHistoryDO::getRequestId, requestIds)
        );
    }
}
