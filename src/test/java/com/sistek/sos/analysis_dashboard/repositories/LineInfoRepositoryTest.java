package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineBarcodeCountProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class LineInfoRepositoryTest
        extends AbstractIntegrationTest {

    @Autowired
    private LineInfoRepository lineInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Line log varsa en guncel status bilgisinin ve barcode sayisinin dondugunu dogrular.
    @Test
    void findAllWithLatestStatusAndBarcodeCountUsesLatestLogAndCountsBarcodes() {
        saveLineInfo(
                "LINE-LATEST-LOG",
                "Line Latest Log",
                "PASSIVE",
                LocalDateTime.of(2026, 2, 1, 8, 0)
        );

        insertLineLog(
                "LINE-LATEST-LOG",
                1,
                "STOP",
                LocalDateTime.of(2026, 2, 1, 9, 0)
        );

        insertLineLog(
                "LINE-LATEST-LOG",
                2,
                "RUN",
                LocalDateTime.of(2026, 2, 1, 10, 0)
        );

        insertBarcode(
                "BARCODE-1",
                "LINE-LATEST-LOG",
                "NEW",
                LocalDateTime.of(2026, 2, 1, 11, 0)
        );

        insertBarcode(
                "BARCODE-2",
                "LINE-LATEST-LOG",
                "SENT",
                LocalDateTime.of(2026, 2, 1, 12, 0)
        );

        LineStatusProjection result =
                statusResultsByLineId().get("LINE-LATEST-LOG");

        assertThat(result.getStatus())
                .isEqualTo("RUN");

        assertThat(result.getStatusDate())
                .isEqualTo(LocalDateTime.of(2026, 2, 1, 10, 0));

        assertThat(result.getBarcodeCount())
                .isEqualTo(2L);
    }

    // Line log yoksa line_info uzerindeki mevcut status bilgisinin kullanildigini dogrular.
    @Test
    void findAllWithLatestStatusAndBarcodeCountFallsBackToLineInfoWhenNoLogExists() {
        saveLineInfo(
                "LINE-NO-LOG",
                "Line No Log",
                "STOP",
                LocalDateTime.of(2026, 2, 2, 8, 0)
        );

        LineStatusProjection result =
                statusResultsByLineId().get("LINE-NO-LOG");

        assertThat(result.getStatus())
                .isEqualTo("STOP");

        assertThat(result.getStatusDate())
                .isEqualTo(LocalDateTime.of(2026, 2, 2, 8, 0));

        assertThat(result.getBarcodeCount())
                .isEqualTo(0L);
    }

    // Ayni tarihli line loglarda buyuk seq_no kaydinin secildigini dogrular.
    @Test
    void findAllWithLatestStatusAndBarcodeCountUsesSeqNoAsTieBreaker() {
        saveLineInfo(
                "LINE-SAME-DATE",
                "Line Same Date",
                "PASSIVE",
                LocalDateTime.of(2026, 2, 3, 8, 0)
        );

        LocalDateTime sameDate =
                LocalDateTime.of(2026, 2, 3, 9, 0);

        insertLineLog(
                "LINE-SAME-DATE",
                1,
                "RUN",
                sameDate
        );

        insertLineLog(
                "LINE-SAME-DATE",
                2,
                "STOP",
                sameDate
        );

        LineStatusProjection result =
                statusResultsByLineId().get("LINE-SAME-DATE");

        assertThat(result.getStatus())
                .isEqualTo("STOP");
    }

    // Her line icin barcode sayisinin dogru hesaplandigini dogrular.
    @Test
    void findLineBarcodeCountsCountsBarcodesPerLine() {
        saveLineInfo(
                "LINE-COUNT-1",
                "Line Count 1",
                "RUN",
                LocalDateTime.of(2026, 2, 4, 8, 0)
        );

        saveLineInfo(
                "LINE-COUNT-2",
                "Line Count 2",
                "PASSIVE",
                LocalDateTime.of(2026, 2, 4, 8, 0)
        );

        insertBarcode(
                "COUNT-1",
                "LINE-COUNT-1",
                "NEW",
                LocalDateTime.of(2026, 2, 4, 9, 0)
        );

        insertBarcode(
                "COUNT-2",
                "LINE-COUNT-1",
                "SENT",
                LocalDateTime.of(2026, 2, 4, 10, 0)
        );

        Map<String, LineBarcodeCountProjection> results =
                lineInfoRepository
                        .findLineBarcodeCounts()
                        .stream()
                        .collect(
                                Collectors.toMap(
                                        LineBarcodeCountProjection::getLineId,
                                        Function.identity()
                                )
                        );

        assertThat(results.get("LINE-COUNT-1").getBarcodeCount())
                .isEqualTo(2L);

        assertThat(results.get("LINE-COUNT-2").getBarcodeCount())
                .isEqualTo(0L);
    }

    // Line barcode sorgusunun toplam sayiyi ve sirali sayfa sonucunu dogrular.
    @Test
    void findBarcodesByLineIdReturnsPagedDetailsOrderedByNewestDateThenBarcode() {
        saveLineInfo(
                "LINE-BARCODES",
                "Line Barcodes",
                "RUN",
                LocalDateTime.of(2026, 2, 5, 8, 0)
        );

        insertBarcode(
                "BARCODE-OLD",
                "LINE-BARCODES",
                "NEW",
                LocalDateTime.of(2026, 2, 5, 8, 0)
        );

        insertBarcode(
                "BARCODE-A",
                "LINE-BARCODES",
                "SENT",
                LocalDateTime.of(2026, 2, 5, 9, 0)
        );

        insertBarcode(
                "BARCODE-B",
                "LINE-BARCODES",
                "ERROR",
                LocalDateTime.of(2026, 2, 5, 9, 0)
        );

        Page<BarcodeDetailProjection> page =
                lineInfoRepository.findBarcodesByLineId(
                        "LINE-BARCODES",
                        PageRequest.of(0, 2)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(3);

        assertThat(page.getContent())
                .extracting(BarcodeDetailProjection::getBarcode)
                .containsExactly(
                        "BARCODE-B",
                        "BARCODE-A"
                );
    }

    private Map<String, LineStatusProjection> statusResultsByLineId() {
        return lineInfoRepository
                .findAllWithLatestStatusAndBarcodeCount()
                .stream()
                .collect(
                        Collectors.toMap(
                                LineStatusProjection::getLineId,
                                Function.identity()
                        )
                );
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
