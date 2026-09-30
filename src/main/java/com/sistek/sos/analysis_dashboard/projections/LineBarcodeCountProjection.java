package com.sistek.sos.analysis_dashboard.projections;

// Her line icin yalnizca kimlik, ad ve barkod sayisini tasiyan hafif sorgu gorunumudur.
public interface LineBarcodeCountProjection {

    String getLineId();

    String getLineName();

    Long getBarcodeCount();
}
