package com.sistek.sos.analysis_dashboard.controllers.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.dto.PlcCreateDto;
import com.sistek.sos.analysis_dashboard.dto.PlcUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import com.sistek.sos.analysis_dashboard.repositories.LineInfoRepository;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class ApiControllerTest
        extends AbstractIntegrationTest {

    private static final String ADMIN_USERNAME =
            "api.admin";

    private static final String API_USER_USERNAME =
            "api.reader";

    private static final String WEB_USER_USERNAME =
            "api.web-user";

    private static final String PASSWORD =
            "ApiPass123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private LineInfoRepository lineInfoRepository;

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUpApiUsers() {
        saveUserIfMissing(
                ADMIN_USERNAME,
                Role.ADMIN
        );

        saveUserIfMissing(
                API_USER_USERNAME,
                Role.API_USER
        );

        saveUserIfMissing(
                WEB_USER_USERNAME,
                Role.USER
        );
    }

    // Kimlik bilgisi olmayan API isteginin 401 Unauthorized dondugunu dogrular.
    @Test
    void anonymousRequestToApiReturnsUnauthorized()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/dashboard/stats")
        )
                .andExpect(status().isUnauthorized());
    }

    // Normal USER rolunun API okuma endpointlerine erisemedigini dogrular.
    @Test
    void userRoleCannotReadApi()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/dashboard/stats")
                        .with(httpBasic(
                                WEB_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isForbidden());
    }

    // API_USER rolunun GET endpointlerinden dashboard istatistiklerini okuyabildigini dogrular.
    @Test
    void apiUserCanReadDashboardStats()
            throws Exception {

        saveLineInfo(
                "API-DASH-LINE",
                "API Dashboard Line",
                "RUN",
                LocalDateTime.of(2026, 6, 1, 8, 0)
        );

        insertBarcode(
                "API-DASH-ERROR",
                "API-DASH-LINE",
                "ERROR",
                LocalDateTime.of(2026, 6, 1, 9, 0)
        );

        insertBarcode(
                "API-DASH-SENT",
                "API-DASH-LINE",
                "SENT",
                LocalDateTime.of(2026, 6, 1, 10, 0)
        );

        insertBarcode(
                "API-DASH-NEW",
                "API-DASH-LINE",
                "NEW",
                LocalDateTime.of(2026, 6, 1, 11, 0)
        );

        savePlcInfo(
                "API-DASH-PLC",
                "10.20.0.1",
                "ACTIVE",
                LocalDateTime.of(2026, 6, 1, 8, 0)
        );

        mockMvc.perform(
                get("/api/v1/dashboard/stats")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.error").doesNotExist())
                .andExpect(jsonPath("$.data.totalLines").value(1))
                .andExpect(jsonPath("$.data.runningLines").value(1))
                .andExpect(jsonPath("$.data.totalPlcs").value(1))
                .andExpect(jsonPath("$.data.totalBarcodes").value(3))
                .andExpect(jsonPath("$.data.errorBarcodes").value(1))
                .andExpect(jsonPath("$.data.successBarcodes").value(1))
                .andExpect(jsonPath("$.data.pendingBarcodes").value(1));
    }

    // API_USER rolunun API uzerinden PLC olusturamadigini dogrular.
    @Test
    void apiUserCannotCreatePlc()
            throws Exception {

        PlcCreateDto request =
                new PlcCreateDto(
                        "API-FORBIDDEN-PLC",
                        "10.20.0.2",
                        "ACTIVE"
                );

        mockMvc.perform(
                post("/api/v1/plcs")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                objectMapper.writeValueAsString(
                                        request
                                )
                        )
        )
                .andExpect(status().isForbidden());
    }

    // ADMIN rolunun API uzerinden PLC olusturabildigini dogrular.
    @Test
    void adminCanCreatePlcThroughApi()
            throws Exception {

        PlcCreateDto request =
                new PlcCreateDto(
                        "API-CREATE-PLC",
                        "10.20.0.3",
                        "active"
                );

        mockMvc.perform(
                post("/api/v1/plcs")
                        .with(httpBasic(
                                ADMIN_USERNAME,
                                PASSWORD
                        ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                objectMapper.writeValueAsString(
                                        request
                                )
                        )
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.plcId").value(
                        "API-CREATE-PLC"
                ))
                .andExpect(jsonPath("$.data.plcIp").value(
                        "10.20.0.3"
                ))
                .andExpect(jsonPath("$.data.status").value(
                        "ACTIVE"
                ));
    }

    // Gecersiz PLC body hatasinin su an generic hata mesaji dondugunu ve detay sizdirmadigini dogrular.
    @Test
    void createPlcWithInvalidBodyReturnsGenericErrorWithoutInternalDetails()
            throws Exception {

        String request =
                """
                {
                  "plcId": "",
                  "plcIp": "10.20.0.4",
                  "status": "ACTIVE"
                }
                """;

        mockMvc.perform(
                post("/api/v1/plcs")
                        .with(httpBasic(
                                ADMIN_USERNAME,
                                PASSWORD
                        ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request)
        )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error").value(
                        "An unexpected error occurred"
                ));
    }

    // ADMIN rolunun API uzerinden PLC bilgilerini guncelleyebildigini dogrular.
    @Test
    void adminCanUpdatePlcThroughApi()
            throws Exception {

        savePlcInfo(
                "API-UPDATE-PLC",
                "10.20.0.10",
                "ACTIVE",
                LocalDateTime.of(2026, 6, 1, 8, 0)
        );

        PlcUpdateDto request =
                new PlcUpdateDto(
                        "10.20.0.11",
                        "passive"
                );

        mockMvc.perform(
                put("/api/v1/plcs/API-UPDATE-PLC")
                        .with(httpBasic(
                                ADMIN_USERNAME,
                                PASSWORD
                        ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                objectMapper.writeValueAsString(
                                        request
                                )
                        )
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.plcId").value(
                        "API-UPDATE-PLC"
                ))
                .andExpect(jsonPath("$.data.plcIp").value(
                        "10.20.0.11"
                ))
                .andExpect(jsonPath("$.data.status").value(
                        "PASSIVE"
                ));
    }

    // Gecersiz page parametresinin 400 ve ApiResponse hata formati dondugunu dogrular.
    @Test
    void getPlcsRejectsInvalidPageParameter()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/plcs")
                        .queryParam("page", "-1")
                        .queryParam("size", "20")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error").value(
                        "Page must be greater than or equal to 0"
                ));
    }

    // Gecersiz size parametresinin 400 ve ApiResponse hata formati dondugunu dogrular.
    @Test
    void getLinesRejectsInvalidSizeParameter()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/lines")
                        .queryParam("page", "0")
                        .queryParam("size", "101")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value(
                        "Size must be between 1 and 100"
                ));
    }

    // Sayisal olmayan page parametresinin guvenli ve kisa hata mesaji dondugunu dogrular.
    @Test
    void getBarcodesRejectsNonNumericPageParameter()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/barcodes")
                        .queryParam("page", "abc")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value(
                        "Invalid value for parameter: page"
                ));
    }

    // Olmayan PLC id'sinin 404 ve ApiResponse hata formati dondugunu dogrular.
    @Test
    void getPlcByIdReturnsNotFoundApiResponse()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/plcs/MISSING-PLC")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error").value(
                        "PLC not found with id: MISSING-PLC"
                ));
    }

    // Line liste endpointinin PagedResponseDto alanlarini dogru dondurdugunu dogrular.
    @Test
    void getLinesReturnsPagedDtoResponse()
            throws Exception {

        saveLineInfo(
                "API-LINE-1",
                "API Line 1",
                "RUN",
                LocalDateTime.of(2026, 6, 2, 8, 0)
        );

        saveLineInfo(
                "API-LINE-2",
                "API Line 2",
                "STOP",
                LocalDateTime.of(2026, 6, 2, 9, 0)
        );

        mockMvc.perform(
                get("/api/v1/lines")
                        .queryParam("page", "0")
                        .queryParam("size", "1")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].lineId").value(
                        "API-LINE-1"
                ))
                .andExpect(jsonPath("$.data.currentPage").value(0))
                .andExpect(jsonPath("$.data.totalItems").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(1));
    }

    // Barkod API'sinin search, status ve lineId filtrelerini birlikte uyguladigini dogrular.
    @Test
    void getBarcodesAppliesSearchStatusAndLineFilters()
            throws Exception {

        saveLineInfo(
                "API-BAR-LINE-1",
                "API Barcode Line 1",
                "RUN",
                LocalDateTime.of(2026, 6, 3, 8, 0)
        );

        saveLineInfo(
                "API-BAR-LINE-2",
                "API Barcode Line 2",
                "RUN",
                LocalDateTime.of(2026, 6, 3, 8, 0)
        );

        insertBarcode(
                "KEEP-001",
                "API-BAR-LINE-1",
                "SENT",
                LocalDateTime.of(2026, 6, 3, 9, 0)
        );

        insertBarcode(
                "KEEP-ERROR",
                "API-BAR-LINE-1",
                "ERROR",
                LocalDateTime.of(2026, 6, 3, 10, 0)
        );

        insertBarcode(
                "KEEP-OTHER-LINE",
                "API-BAR-LINE-2",
                "SENT",
                LocalDateTime.of(2026, 6, 3, 11, 0)
        );

        mockMvc.perform(
                get("/api/v1/barcodes")
                        .queryParam("search", "keep")
                        .queryParam("status", "sent")
                        .queryParam("lineId", "API-BAR-LINE-1")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].barcode").value(
                        "KEEP-001"
                ))
                .andExpect(jsonPath("$.data.items[0].lineId").value(
                        "API-BAR-LINE-1"
                ))
                .andExpect(jsonPath("$.data.items[0].status").value(
                        "SENT"
                ));
    }

    // Olmayan line icin line barkod endpointinin 404 dondugunu dogrular.
    @Test
    void getLineBarcodesReturnsNotFoundForMissingLine()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/lines/MISSING-LINE/barcodes")
                        .with(httpBasic(
                                API_USER_USERNAME,
                                PASSWORD
                        ))
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value(
                        "Line not found with id: MISSING-LINE"
                ));
    }

    private void saveUserIfMissing(
            String username,
            Role role
    ) {
        if (appUserRepository.existsByUsername(username)) {
            return;
        }

        AppUser appUser = new AppUser();

        appUser.setUsername(username);
        appUser.setFullName(username);
        appUser.setRole(role);
        appUser.setEnabled(true);
        appUser.setMustChangePassword(false);
        appUser.setPassword(
                passwordEncoder.encode(PASSWORD)
        );

        appUserRepository.save(appUser);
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
