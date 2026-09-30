package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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
class PlcInfoRepositoryTest
        extends AbstractIntegrationTest {

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // PLC log varsa en guncel log status bilgisinin secildigini dogrular.
    @Test
    void findAllWithLatestStatusUsesLatestLogWhenLogExists() {
        savePlcInfo(
                "PLC-LATEST-LOG",
                "10.0.0.1",
                "ACTIVE",
                LocalDateTime.of(2026, 1, 1, 8, 0)
        );

        insertPlcLog(
                "PLC-LATEST-LOG",
                1,
                "PASSIVE",
                LocalDateTime.of(2026, 1, 1, 9, 0)
        );

        insertPlcLog(
                "PLC-LATEST-LOG",
                2,
                "NOCOMM",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );

        PlcStatusProjection result =
                resultsByPlcId().get("PLC-LATEST-LOG");

        assertThat(result.getStatus())
                .isEqualTo("NOCOMM");

        assertThat(result.getStatusDate())
                .isEqualTo(LocalDateTime.of(2026, 1, 1, 10, 0));
    }

    // PLC log yoksa plc_info uzerindeki mevcut status bilgisinin kullanildigini dogrular.
    @Test
    void findAllWithLatestStatusFallsBackToPlcInfoWhenNoLogExists() {
        savePlcInfo(
                "PLC-NO-LOG",
                "10.0.0.2",
                "PASSIVE",
                LocalDateTime.of(2026, 1, 2, 8, 0)
        );

        PlcStatusProjection result =
                resultsByPlcId().get("PLC-NO-LOG");

        assertThat(result.getStatus())
                .isEqualTo("PASSIVE");

        assertThat(result.getStatusDate())
                .isEqualTo(LocalDateTime.of(2026, 1, 2, 8, 0));
    }

    // Ayni tarihli PLC loglarda buyuk seq_no kaydinin secildigini dogrular.
    @Test
    void findAllWithLatestStatusUsesSeqNoAsTieBreaker() {
        savePlcInfo(
                "PLC-SAME-DATE",
                "10.0.0.3",
                "ACTIVE",
                LocalDateTime.of(2026, 1, 3, 8, 0)
        );

        LocalDateTime sameDate =
                LocalDateTime.of(2026, 1, 3, 9, 0);

        insertPlcLog(
                "PLC-SAME-DATE",
                1,
                "PASSIVE",
                sameDate
        );

        insertPlcLog(
                "PLC-SAME-DATE",
                2,
                "NOCOMM",
                sameDate
        );

        PlcStatusProjection result =
                resultsByPlcId().get("PLC-SAME-DATE");

        assertThat(result.getStatus())
                .isEqualTo("NOCOMM");
    }

    private Map<String, PlcStatusProjection> resultsByPlcId() {
        return plcInfoRepository
                .findAllWithLatestStatus()
                .stream()
                .collect(
                        Collectors.toMap(
                                PlcStatusProjection::getPlcId,
                                Function.identity()
                        )
                );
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

        plcInfoRepository.save(plcInfo);
    }

    private void insertPlcLog(
            String plcId,
            long seqNo,
            String status,
            LocalDateTime procDate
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
                procDate,
                status
        );
    }
}
