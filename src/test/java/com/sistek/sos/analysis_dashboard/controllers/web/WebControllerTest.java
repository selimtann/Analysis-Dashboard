package com.sistek.sos.analysis_dashboard.controllers.web;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.LineInfo;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.repositories.LineInfoRepository;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class WebControllerTest
        extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LineInfoRepository lineInfoRepository;

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Login sayfasinin herkese acik olup login template'ini dondurdugunu dogrular.
    @Test
    void loginPageReturnsLoginView()
            throws Exception {

        mockMvc.perform(
                get("/login")
        )
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // Ana sayfanin PLC ve line sayaclarini model'e ekledigini dogrular.
    @Test
    void homePageAddsCountsToModel()
            throws Exception {

        saveLineInfo(
                "WEB-HOME-LINE",
                "Web Home Line",
                "RUN",
                LocalDateTime.of(2026, 7, 1, 8, 0)
        );

        savePlcInfo(
                "WEB-HOME-PLC",
                "10.30.0.1",
                "ACTIVE",
                LocalDateTime.of(2026, 7, 1, 8, 0)
        );

        mockMvc.perform(
                get("/")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("lineCount", 1L))
                .andExpect(model().attribute("plcCount", 1L));
    }

    // PLC listesinin ADMIN kullanici icin admin aksiyon bayragini actigini dogrular.
    @Test
    void plcListShowsAdminFlagForAdmin()
            throws Exception {

        savePlcInfo(
                "WEB-ADMIN-PLC",
                "10.30.0.2",
                "ACTIVE",
                LocalDateTime.of(2026, 7, 2, 8, 0)
        );

        mockMvc.perform(
                get("/plcs")
                        .with(user("web.admin").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("plc-list"))
                .andExpect(model().attribute("plcCount", 1))
                .andExpect(model().attribute("isAdmin", true))
                .andExpect(model().attribute("plcList", hasSize(1)));
    }

    // PLC listesinin USER kullanici icin admin aksiyon bayragini kapali tuttugunu dogrular.
    @Test
    void plcListHidesAdminFlagForUser()
            throws Exception {

        savePlcInfo(
                "WEB-USER-PLC",
                "10.30.0.3",
                "PASSIVE",
                LocalDateTime.of(2026, 7, 2, 9, 0)
        );

        mockMvc.perform(
                get("/plcs")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("plc-list"))
                .andExpect(model().attribute("plcCount", 1))
                .andExpect(model().attribute("isAdmin", false))
                .andExpect(model().attribute("plcList", hasSize(1)));
    }

    // Line listesinin line kayitlarini ve toplam sayiyi model'e ekledigini dogrular.
    @Test
    void lineListAddsLinesAndCountToModel()
            throws Exception {

        saveLineInfo(
                "WEB-LIST-LINE-1",
                "Web List Line 1",
                "RUN",
                LocalDateTime.of(2026, 7, 3, 8, 0)
        );

        saveLineInfo(
                "WEB-LIST-LINE-2",
                "Web List Line 2",
                "STOP",
                LocalDateTime.of(2026, 7, 3, 9, 0)
        );

        mockMvc.perform(
                get("/lines")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("line-list"))
                .andExpect(model().attribute("lineCount", 2))
                .andExpect(model().attribute("lineList", hasSize(2)));
    }

    // Olmayan line detay isteginin line listesine yonlendirildigini dogrular.
    @Test
    void lineDetailRedirectsMissingLineToList()
            throws Exception {

        mockMvc.perform(
                get("/lines/MISSING-WEB-LINE")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lines"));
    }

    // Line detay sayfasinin negatif page ve buyuk size degerlerini guvenli sinirlara cektigini dogrular.
    @Test
    void lineDetailNormalizesPaginationBounds()
            throws Exception {

        saveLineInfo(
                "WEB-DETAIL-LINE",
                "Web Detail Line",
                "RUN",
                LocalDateTime.of(2026, 7, 4, 8, 0)
        );

        mockMvc.perform(
                get("/lines/WEB-DETAIL-LINE")
                        .queryParam("page", "-5")
                        .queryParam("size", "200")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("line-detail"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("pageSize", 100))
                .andExpect(model().attribute("totalPages", 0))
                .andExpect(model().attribute("totalItems", 0L));
    }

    // Line detay sayfasinin fazla buyuk page istegini son sayfaya yonlendirdigini dogrular.
    @Test
    void lineDetailRedirectsOutOfRangePageToLastPage()
            throws Exception {

        saveLineInfo(
                "WEB-PAGE-LINE",
                "Web Page Line",
                "RUN",
                LocalDateTime.of(2026, 7, 5, 8, 0)
        );

        for (int index = 1; index <= 11; index++) {
            insertBarcode(
                    "WEB-PAGE-BARCODE-" + index,
                    "WEB-PAGE-LINE",
                    LocalDateTime.of(2026, 7, 5, 8, index)
            );
        }

        mockMvc.perform(
                get("/lines/WEB-PAGE-LINE")
                        .queryParam("page", "5")
                        .queryParam("size", "10")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/lines/WEB-PAGE-LINE?page=1&size=10"
                ));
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
                "SENT"
        );
    }
}
