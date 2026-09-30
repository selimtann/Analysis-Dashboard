package com.sistek.sos.analysis_dashboard.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    // Giris formunu gosteren Thymeleaf sablonunu dondurur; POST /login islemini Spring Security karsilar.
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
