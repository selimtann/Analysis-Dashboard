package com.sistek.sos.analysis_dashboard.controllers.admin;

import com.sistek.sos.analysis_dashboard.services.AppUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserService appUserService;

    public AdminController(
            AppUserService appUserService
    ) {
        this.appUserService = appUserService;
    }

    // Admin ana ekraninda gosterilecek toplam kullanici sayisini hazirlar.
    @GetMapping
    public String adminDashboard(
            Model model
    ) {
        model.addAttribute(
                "userCount",
                appUserService.getUserCount()
        );

        return "admin/dashboard";
    }
}
