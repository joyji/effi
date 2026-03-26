package com.rosino.cm.effi.layer.client.infra.impl;

import com.rosino.biz.mit.infra.facade.api.util.HolidayApi;
import com.rosino.cm.effi.layer.client.infra.InfraHolidayClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-18 17:00
 * @Description：
 */
@Service
@Slf4j
public class InfraHolidayClientServiceImpl implements InfraHolidayClientService {

    @Autowired
    private HolidayApi holidayApi;

    @Override
    public LocalDate getPreviousWorkday(LocalDateTime date){
        return holidayApi.getPreviousWorkday(date);
    }

    @Override
    public boolean isWorkday(LocalDateTime date){
        return holidayApi.isWorkday(date);
    }
}
