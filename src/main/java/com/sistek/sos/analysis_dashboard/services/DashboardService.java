package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.dto.DashboardStatsDto;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final LineInfoService lineInfoService;
    private final PlcInfoService plcInfoService;

    public DashboardService(
            LineInfoService lineInfoService,
            PlcInfoService plcInfoService
    ) {
        this.lineInfoService = lineInfoService;
        this.plcInfoService = plcInfoService;
    }

    // Line, PLC ve barkod verilerini birlestirerek REST dashboard ozet sayaclarini hesaplar.
    public DashboardStatsDto getDashboardStats() {

        List<LineStatusProjection> lines =
                lineInfoService
                        .getAllLinesWithLatestStatusAndBarcodeCount();

        long totalLines = lines.size();

        long runningLines = lines
                .stream()
                .filter(line ->
                        "RUN".equalsIgnoreCase(
                                line.getStatus()
                        )
                )
                .count();

        long stoppedLines = lines
                .stream()
                .filter(line ->
                        "STOP".equalsIgnoreCase(
                                line.getStatus()
                        )
                )
                .count();

        long totalBarcodes = lines
                .stream()
                .map(LineStatusProjection::getBarcodeCount)
                .filter(count -> count != null)
                .mapToLong(Long::longValue)
                .sum();

        long totalPlcs =
                plcInfoService.getPlcCount();

        long errorBarcodes =
                lineInfoService
                        .getFilteredBarcodes(
                                null,
                                "ERROR",
                                null,
                                PageRequest.of(0, 1)
                        )
                        .getTotalElements();

        long successBarcodes =
                lineInfoService
                        .getFilteredBarcodes(
                                null,
                                "SENT",
                                null,
                                PageRequest.of(0, 1)
                        )
                        .getTotalElements();

        long pendingBarcodes =
                lineInfoService
                        .getFilteredBarcodes(
                                null,
                                "NEW",
                                null,
                                PageRequest.of(0, 1)
                        )
                        .getTotalElements();

        return new DashboardStatsDto(
                totalLines,
                runningLines,
                stoppedLines,
                totalPlcs,
                totalBarcodes,
                errorBarcodes,
                successBarcodes,
                pendingBarcodes
        );
    }
}
