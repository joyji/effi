package com.rosino.cm.effi.layer.service.itsm.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmRecordDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmRecordMapper;
import com.rosino.cm.effi.layer.service.itsm.ItsmRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ItsmRecordServiceImpl implements ItsmRecordService {

    @Autowired
    private ItsmRecordMapper itsmRecordMapper;

    @Override
    public List<ItsmRecordDO> selectByRequestIds(List<String> requestIds) {
        return itsmRecordMapper.selectList(new LambdaQueryWrapper<ItsmRecordDO>()
                .eq(ItsmRecordDO::getDeleted, 0)
                .in(ItsmRecordDO::getRequestId, requestIds)
        );
    }
}
