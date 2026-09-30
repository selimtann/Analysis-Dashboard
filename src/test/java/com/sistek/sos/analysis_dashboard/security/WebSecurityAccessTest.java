package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class WebSecurityAccessTest
        extends AbstractIntegrationTest {

    private static final String API_USER_USERNAME =
            "web.api-user";

    private static final String PASSWORD =
            "WebPass123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUpWebUsers() {
        saveUserIfMissing(
                API_USER_USERNAME,
                Role.API_USER
        );
    }

    // Giris yapmamis kullanicinin ana sayfadan login ekranina yonlendirildigini dogrular.
    @Test
    void anonymousUserIsRedirectedToLoginForHomePage()
            throws Exception {

        mockMvc.perform(
                get("/")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // USER rolunun normal web ana sayfasina erisebildigini dogrular.
    @Test
    void userRoleCanAccessHomePage()
            throws Exception {

        mockMvc.perform(
                get("/")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    // ADMIN rolunun admin paneline erisebildigini dogrular.
    @Test
    void adminRoleCanAccessAdminPage()
            throws Exception {

        mockMvc.perform(
                get("/admin")
                        .with(user("web.admin").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    // USER rolunun admin paneline erisemedigini dogrular.
    @Test
    void userRoleCannotAccessAdminPage()
            throws Exception {

        mockMvc.perform(
                get("/admin")
                        .with(user("web.user").roles("USER"))
        )
                .andExpect(status().isForbidden());
    }

    // API_USER rolunun web ana sayfasina erisemedigini dogrular.
    @Test
    void apiUserRoleCannotAccessHomePage()
            throws Exception {

        mockMvc.perform(
                get("/")
                        .with(user("web.api").roles("API_USER"))
        )
                .andExpect(status().isForbidden());
    }

    // API_USER rolunun hesap sayfalarina erisemedigini dogrular.
    @Test
    void apiUserRoleCannotAccessAccountPages()
            throws Exception {

        mockMvc.perform(
                get("/account/change-password")
                        .with(user("web.api").roles("API_USER"))
        )
                .andExpect(status().isForbidden());
    }

    // API_USER web form login denediginde panele alinmayip apiOnly parametresiyle login'e doner.
    @Test
    void apiUserCannotLoginToWebPanel()
            throws Exception {

        mockMvc.perform(
                formLogin("/login")
                        .user(API_USER_USERNAME)
                        .password(PASSWORD)
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?apiOnly"));
    }

    private void saveUserIfMissing(
            String username,
            Role role
    ) {
        if (appUserRepository.existsByUsername(username)) {
            return;
        }

        AppUser appUser = new AppUser();

        appUser.setUsername(username);
        appUser.setFullName(username);
        appUser.setRole(role);
        appUser.setEnabled(true);
        appUser.setMustChangePassword(false);
        appUser.setPassword(
                passwordEncoder.encode(PASSWORD)
        );

        appUserRepository.save(appUser);
    }
}
