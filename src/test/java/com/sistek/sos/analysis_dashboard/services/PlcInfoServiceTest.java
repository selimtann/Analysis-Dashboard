package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.dto.PlcCreateDto;
import com.sistek.sos.analysis_dashboard.dto.PlcUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class PlcInfoServiceTest
        extends AbstractIntegrationTest {

    @Autowired
    private PlcInfoService plcInfoService;

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Ayni plcId ile ikinci PLC olusturulmasinin reddedildigini dogrular.
    @Test
    void rejectsDuplicatePlcId() {
        plcInfoService.createPlc(
                plcCreateDto(
                        "PLC-DUPLICATE",
                        "192.168.1.10",
                        "ACTIVE"
                )
        );

        assertThatThrownBy(() ->
                plcInfoService.createPlc(
                        plcCreateDto(
                                "PLC-DUPLICATE",
                                "192.168.1.11",
                                "PASSIVE"
                        )
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("zaten");
    }

    // Gecersiz PLC status degerinin reddedildigini dogrular.
    @Test
    void rejectsInvalidPlcStatus() {
        PlcCreateDto dto =
                plcCreateDto(
                        "PLC-INVALID-STATUS",
                        "192.168.1.20",
                        "BROKEN"
                );

        assertThatThrownBy(() ->
                plcInfoService.createPlc(dto)
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("ACTIVE, PASSIVE veya NOCOMM");
    }

    // PLC olustururken lastStatusDate alaninin servis tarafindan set edildigini dogrular.
    @Test
    void createPlcSetsLastStatusDateInService() {
        LocalDateTime beforeCreate =
                LocalDateTime.now();

        PlcInfo createdPlc =
                plcInfoService.createPlc(
                        plcCreateDto(
                                "PLC-CREATE-DATE",
                                "192.168.1.30",
                                "active"
                        )
                );

        LocalDateTime afterCreate =
                LocalDateTime.now();

        assertThat(createdPlc.getLastStatusDate())
                .isNotNull()
                .isAfterOrEqualTo(beforeCreate)
                .isBeforeOrEqualTo(afterCreate);

        assertThat(createdPlc.getStatus())
                .isEqualTo("ACTIVE");
    }

    // PLC guncellemede plcId alaninin degismedigini dogrular.
    @Test
    void updatePlcDoesNotChangePlcId() {
        plcInfoService.createPlc(
                plcCreateDto(
                        "PLC-UPDATE-ID",
                        "192.168.1.40",
                        "ACTIVE"
                )
        );

        PlcInfo updatedPlc =
                plcInfoService.updatePlc(
                        "PLC-UPDATE-ID",
                        new PlcUpdateDto(
                                "192.168.1.41",
                                "passive"
                        )
                );

        assertThat(updatedPlc.getPlcId())
                .isEqualTo("PLC-UPDATE-ID");

        assertThat(updatedPlc.getPlcIp())
                .isEqualTo("192.168.1.41");

        assertThat(updatedPlc.getStatus())
                .isEqualTo("PASSIVE");

        assertThat(plcInfoRepository.findById("PLC-UPDATE-ID"))
                .isPresent();
    }

    // PLC guncellemede lastStatusDate alaninin yenilendigini dogrular.
    @Test
    void updatePlcRefreshesLastStatusDateInService() {
        PlcInfo createdPlc =
                plcInfoService.createPlc(
                        plcCreateDto(
                                "PLC-UPDATE-DATE",
                                "192.168.1.50",
                                "ACTIVE"
                        )
                );

        LocalDateTime originalStatusDate =
                createdPlc.getLastStatusDate();

        PlcInfo updatedPlc =
                plcInfoService.updatePlc(
                        "PLC-UPDATE-DATE",
                        new PlcUpdateDto(
                                "192.168.1.51",
                                "NOCOMM"
                        )
                );

        assertThat(updatedPlc.getLastStatusDate())
                .isNotNull()
                .isAfterOrEqualTo(originalStatusDate);
    }

    // PLC listesinin istenen sayfa dilimini ve toplam kayit sayisini dondurdugunu dogrular.
    @Test
    void getPlcsPageReturnsRequestedSliceAndTotalCount() {
        savePlcInfo(
                "PLC-PAGE-1",
                "192.168.10.1",
                "ACTIVE",
                LocalDateTime.of(2026, 5, 1, 8, 0)
        );

        savePlcInfo(
                "PLC-PAGE-2",
                "192.168.10.2",
                "PASSIVE",
                LocalDateTime.of(2026, 5, 1, 9, 0)
        );

        savePlcInfo(
                "PLC-PAGE-3",
                "192.168.10.3",
                "NOCOMM",
                LocalDateTime.of(2026, 5, 1, 10, 0)
        );

        Page<PlcStatusProjection> page =
                plcInfoService.getPlcsPage(
                        PageRequest.of(1, 2)
                );

        assertThat(page.getTotalElements())
                .isEqualTo(3);

        assertThat(page.getContent())
                .extracting(PlcStatusProjection::getPlcId)
                .containsExactly("PLC-PAGE-3");
    }

    // Tek PLC sorgusunda log tablosundaki en guncel status bilgisinin dondugunu dogrular.
    @Test
    void getPlcWithLatestStatusByIdReturnsMatchingPlc() {
        savePlcInfo(
                "PLC-DETAIL",
                "192.168.20.1",
                "ACTIVE",
                LocalDateTime.of(2026, 5, 2, 8, 0)
        );

        insertPlcLog(
                "PLC-DETAIL",
                1,
                "NOCOMM",
                LocalDateTime.of(2026, 5, 2, 9, 0)
        );

        PlcStatusProjection result =
                plcInfoService.getPlcWithLatestStatusById(
                        "PLC-DETAIL"
                );

        assertThat(result)
                .isNotNull();

        assertThat(result.getPlcIp())
                .isEqualTo("192.168.20.1");

        assertThat(result.getStatus())
                .isEqualTo("NOCOMM");
    }

    // Olmayan PLC id'si icin null dondugunu dogrular.
    @Test
    void getPlcWithLatestStatusByIdReturnsNullWhenPlcDoesNotExist() {
        PlcStatusProjection result =
                plcInfoService.getPlcWithLatestStatusById(
                        "PLC-MISSING"
                );

        assertThat(result)
                .isNull();
    }

    private PlcCreateDto plcCreateDto(
            String plcId,
            String plcIp,
            String status
    ) {
        return new PlcCreateDto(
                plcId,
                plcIp,
                status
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

        plcInfoRepository.saveAndFlush(plcInfo);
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
