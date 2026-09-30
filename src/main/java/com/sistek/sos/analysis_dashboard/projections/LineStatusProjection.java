package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

public interface LineStatusProjection {

    String getLineId();

    String getLineName();

    String getStatus();

    LocalDateTime getStatusDate();

    Long getBarcodeCount();
}