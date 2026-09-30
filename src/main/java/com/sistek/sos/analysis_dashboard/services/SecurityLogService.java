package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.entities.SecurityLog;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.repositories.SecurityLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
public class SecurityLogService {

    private static final int DESCRIPTION_MAX_LENGTH = 500;
    private static final int USERNAME_MAX_LENGTH = 50;
    private static final int IP_ADDRESS_MAX_LENGTH = 45;

    private final SecurityLogRepository securityLogRepository;

    public SecurityLogService(
            SecurityLogRepository securityLogRepository
    ) {
        this.securityLogRepository = securityLogRepository;
    }

    /*
     * Yeni bir güvenlik olayı kaydeder.
     */
    @Transactional
    public SecurityLog saveLog(
            SecurityEventType eventType,
            String actorUsername,
            String targetUsername,
            String description,
            String ipAddress
    ) {
        if (eventType == null) {
            throw new InvalidParameterException(
                    "Güvenlik olayı türü boş olamaz"
            );
        }

        String normalizedDescription =
                normalizeRequiredText(
                        description,
                        DESCRIPTION_MAX_LENGTH,
                        "Güvenlik kaydı açıklaması boş olamaz"
                );

        SecurityLog securityLog = new SecurityLog();

        securityLog.setEventType(eventType);

        securityLog.setActorUsername(
                normalizeOptionalText(
                        actorUsername,
                        USERNAME_MAX_LENGTH
                )
        );

        securityLog.setTargetUsername(
                normalizeOptionalText(
                        targetUsername,
                        USERNAME_MAX_LENGTH
                )
        );

        securityLog.setDescription(
                normalizedDescription
        );

        securityLog.setIpAddress(
                normalizeOptionalText(
                        resolveIpAddress(ipAddress),
                        IP_ADDRESS_MAX_LENGTH
                )
        );

        return securityLogRepository.save(securityLog);
    }

    /*
     * Tüm güvenlik kayıtlarını en yeni kayıt
     * en üstte olacak şekilde getirir.
     */
    @Transactional(readOnly = true)
    public List<SecurityLog> getAllLogs() {
        return securityLogRepository.findAll(
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt"
                )
        );
    }

    /*
     * Admin panelinde göstermek için sınırlı sayıda
     * son güvenlik kaydını getirir.
     */
    @Transactional(readOnly = true)
    public List<SecurityLog> getRecentLogs(
            int limit
    ) {
        if (limit < 1 || limit > 200) {
            throw new InvalidParameterException(
                    "Kayıt limiti 1 ile 200 arasında olmalıdır"
            );
        }

        return securityLogRepository
                .findAll(
                        PageRequest.of(
                                0,
                                limit,
                                Sort.by(
                                        Sort.Direction.DESC,
                                        "createdAt"
                                )
                        )
                )
                .getContent();
    }

    /*
     * IP bilgisi çağıran sınıf tarafından verilmişse
     * onu kullanır. Verilmemişse aktif HTTP isteğinden
     * istemci IP adresini otomatik olarak bulur.
     */
    private String resolveIpAddress(
            String providedIpAddress
    ) {
        if (providedIpAddress != null
                && !providedIpAddress.isBlank()) {
            return providedIpAddress.trim();
        }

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

    // Virgulle ayrilmis X-Forwarded-For zincirindeki ilk istemci adresini ayiklar.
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

    // Zorunlu log metnini trim eder, boslugu reddeder ve veritabani uzunluguna gore kisaltir.
    private String normalizeRequiredText(
            String value,
            int maxLength,
            String errorMessage
    ) {
        if (value == null || value.isBlank()) {
            throw new InvalidParameterException(
                    errorMessage
            );
        }

        return truncate(
                value.trim(),
                maxLength
        );
    }

    // Istege bagli log metnini normalize eder; bos degerleri null olarak saklar.
    private String normalizeOptionalText(
            String value,
            int maxLength
    ) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return truncate(
                value.trim(),
                maxLength
        );
    }

    // Verilen metni kolon sinirini asmayacak sekilde guvenli uzunluga indirir.
    private String truncate(
            String value,
            int maxLength
    ) {
        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength);
    }
}
