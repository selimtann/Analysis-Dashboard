package com.sistek.sos.analysis_dashboard.controllers;

import com.sistek.sos.analysis_dashboard.entities.SecurityLog;
import com.sistek.sos.analysis_dashboard.services.SecurityLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/security-logs")
public class SecurityLogController {

    private static final int DEFAULT_LOG_LIMIT = 100;

    private final SecurityLogService securityLogService;

    public SecurityLogController(
            SecurityLogService securityLogService
    ) {
        this.securityLogService = securityLogService;
    }

    /*
     * Son güvenlik kayıtlarını yalnızca ADMIN
     * kullanıcısına gösterir.
     *
     * /admin/** adresleri SecurityConfig içinde
     * zaten ADMIN rolüyle korunmaktadır.
     */
    @GetMapping
    public String securityLogsPage(
            Model model
    ) {
        List<SecurityLog> securityLogs =
                securityLogService.getRecentLogs(
                        DEFAULT_LOG_LIMIT
                );

        model.addAttribute(
                "securityLogs",
                securityLogs
        );

        model.addAttribute(
                "displayedLogCount",
                securityLogs.size()
        );

        return "admin/security-logs";
    }
}