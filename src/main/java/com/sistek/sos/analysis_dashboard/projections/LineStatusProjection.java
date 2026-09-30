package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

// Line'in temel bilgisi, en son durumu ve barkod sayisini tek sorgu sonucunda temsil eder.
public interface LineStatusProjection {

    String getLineId();

    String getLineName();

    String getStatus();

    LocalDateTime getStatusDate();

    Long getBarcodeCount();
}
