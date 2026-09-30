package com.sistek.sos.analysis_dashboard.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccessDeniedController {

    // Yetkisi yetersiz web kullanicilarina ozel 403 sayfasini gosterir.
    @GetMapping("/access-denied")
    public String accessDeniedPage() {
        return "access-denied";
    }
}
