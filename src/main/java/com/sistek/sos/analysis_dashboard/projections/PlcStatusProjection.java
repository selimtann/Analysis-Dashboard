package com.sistek.sos.analysis_dashboard.projections;

import java.time.LocalDateTime;

// Native PLC sorgusundaki kolon alias'larini tipli Java getter'larina baglar.
public interface PlcStatusProjection {

    String getPlcId();

    String getPlcIp();

    String getStatus();

    LocalDateTime getStatusDate();
}
