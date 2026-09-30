package com.sistek.sos.analysis_dashboard.controllers.admin;

import com.sistek.sos.analysis_dashboard.dto.UserCreateDto;
import com.sistek.sos.analysis_dashboard.dto.UserPasswordResetDto;
import com.sistek.sos.analysis_dashboard.dto.UserSummaryDto;
import com.sistek.sos.analysis_dashboard.dto.UserUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.services.AppUserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final AppUserService appUserService;

    public AdminUserController(
            AppUserService appUserService
    ) {
        this.appUserService = appUserService;
    }

    /*
     * Kullanıcı listesini gösterir.
     */
    @GetMapping
    public String userListPage(
            Model model,
            Principal principal
    ) {
        List<UserSummaryDto> users =
                appUserService.getAllUsers();

        model.addAttribute(
                "users",
                users
        );

        model.addAttribute(
                "userCount",
                users.size()
        );

        model.addAttribute(
                "currentUsername",
                principal.getName()
        );

        return "admin/users";
    }

    /*
     * Yeni kullanıcı oluşturma formunu açar.
     */
    @GetMapping("/create")
    public String createUserPage(
            Model model
    ) {
        if (!model.containsAttribute(
                "userCreateDto"
        )) {
            model.addAttribute(
                    "userCreateDto",
                    new UserCreateDto()
            );
        }

        model.addAttribute(
                "roles",
                Role.values()
        );

        return "admin/user-create";
    }

    /*
     * Yeni kullanıcıyı kaydeder.
     */
    @PostMapping("/create")
    public String createUser(
            @Valid
            @ModelAttribute("userCreateDto")
            UserCreateDto userCreateDto,

            BindingResult bindingResult,

            Model model,

            RedirectAttributes redirectAttributes
    ) {
        if (userCreateDto.getPassword() != null
                && !userCreateDto.getPassword().equals(
                userCreateDto.getConfirmPassword()
        )) {
            bindingResult.rejectValue(
                    "confirmPassword",
                    "passwordMismatch",
                    "Şifre ve şifre tekrarı aynı olmalıdır"
            );
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "roles",
                    Role.values()
            );

            return "admin/user-create";
        }

        try {
            appUserService.createUser(
                    userCreateDto
            );

        } catch (InvalidParameterException exception) {
            bindingResult.reject(
                    "createError",
                    exception.getMessage()
            );

            model.addAttribute(
                    "roles",
                    Role.values()
            );

            return "admin/user-create";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Kullanıcı başarıyla oluşturuldu"
        );

        return "redirect:/admin/users";
    }

    /*
     * Kullanıcı düzenleme formunu açar.
     */
    @GetMapping("/{userId}/edit")
    public String editUserPage(
            @PathVariable Long userId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (!model.containsAttribute(
                    "userUpdateDto"
            )) {
                UserUpdateDto userUpdateDto =
                        appUserService.getUserForUpdate(
                                userId
                        );

                model.addAttribute(
                        "userUpdateDto",
                        userUpdateDto
                );
            }

            model.addAttribute(
                    "roles",
                    Role.values()
            );

            return "admin/user-edit";

        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/admin/users";
        }
    }

    /*
     * Düzenlenen kullanıcı bilgilerini kaydeder.
     */
    @PostMapping("/{userId}/edit")
    public String updateUser(
            @PathVariable Long userId,

            @Valid
            @ModelAttribute("userUpdateDto")
            UserUpdateDto userUpdateDto,

            BindingResult bindingResult,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes
    ) {
        userUpdateDto.setId(userId);

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "roles",
                    Role.values()
            );

            return "admin/user-edit";
        }

        try {
            appUserService.updateUser(
                    userId,
                    userUpdateDto,
                    principal.getName()
            );

        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            bindingResult.reject(
                    "updateError",
                    exception.getMessage()
            );

            model.addAttribute(
                    "roles",
                    Role.values()
            );

            return "admin/user-edit";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Kullanıcı bilgileri başarıyla güncellendi"
        );

        return "redirect:/admin/users";
    }

    /*
     * Şifre sıfırlama formunu açar.
     */
    @GetMapping("/{userId}/reset-password")
    public String resetPasswordPage(
            @PathVariable Long userId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (!model.containsAttribute(
                    "userPasswordResetDto"
            )) {
                UserPasswordResetDto passwordResetDto =
                        appUserService.getUserForPasswordReset(
                                userId
                        );

                model.addAttribute(
                        "userPasswordResetDto",
                        passwordResetDto
                );
            }

            return "admin/user-password-reset";

        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/admin/users";
        }
    }

    /*
     * Kullanıcının yeni şifresini kaydeder.
     */
    @PostMapping("/{userId}/reset-password")
    public String resetUserPassword(
            @PathVariable Long userId,

            @Valid
            @ModelAttribute("userPasswordResetDto")
            UserPasswordResetDto userPasswordResetDto,

            BindingResult bindingResult,

            RedirectAttributes redirectAttributes
    ) {
        userPasswordResetDto.setId(userId);

        if (userPasswordResetDto.getNewPassword() != null
                && !userPasswordResetDto.getNewPassword().equals(
                userPasswordResetDto.getConfirmPassword()
        )) {
            bindingResult.rejectValue(
                    "confirmPassword",
                    "passwordMismatch",
                    "Yeni şifre ve şifre tekrarı aynı olmalıdır"
            );
        }

        if (bindingResult.hasErrors()) {
            return "admin/user-password-reset";
        }

        try {
            appUserService.resetUserPassword(
                    userId,
                    userPasswordResetDto
            );

        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            bindingResult.reject(
                    "passwordResetError",
                    exception.getMessage()
            );

            return "admin/user-password-reset";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Kullanıcı şifresi başarıyla sıfırlandı"
        );

        return "redirect:/admin/users";
    }

    /*
     * Kullanıcı hesabını aktif veya pasif yapar.
     */
    @PostMapping("/{userId}/toggle-status")
    public String toggleUserStatus(
            @PathVariable Long userId,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserSummaryDto updatedUser =
                    appUserService.toggleUserStatus(
                            userId,
                            principal.getName()
                    );

            String successMessage =
                    updatedUser.isEnabled()
                            ? "Kullanıcı aktif hale getirildi"
                            : "Kullanıcı pasif hale getirildi";

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    successMessage
            );

        } catch (
                InvalidParameterException
                | ResourceNotFoundException exception
        ) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/admin/users";
    }
}
