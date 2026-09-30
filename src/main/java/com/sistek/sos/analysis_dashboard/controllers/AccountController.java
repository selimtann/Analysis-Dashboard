package com.sistek.sos.analysis_dashboard.controllers;

import com.sistek.sos.analysis_dashboard.dto.ChangeOwnPasswordDto;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.services.AppUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final AppUserService appUserService;
    private final SecurityContextLogoutHandler logoutHandler;

    public AccountController(
            AppUserService appUserService
    ) {
        this.appUserService = appUserService;
        this.logoutHandler =
                new SecurityContextLogoutHandler();
    }

    /*
     * Giriş yapmış ADMIN veya USER kullanıcısına
     * kendi şifresini değiştirme formunu gösterir.
     */
    @GetMapping("/change-password")
    public String changePasswordPage(
            Model model
    ) {
        if (!model.containsAttribute(
                "changeOwnPasswordDto"
        )) {
            model.addAttribute(
                    "changeOwnPasswordDto",
                    new ChangeOwnPasswordDto()
            );
        }

        return "account/change-password";
    }

    /*
     * Giriş yapmış kullanıcının mevcut şifresini
     * doğrular ve yeni şifresini kaydeder.
     */
    @PostMapping("/change-password")
    public String changeOwnPassword(
            @Valid
            @ModelAttribute("changeOwnPasswordDto")
            ChangeOwnPasswordDto changeOwnPasswordDto,

            BindingResult bindingResult,

            Authentication authentication,

            HttpServletRequest request,

            HttpServletResponse response
    ) {
        if (changeOwnPasswordDto.getNewPassword() != null
                && !Objects.equals(
                changeOwnPasswordDto.getNewPassword(),
                changeOwnPasswordDto.getConfirmPassword()
        )) {
            bindingResult.rejectValue(
                    "confirmPassword",
                    "passwordMismatch",
                    "Yeni şifre ve şifre tekrarı aynı olmalıdır"
            );
        }

        if (bindingResult.hasErrors()) {
            return "account/change-password";
        }

        try {
            appUserService.changeOwnPassword(
                    authentication.getName(),
                    changeOwnPasswordDto
            );

        } catch (
                InvalidParameterException
                        | ResourceNotFoundException exception
        ) {
            bindingResult.reject(
                    "changePasswordError",
                    exception.getMessage()
            );

            return "account/change-password";
        }

        logoutHandler.logout(
                request,
                response,
                authentication
        );

        return "redirect:/login?passwordChanged";
    }
}
