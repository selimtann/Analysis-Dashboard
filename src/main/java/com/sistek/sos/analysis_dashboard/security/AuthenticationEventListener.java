package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.services.SecurityLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AuthenticationEventListener {

    private final SecurityLogService securityLogService;

    public AuthenticationEventListener(
            SecurityLogService securityLogService
    ) {
        this.securityLogService = securityLogService;
    }

    /*
     * Başarılı kimlik doğrulama olaylarını kaydeder.
     *
     * Bu olay form login ve HTTP Basic girişlerinde
     * Spring Security tarafından otomatik yayınlanır.
     */
    @EventListener
    public void handleAuthenticationSuccess(
            AuthenticationSuccessEvent event
    ) {
        Authentication authentication =
                event.getAuthentication();

        String username =
                normalizeUsername(
                        authentication.getName()
                );

        String description =
                "Başarılı giriş yapıldı";

        try {
            securityLogService.saveLog(
                    SecurityEventType.LOGIN_SUCCESS,
                    username,
                    null,
                    description,
                    resolveClientIpAddress()
            );
        } catch (RuntimeException exception) {
            /*
             * Güvenlik kaydı yazılamasa bile başarılı
             * kullanıcı girişini bozmayız.
             */
        }
    }

    /*
     * Hatalı kullanıcı adı, hatalı şifre veya pasif hesap
     * gibi başarısız kimlik doğrulama olaylarını kaydeder.
     */
    @EventListener
    public void handleAuthenticationFailure(
            AbstractAuthenticationFailureEvent event
    ) {
        Authentication authentication =
                event.getAuthentication();

        String username =
                authentication == null
                        ? null
                        : normalizeUsername(
                        authentication.getName()
                );

        String failureReason =
                event.getException() == null
                        ? "Bilinmeyen kimlik doğrulama hatası"
                        : event.getException()
                        .getClass()
                        .getSimpleName();

        String description =
                "Başarısız giriş denemesi: "
                        + failureReason;

        try {
            securityLogService.saveLog(
                    SecurityEventType.LOGIN_FAILURE,
                    username,
                    null,
                    description,
                    resolveClientIpAddress()
            );
        } catch (RuntimeException exception) {
            /*
             * Loglama hatası login hata akışını
             * ikinci kez bozmamalıdır.
             */
        }
    }

    // Aktif HTTP isteginden proxy basliklarini dikkate alarak istemci IP adresini cozer.
    private String resolveClientIpAddress() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes)
                        RequestContextHolder
                                .getRequestAttributes();

        if (attributes == null) {
            return null;
        }

        HttpServletRequest request =
                attributes.getRequest();

        String forwardedFor =
                request.getHeader("X-Forwarded-For");

        if (forwardedFor != null
                && !forwardedFor.isBlank()) {
            return firstForwardedAddress(
                    forwardedFor
            );
        }

        String realIp =
                request.getHeader("X-Real-IP");

        if (realIp != null
                && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }

    // X-Forwarded-For birden fazla adres iceriyorsa ilk adresi istemci IP'si olarak secer.
    private String firstForwardedAddress(
            String forwardedFor
    ) {
        int separatorIndex =
                forwardedFor.indexOf(',');

        if (separatorIndex < 0) {
            return forwardedFor.trim();
        }

        return forwardedFor
                .substring(
                        0,
                        separatorIndex
                )
                .trim();
    }

    // Anonim veya bos kullanici adlarini loglarda null, digerlerini trim edilmis bicimde tutar.
    private String normalizeUsername(
            String username
    ) {
        if (username == null
                || username.isBlank()
                || "anonymousUser".equals(username)) {
            return null;
        }

        return username.trim();
    }
}
