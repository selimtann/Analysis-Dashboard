package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

public interface PlcStatusProjection {

    String getPlcId();

    String getPlcIp();

    String getStatus();

    LocalDateTime getStatusDate();
}