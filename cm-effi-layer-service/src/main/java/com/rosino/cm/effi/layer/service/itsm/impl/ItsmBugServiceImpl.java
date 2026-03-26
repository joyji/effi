package com.rosino.cm.effi.layer.service.itsm.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserDataDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmBugDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.itsm.ItsmBugMapper;
import com.rosino.cm.effi.layer.service.itsm.ItsmBugService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ItsmBugServiceImpl implements ItsmBugService {

    @Autowired
    private ItsmBugMapper itsmBugMapper;

    @Override
    public List<ItsmBugDO> selectByRequestIds(List<String> requestIds) {
        return itsmBugMapper.selectList(new LambdaQueryWrapper<ItsmBugDO>()
                .eq(ItsmBugDO::getDeleted, 0)
                .in(ItsmBugDO::getRequestId, requestIds)
        );
    }
}
