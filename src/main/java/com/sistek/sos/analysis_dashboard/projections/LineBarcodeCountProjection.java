package com.sistek.sos.analysis_dashboard.projections;

public interface LineBarcodeCountProjection {

    String getLineId();

    String getLineName();

    Long getBarcodeCount();
}