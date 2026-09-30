package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.entities.SecurityLog;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.repositories.SecurityLogRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecurityLogServiceTest
        extends AbstractIntegrationTest {

    @Autowired
    private SecurityLogService securityLogService;

    @Autowired
    private SecurityLogRepository securityLogRepository;

    @BeforeEach
    void clearLogs() {
        securityLogRepository.deleteAllInBatch();
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    // Yeni security log kaydinin trim edilmis alanlarla veritabanina yazildigini dogrular.
    @Test
    void saveLogStoresTrimmedFieldsAndExplicitIp() {
        SecurityLog savedLog =
                securityLogService.saveLog(
                        SecurityEventType.LOGIN_SUCCESS,
                        " actor.user ",
                        " target.user ",
                        " Login succeeded ",
                        " 10.50.0.1 "
                );

        SecurityLog storedLog =
                securityLogRepository
                        .findById(savedLog.getId())
                        .orElseThrow();

        assertThat(storedLog.getEventType())
                .isEqualTo(SecurityEventType.LOGIN_SUCCESS);

        assertThat(storedLog.getActorUsername())
                .isEqualTo("actor.user");

        assertThat(storedLog.getTargetUsername())
                .isEqualTo("target.user");

        assertThat(storedLog.getDescription())
                .isEqualTo("Login succeeded");

        assertThat(storedLog.getIpAddress())
                .isEqualTo("10.50.0.1");
    }

    // IP verilmeyince X-Forwarded-For header'indaki ilk adresin kullanildigini dogrular.
    @Test
    void saveLogUsesFirstForwardedForAddressWhenIpIsMissing() {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                "X-Forwarded-For",
                "198.51.100.10, 198.51.100.11"
        );

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request)
        );

        SecurityLog savedLog =
                securityLogService.saveLog(
                        SecurityEventType.LOGIN_FAILURE,
                        "forwarded.actor",
                        null,
                        "Login failed",
                        null
                );

        assertThat(savedLog.getIpAddress())
                .isEqualTo("198.51.100.10");
    }

    // X-Forwarded-For yoksa X-Real-IP header'inin kullanildigini dogrular.
    @Test
    void saveLogUsesRealIpHeaderWhenForwardedForIsMissing() {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                "X-Real-IP",
                "203.0.113.20"
        );

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request)
        );

        SecurityLog savedLog =
                securityLogService.saveLog(
                        SecurityEventType.LOGOUT,
                        "real-ip.actor",
                        null,
                        "Logout",
                        null
                );

        assertThat(savedLog.getIpAddress())
                .isEqualTo("203.0.113.20");
    }

    // Uzun actor, target, aciklama ve IP alanlarinin kolon limitlerine kirpildigini dogrular.
    @Test
    void saveLogTruncatesLongFieldsToColumnLimits() {
        SecurityLog savedLog =
                securityLogService.saveLog(
                        SecurityEventType.USER_UPDATED,
                        "a".repeat(60),
                        "t".repeat(60),
                        "d".repeat(510),
                        "1".repeat(50)
                );

        assertThat(savedLog.getActorUsername())
                .hasSize(50);

        assertThat(savedLog.getTargetUsername())
                .hasSize(50);

        assertThat(savedLog.getDescription())
                .hasSize(500);

        assertThat(savedLog.getIpAddress())
                .hasSize(45);
    }

    // Event type bos birakilirsa InvalidParameterException firlatildigini dogrular.
    @Test
    void saveLogRejectsNullEventType() {
        assertThatThrownBy(() ->
                securityLogService.saveLog(
                        null,
                        "actor",
                        "target",
                        "Description",
                        "127.0.0.1"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("olay");
    }

    // Aciklama bos birakilirsa InvalidParameterException firlatildigini dogrular.
    @Test
    void saveLogRejectsBlankDescription() {
        assertThatThrownBy(() ->
                securityLogService.saveLog(
                        SecurityEventType.LOGIN_SUCCESS,
                        "actor",
                        "target",
                        "   ",
                        "127.0.0.1"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("bo");
    }

    // Recent log limitinin istenen sayida kayit dondurdugunu dogrular.
    @Test
    void getRecentLogsHonorsLimit() {
        securityLogService.saveLog(
                SecurityEventType.LOGIN_SUCCESS,
                "actor.one",
                null,
                "First log",
                "127.0.0.1"
        );

        securityLogService.saveLog(
                SecurityEventType.LOGOUT,
                "actor.two",
                null,
                "Second log",
                "127.0.0.1"
        );

        securityLogService.saveLog(
                SecurityEventType.LOGIN_FAILURE,
                "actor.three",
                null,
                "Third log",
                "127.0.0.1"
        );

        List<SecurityLog> recentLogs =
                securityLogService.getRecentLogs(2);

        assertThat(recentLogs)
                .hasSize(2);
    }

    // Recent log limitinin 1 ile 200 arasinda olmak zorunda oldugunu dogrular.
    @Test
    void getRecentLogsRejectsInvalidLimits() {
        assertThatThrownBy(() ->
                securityLogService.getRecentLogs(0)
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("1 ile 200");

        assertThatThrownBy(() ->
                securityLogService.getRecentLogs(201)
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("1 ile 200");
    }
}
