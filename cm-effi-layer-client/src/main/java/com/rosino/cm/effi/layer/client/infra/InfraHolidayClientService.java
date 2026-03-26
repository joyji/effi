package com.rosino.cm.effi.layer.client.infra;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface InfraHolidayClientService {
    LocalDate getPreviousWorkday(LocalDateTime date);

    boolean isWorkday(LocalDateTime date);
}
