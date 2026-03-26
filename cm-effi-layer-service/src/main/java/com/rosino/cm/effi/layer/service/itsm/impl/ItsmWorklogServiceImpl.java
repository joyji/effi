package com.rosino.cm.effi.layer.service.itsm.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmWorklogDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmWorklogMapper;
import com.rosino.cm.effi.layer.service.itsm.ItsmWorklogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ItsmWorklogServiceImpl implements ItsmWorklogService {

    @Autowired
    private ItsmWorklogMapper itsmWorklogMapper;

    @Override
    public List<ItsmWorklogDO> selectByRequestIds(List<String> requestIds) {
        return itsmWorklogMapper.selectList(new LambdaQueryWrapper<ItsmWorklogDO>()
                .eq(ItsmWorklogDO::getDeleted, 0)
                .in(ItsmWorklogDO::getRequestId, requestIds)
        );
    }
}
