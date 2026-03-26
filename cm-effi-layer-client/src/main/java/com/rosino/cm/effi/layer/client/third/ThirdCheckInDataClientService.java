package com.rosino.cm.effi.layer.client.third;

import com.spholdingfl.base.interf.facade.external.feign.dto.internal.checkin.ShrCheckInInfoDTO;

import java.util.List;

public interface ThirdCheckInDataClientService {
    List<ShrCheckInInfoDTO> getUserCheckInDataByDate(List<Long> oneId, String startDate, String endDate);
}
