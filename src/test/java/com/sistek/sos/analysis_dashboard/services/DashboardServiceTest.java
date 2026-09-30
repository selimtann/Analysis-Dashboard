package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.dto.DashboardStatsDto;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.repositories.LineInfoRepository;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class DashboardServiceTest
        extends AbstractIntegrationTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private LineInfoRepository lineInfoRepository;

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Dashboard toplam line, PLC, barcode ve hata sayilarini dogru hesapladigini dogrular.
    @Test
    void getDashboardStatsCalculatesLinePlcAndBarcodeTotals() {
        saveLineInfo(
                "DASH-LINE-RUN",
                "Dashboard Running Line",
                "PASSIVE",
                LocalDateTime.of(2026, 4, 1, 8, 0)
        );

        saveLineInfo(
                "DASH-LINE-STOP",
                "Dashboard Stopped Line",
                "RUN",
                LocalDateTime.of(2026, 4, 1, 8, 0)
        );

        saveLineInfo(
                "DASH-LINE-PASSIVE",
                "Dashboard Passive Line",
                "PASSIVE",
                LocalDateTime.of(2026, 4, 1, 8, 0)
        );

        insertLineLog(
                "DASH-LINE-RUN",
                1,
                "RUN",
                LocalDateTime.of(2026, 4, 1, 9, 0)
        );

        insertLineLog(
                "DASH-LINE-STOP",
                1,
                "STOP",
                LocalDateTime.of(2026, 4, 1, 10, 0)
        );

        insertBarcode(
                "DASH-SENT-1",
                "DASH-LINE-RUN",
                "SENT",
                LocalDateTime.of(2026, 4, 1, 11, 0)
        );

        insertBarcode(
                "DASH-ERROR-1",
                "DASH-LINE-RUN",
                "ERROR",
                LocalDateTime.of(2026, 4, 1, 12, 0)
        );

        insertBarcode(
                "DASH-NEW-1",
                "DASH-LINE-STOP",
                "NEW",
                LocalDateTime.of(2026, 4, 1, 13, 0)
        );

        savePlcInfo(
                "DASH-PLC-1",
                "10.10.0.1",
                "ACTIVE",
                LocalDateTime.of(2026, 4, 1, 8, 0)
        );

        savePlcInfo(
                "DASH-PLC-2",
                "10.10.0.2",
                "PASSIVE",
                LocalDateTime.of(2026, 4, 1, 8, 0)
        );

        DashboardStatsDto stats =
                dashboardService.getDashboardStats();

        assertThat(stats.getTotalLines())
                .isEqualTo(3);

        assertThat(stats.getRunningLines())
                .isEqualTo(1);

        assertThat(stats.getStoppedLines())
                .isEqualTo(1);

        assertThat(stats.getTotalPlcs())
                .isEqualTo(2);

        assertThat(stats.getTotalBarcodes())
                .isEqualTo(3);

        assertThat(stats.getErrorBarcodes())
                .isEqualTo(1);

        assertThat(stats.getSuccessBarcodes())
                .isEqualTo(1);

        assertThat(stats.getPendingBarcodes())
                .isEqualTo(1);

        assertThat(
                stats.getSuccessBarcodes()
                        + stats.getErrorBarcodes()
                        + stats.getPendingBarcodes()
        ).isEqualTo(stats.getTotalBarcodes());
    }

    // SENT durumundaki barkodun basarili sayacina dahil edildigini dogrular.
    @Test
    void sentBarcodeCountsAsSuccess() {
        saveLineInfo(
                "DASH-LINE-SUCCESS",
                "Dashboard Success Line",
                "RUN",
                LocalDateTime.of(2026, 4, 2, 8, 0)
        );

        insertBarcode(
                "DASH-SENT-SUCCESS",
                "DASH-LINE-SUCCESS",
                "SENT",
                LocalDateTime.of(2026, 4, 2, 9, 0)
        );

        DashboardStatsDto stats =
                dashboardService.getDashboardStats();

        assertThat(stats.getTotalBarcodes())
                .isEqualTo(1);

        assertThat(stats.getSuccessBarcodes())
                .isEqualTo(1);

        assertThat(stats.getErrorBarcodes())
                .isZero();

        assertThat(stats.getPendingBarcodes())
                .isZero();
    }

    private void saveLineInfo(
            String lineId,
            String lineName,
            String status,
            LocalDateTime lastStatusDate
    ) {
        LineInfo lineInfo = new LineInfo();

        lineInfo.setLineId(lineId);
        lineInfo.setLineName(lineName);
        lineInfo.setStatus(status);
        lineInfo.setLastStatusDate(lastStatusDate);

        lineInfoRepository.saveAndFlush(lineInfo);
    }

    private void savePlcInfo(
            String plcId,
            String plcIp,
            String status,
            LocalDateTime lastStatusDate
    ) {
        PlcInfo plcInfo = new PlcInfo();

        plcInfo.setPlcId(plcId);
        plcInfo.setPlcIp(plcIp);
        plcInfo.setStatus(status);
        plcInfo.setLastStatusDate(lastStatusDate);

        plcInfoRepository.saveAndFlush(plcInfo);
    }

    private void insertLineLog(
            String lineId,
            long seqNo,
            String status,
            LocalDateTime procDate
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO line_log (
                    line_id,
                    seq_no,
                    proc_date,
                    status
                )
                VALUES (?, ?, ?, ?)
                """,
                lineId,
                seqNo,
                procDate,
                status
        );
    }

    private void insertBarcode(
            String barcode,
            String lineId,
            String status,
            LocalDateTime creDate
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO barcode_data (
                    barcode,
                    line_id,
                    api_result,
                    cre_date,
                    last_status_date,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                barcode,
                lineId,
                "OK",
                creDate,
                creDate,
                status
        );
    }
}
