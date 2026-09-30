package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.services.SecurityLogService;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SecurityEventHandlerTest {

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    // Basarili authentication event'inin LOGIN_SUCCESS log kaydi istedigini dogrular.
    @Test
    void authenticationSuccessEventWritesLoginSuccessLog() {
        SecurityLogService securityLogService =
                mock(SecurityLogService.class);

        AuthenticationEventListener listener =
                new AuthenticationEventListener(securityLogService);

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                "X-Forwarded-For",
                "198.51.100.50, 198.51.100.51"
        );

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request)
        );

        listener.handleAuthenticationSuccess(
                new AuthenticationSuccessEvent(
                        new TestingAuthenticationToken(
                                " event.success ",
                                "password"
                        )
                )
        );

        verify(securityLogService)
                .saveLog(
                        eq(SecurityEventType.LOGIN_SUCCESS),
                        eq("event.success"),
                        eq(null),
                        any(String.class),
                        eq("198.51.100.50")
                );
    }

    // Hatali authentication event'inin LOGIN_FAILURE log kaydi istedigini dogrular.
    @Test
    void authenticationFailureEventWritesLoginFailureLog() {
        SecurityLogService securityLogService =
                mock(SecurityLogService.class);

        AuthenticationEventListener listener =
                new AuthenticationEventListener(securityLogService);

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader(
                "X-Real-IP",
                "203.0.113.60"
        );

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request)
        );

        listener.handleAuthenticationFailure(
                new AuthenticationFailureBadCredentialsEvent(
                        new TestingAuthenticationToken(
                                "event.failure",
                                "password"
                        ),
                        new BadCredentialsException("Bad credentials")
                )
        );

        verify(securityLogService)
                .saveLog(
                        eq(SecurityEventType.LOGIN_FAILURE),
                        eq("event.failure"),
                        eq(null),
                        any(String.class),
                        eq("203.0.113.60")
                );
    }

    // Logout handler'in LOGOUT log kaydi yazip login logout adresine yonlendirdigini dogrular.
    @Test
    void logoutSuccessHandlerWritesLogoutLogAndRedirects()
            throws ServletException, IOException {

        SecurityLogService securityLogService =
                mock(SecurityLogService.class);

        SecurityLogoutSuccessHandler handler =
                new SecurityLogoutSuccessHandler(securityLogService);

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setContextPath("/dashboard");
        request.addHeader(
                "X-Forwarded-For",
                "192.0.2.70, 192.0.2.71"
        );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "logout.user",
                        "password"
                );

        handler.onLogoutSuccess(
                request,
                response,
                authentication
        );

        verify(securityLogService)
                .saveLog(
                        eq(SecurityEventType.LOGOUT),
                        eq("logout.user"),
                        eq(null),
                        any(String.class),
                        eq("192.0.2.70")
                );

        assertThat(response.getRedirectedUrl())
                .isEqualTo("/dashboard/login?logout");
    }

    // Logout loglama hatasi olsa bile kullanicinin logout redirect'inin bozulmadigini dogrular.
    @Test
    void logoutSuccessHandlerStillRedirectsWhenLoggingFails()
            throws ServletException, IOException {

        SecurityLogService securityLogService =
                mock(SecurityLogService.class);

        doThrow(new RuntimeException("log failed"))
                .when(securityLogService)
                .saveLog(
                        any(),
                        any(),
                        any(),
                        any(),
                        any()
                );

        SecurityLogoutSuccessHandler handler =
                new SecurityLogoutSuccessHandler(securityLogService);

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        handler.onLogoutSuccess(
                request,
                response,
                new TestingAuthenticationToken(
                        "logout.failure",
                        "password"
                )
        );

        assertThat(response.getRedirectedUrl())
                .isEqualTo("/login?logout");
    }
}
