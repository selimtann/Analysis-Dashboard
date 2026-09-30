package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.projections.BarcodeDetailProjection;
import com.sistek.sos.analysis_dashboard.projections.LineStatusProjection;
import com.sistek.sos.analysis_dashboard.projections.PlcStatusProjection;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DtoMappingTest {

    // ApiResponse.success alanlarinin basarili response formatini kurdugunu dogrular.
    @Test
    void apiResponseSuccessCreatesSuccessEnvelope() {
        ApiResponse<String> response =
                ApiResponse.success("payload");

        assertThat(response.isSuccess())
                .isTrue();

        assertThat(response.getData())
                .isEqualTo("payload");

        assertThat(response.getError())
                .isNull();
    }

    // ApiResponse.error alanlarinin hata response formatini kurdugunu dogrular.
    @Test
    void apiResponseErrorCreatesErrorEnvelope() {
        ApiResponse<Void> response =
                ApiResponse.error("Something failed");

        assertThat(response.isSuccess())
                .isFalse();

        assertThat(response.getData())
                .isNull();

        assertThat(response.getError())
                .isEqualTo("Something failed");
    }

    // PagedResponseDto.fromPage sonucunun item ve sayfalama metadata'sini tasidigini dogrular.
    @Test
    void pagedResponseDtoMapsPageItemsAndMetadata() {
        PageImpl<Integer> page =
                new PageImpl<>(
                        List.of(1, 2),
                        PageRequest.of(1, 2),
                        5
                );

        PagedResponseDto<String> response =
                PagedResponseDto.fromPage(
                        page,
                        item -> "item-" + item
                );

        assertThat(response.getItems())
                .containsExactly("item-1", "item-2");

        assertThat(response.getCurrentPage())
                .isEqualTo(1);

        assertThat(response.getTotalPages())
                .isEqualTo(3);

        assertThat(response.getTotalItems())
                .isEqualTo(5);

        assertThat(response.getPageSize())
                .isEqualTo(2);
    }

    // PlcInfoDto.fromEntity sonucunun PLC entity alanlarini DTO'ya tasidigini dogrular.
    @Test
    void plcInfoDtoMapsFromEntity() {
        LocalDateTime statusDate =
                LocalDateTime.of(2026, 8, 1, 10, 0);

        PlcInfo plcInfo = new PlcInfo();

        plcInfo.setPlcId("DTO-PLC");
        plcInfo.setPlcIp("10.60.0.1");
        plcInfo.setStatus("ACTIVE");
        plcInfo.setLastStatusDate(statusDate);

        PlcInfoDto dto =
                PlcInfoDto.fromEntity(plcInfo);

        assertThat(dto.getPlcId())
                .isEqualTo("DTO-PLC");

        assertThat(dto.getPlcIp())
                .isEqualTo("10.60.0.1");

        assertThat(dto.getStatus())
                .isEqualTo("ACTIVE");

        assertThat(dto.getLastStatusDate())
                .isEqualTo(statusDate);
    }

    // PlcInfoDto.fromProjection sonucunun latest status projection alanlarini DTO'ya tasidigini dogrular.
    @Test
    void plcInfoDtoMapsFromProjection() {
        LocalDateTime statusDate =
                LocalDateTime.of(2026, 8, 1, 11, 0);

        PlcStatusProjection projection =
                plcProjection(
                        "DTO-PROJECTION-PLC",
                        "10.60.0.2",
                        "NOCOMM",
                        statusDate
                );

        PlcInfoDto dto =
                PlcInfoDto.fromProjection(projection);

        assertThat(dto.getPlcId())
                .isEqualTo("DTO-PROJECTION-PLC");

        assertThat(dto.getPlcIp())
                .isEqualTo("10.60.0.2");

        assertThat(dto.getStatus())
                .isEqualTo("NOCOMM");

        assertThat(dto.getLastStatusDate())
                .isEqualTo(statusDate);
    }

    // LineInfoDto.fromEntity sonucunun line entity alanlarini DTO'ya tasidigini dogrular.
    @Test
    void lineInfoDtoMapsFromEntity() {
        LocalDateTime statusDate =
                LocalDateTime.of(2026, 8, 2, 10, 0);

        LineInfo lineInfo = new LineInfo();

        lineInfo.setLineId("DTO-LINE");
        lineInfo.setLineName("DTO Line");
        lineInfo.setStatus("RUN");
        lineInfo.setLastStatusDate(statusDate);

        LineInfoDto dto =
                LineInfoDto.fromEntity(lineInfo);

        assertThat(dto.getLineId())
                .isEqualTo("DTO-LINE");

        assertThat(dto.getLineName())
                .isEqualTo("DTO Line");

        assertThat(dto.getStatus())
                .isEqualTo("RUN");

        assertThat(dto.getLastStatusDate())
                .isEqualTo(statusDate);
    }

    // LineInfoDto.fromProjection sonucunun latest status projection alanlarini DTO'ya tasidigini dogrular.
    @Test
    void lineInfoDtoMapsFromProjection() {
        LocalDateTime statusDate =
                LocalDateTime.of(2026, 8, 2, 11, 0);

        LineStatusProjection projection =
                lineProjection(
                        "DTO-PROJECTION-LINE",
                        "DTO Projection Line",
                        "STOP",
                        statusDate,
                        5L
                );

        LineInfoDto dto =
                LineInfoDto.fromProjection(projection);

        assertThat(dto.getLineId())
                .isEqualTo("DTO-PROJECTION-LINE");

        assertThat(dto.getLineName())
                .isEqualTo("DTO Projection Line");

        assertThat(dto.getStatus())
                .isEqualTo("STOP");

        assertThat(dto.getLastStatusDate())
                .isEqualTo(statusDate);
    }

    // BarcodeDataDto.fromProjection sonucunun barkod projection alanlarini DTO'ya tasidigini dogrular.
    @Test
    void barcodeDataDtoMapsFromProjection() {
        LocalDateTime createDate =
                LocalDateTime.of(2026, 8, 3, 9, 0);

        LocalDateTime statusDate =
                LocalDateTime.of(2026, 8, 3, 9, 5);

        BarcodeDetailProjection projection =
                barcodeProjection(
                        "DTO-BARCODE",
                        "DTO-LINE",
                        "SENT",
                        createDate,
                        statusDate,
                        "OK"
                );

        BarcodeDataDto dto =
                BarcodeDataDto.fromProjection(projection);

        assertThat(dto.getBarcode())
                .isEqualTo("DTO-BARCODE");

        assertThat(dto.getLineId())
                .isEqualTo("DTO-LINE");

        assertThat(dto.getStatus())
                .isEqualTo("SENT");

        assertThat(dto.getCreDate())
                .isEqualTo(createDate);

        assertThat(dto.getLastStatusDate())
                .isEqualTo(statusDate);

        assertThat(dto.getApiResult())
                .isEqualTo("OK");
    }

    // UserSummaryDto.fromEntity sonucunun sifre tasimadan guvenli kullanici ozeti olusturdugunu dogrular.
    @Test
    void userSummaryDtoMapsFromEntityWithoutPasswordField() {
        LocalDateTime createdAt =
                LocalDateTime.of(2026, 8, 4, 12, 0);

        AppUser appUser = new AppUser();

        appUser.setUsername("dto.user");
        appUser.setFullName("DTO User");
        appUser.setRole(Role.ADMIN);
        appUser.setEnabled(true);
        appUser.setPassword("PlainPasswordShouldNotLeak");
        appUser.setCreatedAt(createdAt);

        UserSummaryDto dto =
                UserSummaryDto.fromEntity(appUser);

        assertThat(dto.getUsername())
                .isEqualTo("dto.user");

        assertThat(dto.getFullName())
                .isEqualTo("DTO User");

        assertThat(dto.getRole())
                .isEqualTo(Role.ADMIN);

        assertThat(dto.isEnabled())
                .isTrue();

        assertThat(dto.getCreatedAt())
                .isEqualTo(createdAt);

        assertThat(UserSummaryDto.class.getDeclaredFields())
                .extracting(Field::getName)
                .doesNotContain("password");
    }

    private PlcStatusProjection plcProjection(
            String plcId,
            String plcIp,
            String status,
            LocalDateTime statusDate
    ) {
        return new PlcStatusProjection() {
            @Override
            public String getPlcId() {
                return plcId;
            }

            @Override
            public String getPlcIp() {
                return plcIp;
            }

            @Override
            public String getStatus() {
                return status;
            }

            @Override
            public LocalDateTime getStatusDate() {
                return statusDate;
            }
        };
    }

    private LineStatusProjection lineProjection(
            String lineId,
            String lineName,
            String status,
            LocalDateTime statusDate,
            Long barcodeCount
    ) {
        return new LineStatusProjection() {
            @Override
            public String getLineId() {
                return lineId;
            }

            @Override
            public String getLineName() {
                return lineName;
            }

            @Override
            public String getStatus() {
                return status;
            }

            @Override
            public LocalDateTime getStatusDate() {
                return statusDate;
            }

            @Override
            public Long getBarcodeCount() {
                return barcodeCount;
            }
        };
    }

    private BarcodeDetailProjection barcodeProjection(
            String barcode,
            String lineId,
            String status,
            LocalDateTime creDate,
            LocalDateTime lastStatusDate,
            String apiResult
    ) {
        return new BarcodeDetailProjection() {
            @Override
            public String getBarcode() {
                return barcode;
            }

            @Override
            public String getLineId() {
                return lineId;
            }

            @Override
            public String getApiResult() {
                return apiResult;
            }

            @Override
            public LocalDateTime getCreDate() {
                return creDate;
            }

            @Override
            public LocalDateTime getLastStatusDate() {
                return lastStatusDate;
            }

            @Override
            public String getStatus() {
                return status;
            }
        };
    }
}
