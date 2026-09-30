package com.sistek.sos.analysis_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private long totalLines;
    private long runningLines;
    private long stoppedLines;
    private long totalPlcs;
    private long totalBarcodes;
    private long errorBarcodes;
    private long successBarcodes;
    private long pendingBarcodes;
}
