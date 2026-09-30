package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.services.SecurityLogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityLogoutSuccessHandler
        implements LogoutSuccessHandler {

    private final SecurityLogService securityLogService;

    public SecurityLogoutSuccessHandler(
            SecurityLogService securityLogService
    ) {
        this.securityLogService = securityLogService;
    }

    // Basarili web cikisini loglar ve kullaniciyi /login?logout adresine yonlendirir.
    @Override
    public void onLogoutSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        String username =
                authentication == null
                        ? null
                        : authentication.getName();

        try {
            securityLogService.saveLog(
                    SecurityEventType.LOGOUT,
                    username,
                    null,
                    "Kullanıcı oturumunu kapattı",
                    resolveClientIpAddress(request)
            );
        } catch (RuntimeException exception) {
            /*
             * Loglama hatası çıkış işlemini bozmaz.
             */
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/login?logout"
        );
    }

    // Logout isteginden proxy basliklari veya uzak adres yardimiyla istemci IP'sini bulur.
    private String resolveClientIpAddress(
            HttpServletRequest request
    ) {
        String forwardedFor =
                request.getHeader("X-Forwarded-For");

        if (forwardedFor != null
                && !forwardedFor.isBlank()) {

            int separatorIndex =
                    forwardedFor.indexOf(',');

            if (separatorIndex >= 0) {
                return forwardedFor
                        .substring(
                                0,
                                separatorIndex
                        )
                        .trim();
            }

            return forwardedFor.trim();
        }

        String realIp =
                request.getHeader("X-Real-IP");

        if (realIp != null
                && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }
}
