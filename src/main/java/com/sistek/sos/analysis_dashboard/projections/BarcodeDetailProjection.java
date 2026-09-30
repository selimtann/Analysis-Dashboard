package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

public interface BarcodeDetailProjection {

    String getBarcode();

    String getLineId();

    String getApiResult();

    LocalDateTime getCreDate();

    LocalDateTime getLastStatusDate();

    String getStatus();
}