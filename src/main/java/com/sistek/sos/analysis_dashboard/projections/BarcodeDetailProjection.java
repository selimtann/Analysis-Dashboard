package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

// barcode_data sorgusundan web ve REST katmanlarinin ihtiyac duydugu alanlari tasir.
public interface BarcodeDetailProjection {

    String getBarcode();

    String getLineId();

    String getApiResult();

    LocalDateTime getCreDate();

    LocalDateTime getLastStatusDate();

    String getStatus();
}
