package com.sistek.sos.analysis_dashboard.controllers;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.entities.SecurityLog;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import com.sistek.sos.analysis_dashboard.repositories.SecurityLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class AccountAndSecurityLogControllerTest
        extends AbstractIntegrationTest {

    private static final String PASSWORD =
            "AccountPass123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private SecurityLogRepository securityLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearSecurityLogs() {
        securityLogRepository.deleteAllInBatch();
    }

    // Access denied sayfasinin herkese acik view'i dondurdugunu dogrular.
    @Test
    void accessDeniedPageReturnsView()
            throws Exception {

        mockMvc.perform(
                get("/access-denied")
        )
                .andExpect(status().isOk())
                .andExpect(view().name("access-denied"));
    }

    // Sifre degistirme sayfasinin form DTO'sunu model'e ekledigini dogrular.
    @Test
    void changePasswordPageAddsFormDto()
            throws Exception {

        mockMvc.perform(
                get("/account/change-password")
                        .with(user("account.view").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("account/change-password"))
                .andExpect(model().attributeExists(
                        "changeOwnPasswordDto"
                ));
    }

    // Sifre tekrar uyusmazsa sifre degistirme formunun hata ile geri donduruldugunu dogrular.
    @Test
    void changePasswordRejectsMismatchConfirmation()
            throws Exception {

        saveUser(
                "account.mismatch",
                Role.USER,
                false
        );

        mockMvc.perform(
                post("/account/change-password")
                        .with(user("account.mismatch").roles("USER"))
                        .with(csrf())
                        .param("currentPassword", PASSWORD)
                        .param("newPassword", "NewAccount123!")
                        .param("confirmPassword", "OtherAccount123!")
        )
                .andExpect(status().isOk())
                .andExpect(view().name("account/change-password"))
                .andExpect(model().attributeHasFieldErrors(
                        "changeOwnPasswordDto",
                        "confirmPassword"
                ));
    }

    // Mevcut sifre hataliysa formun global hata ile geri donduruldugunu dogrular.
    @Test
    void changePasswordRejectsWrongCurrentPassword()
            throws Exception {

        saveUser(
                "account.wrong-current",
                Role.USER,
                false
        );

        mockMvc.perform(
                post("/account/change-password")
                        .with(user("account.wrong-current").roles("USER"))
                        .with(csrf())
                        .param("currentPassword", "WrongAccount123!")
                        .param("newPassword", "NewAccount123!")
                        .param("confirmPassword", "NewAccount123!")
        )
                .andExpect(status().isOk())
                .andExpect(view().name("account/change-password"))
                .andExpect(model().attributeHasErrors(
                        "changeOwnPasswordDto"
                ));
    }

    // Gecerli sifre degisikliginin sifreyi hash'leyip kullaniciyi login sayfasina yonlendirdigini dogrular.
    @Test
    void changePasswordRedirectsAndPersistsNewPassword()
            throws Exception {

        saveUser(
                "account.success",
                Role.USER,
                true
        );

        mockMvc.perform(
                post("/account/change-password")
                        .with(user("account.success").roles("USER"))
                        .with(csrf())
                        .param("currentPassword", PASSWORD)
                        .param("newPassword", "ChangedAccount123!")
                        .param("confirmPassword", "ChangedAccount123!")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?passwordChanged"));

        AppUser updatedUser =
                appUserRepository
                        .findByUsername("account.success")
                        .orElseThrow();

        assertThat(passwordEncoder.matches(
                "ChangedAccount123!",
                updatedUser.getPassword()
        ))
                .isTrue();

        assertThat(updatedUser.isMustChangePassword())
                .isFalse();
    }

    // Admin security log sayfasinin son kayitlari ve sayiyi model'e ekledigini dogrular.
    @Test
    void securityLogsPageAddsRecentLogsToModel()
            throws Exception {

        saveSecurityLog(
                SecurityEventType.LOGIN_SUCCESS,
                "log.actor.one",
                "Login success"
        );

        saveSecurityLog(
                SecurityEventType.LOGOUT,
                "log.actor.two",
                "Logout"
        );

        mockMvc.perform(
                get("/admin/security-logs")
                        .with(user("security.admin").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/security-logs"))
                .andExpect(model().attribute("displayedLogCount", 2))
                .andExpect(model().attribute(
                        "securityLogs",
                        hasSize(2)
                ));
    }

    // USER rolunun security log admin sayfasina erisemedigini dogrular.
    @Test
    void securityLogsPageRejectsUserRole()
            throws Exception {

        mockMvc.perform(
                get("/admin/security-logs")
                        .with(user("security.user").roles("USER"))
        )
                .andExpect(status().isForbidden());
    }

    private AppUser saveUser(
            String username,
            Role role,
            boolean mustChangePassword
    ) {
        AppUser appUser =
                appUserRepository
                        .findByUsername(username)
                        .orElseGet(AppUser::new);

        appUser.setUsername(username);
        appUser.setFullName(username);
        appUser.setRole(role);
        appUser.setEnabled(true);
        appUser.setMustChangePassword(mustChangePassword);
        appUser.setPassword(
                passwordEncoder.encode(PASSWORD)
        );

        return appUserRepository.saveAndFlush(appUser);
    }

    private void saveSecurityLog(
            SecurityEventType eventType,
            String actorUsername,
            String description
    ) {
        SecurityLog securityLog = new SecurityLog();

        securityLog.setEventType(eventType);
        securityLog.setActorUsername(actorUsername);
        securityLog.setDescription(description);
        securityLog.setIpAddress("127.0.0.1");

        securityLogRepository.saveAndFlush(securityLog);
    }
}
