package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import com.sistek.sos.analysis_dashboard.repositories.LineInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class LineInfoServiceTest
        extends AbstractIntegrationTest {

    @Autowired
    private LineInfoService lineInfoService;

    @Autowired
    private LineInfoRepository lineInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Line listesinin istenen sayfa dilimini ve toplam kayit sayisini dondurdugunu dogrular.
    @Test
    void getLinesPageReturnsRequestedSliceAndTotalCount() {
        saveLineInfo(
                "LINE-PAGE-1",
                "Line Page 1",
                "RUN",
                LocalDateTime.of(2026, 3, 1, 8, 0)
        );

        saveLineInfo(
                "LINE-PAGE-2",
                "Line Page 2",
                "STOP",
                LocalDateTime.of(2026, 3, 1, 9, 0)
        );

        saveLineInfo(
                "LINE-PAGE-3",
                "Line Page 3",
                "PASSIVE",
                LocalDateTime.of(2026, 3, 1, 10, 0)
        );

        Page<LineStatusProjection> page =
                lineInfoService.getLinesPage(
                        PageRequest.of(1, 2)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(3);

        assertThat(page.getContent())
                .extracting(LineStatusProjection::getLineId)
                .containsExactly("LINE-PAGE-3");
    }

    // Tek line sorgusunda log tablosundaki en guncel status bilgisinin dondugunu dogrular.
    @Test
    void getLineWithLatestStatusByIdReturnsMatchingLine() {
        saveLineInfo(
                "LINE-DETAIL",
                "Line Detail",
                "PASSIVE",
                LocalDateTime.of(2026, 3, 2, 8, 0)
        );

        insertLineLog(
                "LINE-DETAIL",
                1,
                "RUN",
                LocalDateTime.of(2026, 3, 2, 9, 0)
        );

        LineStatusProjection result =
                lineInfoService.getLineWithLatestStatusById(
                        "LINE-DETAIL"
                );

        assertThat(result)
                .isNotNull();

        assertThat(result.getLineName())
                .isEqualTo("Line Detail");

        assertThat(result.getStatus())
                .isEqualTo("RUN");
    }

    // Olmayan line id'si icin null dondugunu dogrular.
    @Test
    void getLineWithLatestStatusByIdReturnsNullWhenLineDoesNotExist() {
        LineStatusProjection result =
                lineInfoService.getLineWithLatestStatusById(
                        "LINE-MISSING"
                );

        assertThat(result)
                .isNull();
    }

    // Tek line barkod filtresinde arama ve status karsilastirmasinin case-insensitive calistigini dogrular.
    @Test
    void getFilteredBarcodesByLineIdFiltersBySearchAndStatusIgnoringCase() {
        saveLineInfo(
                "LINE-FILTER-ONE",
                "Line Filter One",
                "RUN",
                LocalDateTime.of(2026, 3, 3, 8, 0)
        );

        insertBarcode(
                "ABC-KEEP-001",
                "LINE-FILTER-ONE",
                "SENT",
                LocalDateTime.of(2026, 3, 3, 9, 0)
        );

        insertBarcode(
                "ABC-SKIP-002",
                "LINE-FILTER-ONE",
                "ERROR",
                LocalDateTime.of(2026, 3, 3, 10, 0)
        );

        insertBarcode(
                "XYZ-SKIP-003",
                "LINE-FILTER-ONE",
                "SENT",
                LocalDateTime.of(2026, 3, 3, 11, 0)
        );

        Page<BarcodeDetailProjection> page =
                lineInfoService.getFilteredBarcodesByLineId(
                        "LINE-FILTER-ONE",
                        " keep ",
                        "sent",
                        PageRequest.of(0, 10)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(1);

        assertThat(page.getContent())
                .extracting(BarcodeDetailProjection::getBarcode)
                .containsExactly("ABC-KEEP-001");
    }

    // Tek line barkod filtresinde pagination'in filtreleme sonrasi uygulandigini dogrular.
    @Test
    void getFilteredBarcodesByLineIdAppliesPaginationAfterFiltering() {
        saveLineInfo(
                "LINE-FILTER-PAGE",
                "Line Filter Page",
                "RUN",
                LocalDateTime.of(2026, 3, 4, 8, 0)
        );

        insertBarcode(
                "PAGE-OLD",
                "LINE-FILTER-PAGE",
                "NEW",
                LocalDateTime.of(2026, 3, 4, 8, 0)
        );

        insertBarcode(
                "PAGE-MIDDLE",
                "LINE-FILTER-PAGE",
                "NEW",
                LocalDateTime.of(2026, 3, 4, 9, 0)
        );

        insertBarcode(
                "PAGE-NEW",
                "LINE-FILTER-PAGE",
                "NEW",
                LocalDateTime.of(2026, 3, 4, 10, 0)
        );

        Page<BarcodeDetailProjection> page =
                lineInfoService.getFilteredBarcodesByLineId(
                        "LINE-FILTER-PAGE",
                        "page",
                        "",
                        PageRequest.of(1, 1)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(3);

        assertThat(page.getContent())
                .extracting(BarcodeDetailProjection::getBarcode)
                .containsExactly("PAGE-MIDDLE");
    }

    // Tum line'lardan gelen barkodlarin filtrelenip en yeni tarih once siralandigini dogrular.
    @Test
    void getFilteredBarcodesCombinesLinesAndSortsNewestFirst() {
        saveLineInfo(
                "LINE-GLOBAL-1",
                "Line Global 1",
                "RUN",
                LocalDateTime.of(2026, 3, 5, 8, 0)
        );

        saveLineInfo(
                "LINE-GLOBAL-2",
                "Line Global 2",
                "STOP",
                LocalDateTime.of(2026, 3, 5, 8, 0)
        );

        insertBarcode(
                "GLOBAL-OLD",
                "LINE-GLOBAL-1",
                "SENT",
                LocalDateTime.of(2026, 3, 5, 9, 0)
        );

        insertBarcode(
                "GLOBAL-NEW",
                "LINE-GLOBAL-2",
                "SENT",
                LocalDateTime.of(2026, 3, 5, 10, 0)
        );

        Page<BarcodeDetailProjection> page =
                lineInfoService.getFilteredBarcodes(
                        "global",
                        "sent",
                        "",
                        PageRequest.of(0, 10)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(2);

        assertThat(page.getContent())
                .extracting(BarcodeDetailProjection::getBarcode)
                .containsExactly(
                        "GLOBAL-NEW",
                        "GLOBAL-OLD"
                );
    }

    // Genel barkod filtresinin belirli bir lineId ile sinirlanabildigini dogrular.
    @Test
    void getFilteredBarcodesCanLimitResultsToOneLine() {
        saveLineInfo(
                "LINE-LIMIT-1",
                "Line Limit 1",
                "RUN",
                LocalDateTime.of(2026, 3, 6, 8, 0)
        );

        saveLineInfo(
                "LINE-LIMIT-2",
                "Line Limit 2",
                "RUN",
                LocalDateTime.of(2026, 3, 6, 8, 0)
        );

        insertBarcode(
                "LIMIT-ONE",
                "LINE-LIMIT-1",
                "NEW",
                LocalDateTime.of(2026, 3, 6, 9, 0)
        );

        insertBarcode(
                "LIMIT-TWO",
                "LINE-LIMIT-2",
                "NEW",
                LocalDateTime.of(2026, 3, 6, 10, 0)
        );

        Page<BarcodeDetailProjection> page =
                lineInfoService.getFilteredBarcodes(
                        "",
                        "",
                        "LINE-LIMIT-2",
                        PageRequest.of(0, 10)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(1);

        assertThat(page.getContent())
                .extracting(BarcodeDetailProjection::getBarcode)
                .containsExactly("LIMIT-TWO");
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
