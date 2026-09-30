package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class CompositeKeyTableTest
        extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // barcode_data tablosunun ayni barcode'u farkli line_id ile saklayabildigini dogrular.
    @Test
    void barcodeDataAllowsSameBarcodeOnDifferentLines() {
        insertBarcode(
                "COMPOSITE-BARCODE",
                "COMPOSITE-LINE-1"
        );

        insertBarcode(
                "COMPOSITE-BARCODE",
                "COMPOSITE-LINE-2"
        );

        Integer count =
                jdbcTemplate.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM barcode_data
                        WHERE barcode = ?
                        """,
                        Integer.class,
                        "COMPOSITE-BARCODE"
                );

        assertThat(count)
                .isEqualTo(2);
    }

    // barcode_data tablosunun ayni barcode-line_id ciftini ikinci kez kabul etmedigini dogrular.
    @Test
    void barcodeDataRejectsDuplicateBarcodeLinePair() {
        insertBarcode(
                "COMPOSITE-DUP-BARCODE",
                "COMPOSITE-DUP-LINE"
        );

        assertThatThrownBy(() ->
                insertBarcode(
                        "COMPOSITE-DUP-BARCODE",
                        "COMPOSITE-DUP-LINE"
                )
        )
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // plc_log tablosunun ayni PLC icin farkli seq_no degerlerini saklayabildigini dogrular.
    @Test
    void plcLogAllowsSamePlcWithDifferentSeqNoValues() {
        insertPlcLog(
                "COMPOSITE-PLC",
                1
        );

        insertPlcLog(
                "COMPOSITE-PLC",
                2
        );

        Integer count =
                jdbcTemplate.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM plc_log
                        WHERE plc_id = ?
                        """,
                        Integer.class,
                        "COMPOSITE-PLC"
                );

        assertThat(count)
                .isEqualTo(2);
    }

    // plc_log tablosunun ayni plc_id-seq_no ciftini ikinci kez kabul etmedigini dogrular.
    @Test
    void plcLogRejectsDuplicatePlcSeqNoPair() {
        insertPlcLog(
                "COMPOSITE-DUP-PLC",
                1
        );

        assertThatThrownBy(() ->
                insertPlcLog(
                        "COMPOSITE-DUP-PLC",
                        1
                )
        )
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // line_log tablosunun ayni line icin farkli seq_no degerlerini saklayabildigini dogrular.
    @Test
    void lineLogAllowsSameLineWithDifferentSeqNoValues() {
        insertLineLog(
                "COMPOSITE-LINE",
                1
        );

        insertLineLog(
                "COMPOSITE-LINE",
                2
        );

        Integer count =
                jdbcTemplate.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM line_log
                        WHERE line_id = ?
                        """,
                        Integer.class,
                        "COMPOSITE-LINE"
                );

        assertThat(count)
                .isEqualTo(2);
    }

    // line_log tablosunun ayni line_id-seq_no ciftini ikinci kez kabul etmedigini dogrular.
    @Test
    void lineLogRejectsDuplicateLineSeqNoPair() {
        insertLineLog(
                "COMPOSITE-DUP-LINE",
                1
        );

        assertThatThrownBy(() ->
                insertLineLog(
                        "COMPOSITE-DUP-LINE",
                        1
                )
        )
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insertBarcode(
            String barcode,
            String lineId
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
                LocalDateTime.of(2026, 8, 4, 10, 0),
                LocalDateTime.of(2026, 8, 4, 10, 0),
                "SENT"
        );
    }

    private void insertPlcLog(
            String plcId,
            long seqNo
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO plc_log (
                    plc_id,
                    seq_no,
                    proc_date,
                    status
                )
                VALUES (?, ?, ?, ?)
                """,
                plcId,
                seqNo,
                LocalDateTime.of(2026, 8, 4, 10, 0),
                "ACTIVE"
        );
    }

    private void insertLineLog(
            String lineId,
            long seqNo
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
                LocalDateTime.of(2026, 8, 4, 10, 0),
                "RUN"
        );
    }
}
