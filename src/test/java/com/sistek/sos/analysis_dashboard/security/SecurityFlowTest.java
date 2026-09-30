package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import com.sistek.sos.analysis_dashboard.repositories.SecurityLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class SecurityFlowTest
        extends AbstractIntegrationTest {

    private static final String PASSWORD =
            "FlowPass123!";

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

    // Basarili form login isleminin LOGIN_SUCCESS guvenlik kaydi olusturdugunu dogrular.
    @Test
    void successfulFormLoginWritesSecurityLog()
            throws Exception {

        upsertUser(
                "flow.success",
                Role.USER,
                false,
                PASSWORD
        );

        mockMvc.perform(
                formLogin("/login")
                        .user("flow.success")
                        .password(PASSWORD)
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertThat(securityLogRepository.findAll())
                .anySatisfy(log -> {
                    assertThat(log.getEventType())
                            .isEqualTo(SecurityEventType.LOGIN_SUCCESS);
                    assertThat(log.getActorUsername())
                            .isEqualTo("flow.success");
                });
    }

    // Hatali form login isleminin LOGIN_FAILURE guvenlik kaydi olusturdugunu dogrular.
    @Test
    void failedFormLoginWritesSecurityLog()
            throws Exception {

        upsertUser(
                "flow.failure",
                Role.USER,
                false,
                PASSWORD
        );

        mockMvc.perform(
                formLogin("/login")
                        .user("flow.failure")
                        .password("WrongPass123!")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        assertThat(securityLogRepository.findAll())
                .anySatisfy(log -> {
                    assertThat(log.getEventType())
                            .isEqualTo(SecurityEventType.LOGIN_FAILURE);
                    assertThat(log.getActorUsername())
                            .isEqualTo("flow.failure");
                });
    }

    // Gecici sifreli kullanicinin login sonrasi sifre degistirme ekranina yonlendigini dogrular.
    @Test
    void temporaryPasswordUserIsRedirectedToChangePasswordAfterLogin()
            throws Exception {

        upsertUser(
                "flow.temporary",
                Role.USER,
                true,
                PASSWORD
        );

        mockMvc.perform(
                formLogin("/login")
                        .user("flow.temporary")
                        .password(PASSWORD)
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/account/change-password?required"
                ));
    }

    // mustChangePassword true olan kullanicinin normal sayfalardan sifre degistirmeye zorlandigini dogrular.
    @Test
    void temporaryPasswordUserCannotOpenHomeBeforeChangingPassword()
            throws Exception {

        AppUser appUser =
                upsertUser(
                        "flow.must-change",
                        Role.USER,
                        true,
                        PASSWORD
                );

        mockMvc.perform(
                get("/")
                        .with(user(
                                new CustomUserPrincipal(appUser)
                        ))
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/account/change-password?required"
                ));
    }

    // Kendi sifresini degistiren kullanicinin mustChangePassword bayraginin kalktigini ve log yazildigini dogrular.
    @Test
    void changeOwnPasswordClearsMustChangePasswordAndWritesSecurityLog()
            throws Exception {

        upsertUser(
                "flow.change-password",
                Role.USER,
                true,
                PASSWORD
        );

        MvcResult loginResult =
                mockMvc.perform(
                        formLogin("/login")
                                .user("flow.change-password")
                                .password(PASSWORD)
                )
                        .andExpect(status().is3xxRedirection())
                        .andExpect(redirectedUrl(
                                "/account/change-password?required"
                        ))
                        .andReturn();

        MockHttpSession session =
                (MockHttpSession) loginResult
                        .getRequest()
                        .getSession(false);

        assertThat(session)
                .isNotNull();

        mockMvc.perform(
                post("/account/change-password")
                        .servletPath("/account/change-password")
                        .session(session)
                        .with(csrf())
                        .param("currentPassword", PASSWORD)
                        .param("newPassword", "NewFlowPass123!")
                        .param("confirmPassword", "NewFlowPass123!")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/login?passwordChanged"
                ));

        AppUser updatedUser =
                appUserRepository
                        .findByUsername("flow.change-password")
                        .orElseThrow();

        assertThat(updatedUser.isMustChangePassword())
                .isFalse();

        assertThat(passwordEncoder.matches(
                "NewFlowPass123!",
                updatedUser.getPassword()
        ))
                .isTrue();

        assertThat(securityLogRepository.findAll())
                .anySatisfy(log -> {
                    assertThat(log.getEventType())
                            .isEqualTo(SecurityEventType.PASSWORD_CHANGED);
                    assertThat(log.getActorUsername())
                            .isEqualTo("flow.change-password");
                    assertThat(log.getTargetUsername())
                            .isEqualTo("flow.change-password");
                });
    }

    // Logout isleminin LOGOUT guvenlik kaydi olusturdugunu dogrular.
    @Test
    void logoutWritesSecurityLog()
            throws Exception {

        AppUser appUser =
                upsertUser(
                        "flow.logout",
                        Role.USER,
                        false,
                        PASSWORD
                );

        mockMvc.perform(
                post("/logout")
                        .with(user(
                                new CustomUserPrincipal(appUser)
                        ))
                        .with(csrf())
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        assertThat(securityLogRepository.findAll())
                .anySatisfy(log -> {
                    assertThat(log.getEventType())
                            .isEqualTo(SecurityEventType.LOGOUT);
                    assertThat(log.getActorUsername())
                            .isEqualTo("flow.logout");
                });
    }

    private AppUser upsertUser(
            String username,
            Role role,
            boolean mustChangePassword,
            String rawPassword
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
                passwordEncoder.encode(rawPassword)
        );

        return appUserRepository.saveAndFlush(appUser);
    }
}
