package com.sistek.sos.analysis_dashboard.controllers.admin;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.PlcInfo;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import com.sistek.sos.analysis_dashboard.repositories.PlcInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@AutoConfigureMockMvc
@Sql(scripts = {
        "/sql/create-monitoring-tables.sql",
        "/sql/clean-monitoring-tables.sql"
})
class AdminControllerTest
        extends AbstractIntegrationTest {

    private static final String PASSWORD =
            "AdminControllerPass123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PlcInfoRepository plcInfoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Admin dashboard sayfasinin kullanici sayisini model'e ekledigini dogrular.
    @Test
    void adminDashboardAddsUserCountToModel()
            throws Exception {

        int expectedUserCount =
                appUserRepository.findAll().size();

        mockMvc.perform(
                get("/admin")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute(
                        "userCount",
                        (long) expectedUserCount
                ));
    }

    // Kullanici listesinin mevcut kullanicilari ve aktif admin adini model'e ekledigini dogrular.
    @Test
    void userListPageAddsUsersAndCurrentUsernameToModel()
            throws Exception {

        saveUser(
                "admin.list.target",
                "Admin List Target",
                Role.USER,
                true
        );

        int expectedUserCount =
                appUserRepository.findAll().size();

        mockMvc.perform(
                get("/admin/users")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute(
                        "userCount",
                        expectedUserCount
                ))
                .andExpect(model().attribute(
                        "currentUsername",
                        "admin.controller"
                ));
    }

    // Yeni kullanici formunun bos DTO ve rol secenekleriyle acildigini dogrular.
    @Test
    void createUserPageAddsFormBackingObjects()
            throws Exception {

        mockMvc.perform(
                get("/admin/users/create")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-create"))
                .andExpect(model().attributeExists(
                        "userCreateDto",
                        "roles"
                ));
    }

    // Sifre tekrari uyusmayan kullanici formunun tekrar forma dondugunu dogrular.
    @Test
    void createUserRejectsPasswordMismatch()
            throws Exception {

        mockMvc.perform(
                post("/admin/users/create")
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("username", "admin.mismatch")
                        .param("fullName", "Admin Mismatch")
                        .param("password", "Mismatch123!")
                        .param("confirmPassword", "Other123!")
                        .param("role", "USER")
                        .param("enabled", "true")
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-create"))
                .andExpect(model().attributeExists("roles"))
                .andExpect(model().attributeHasFieldErrors(
                        "userCreateDto",
                        "confirmPassword"
                ));
    }

    // Gecerli kullanici formunun yeni kullaniciyi kaydedip listeye yonlendirdigini dogrular.
    @Test
    void createUserRedirectsAndPersistsUser()
            throws Exception {

        String username =
                "admin.create." + System.nanoTime();

        mockMvc.perform(
                post("/admin/users/create")
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("username", username)
                        .param("fullName", "Admin Created User")
                        .param("password", "Created123!")
                        .param("confirmPassword", "Created123!")
                        .param("role", "USER")
                        .param("enabled", "true")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        AppUser storedUser =
                appUserRepository
                        .findByUsername(username)
                        .orElseThrow();

        assertThat(storedUser.getFullName())
                .isEqualTo("Admin Created User");

        assertThat(storedUser.isMustChangePassword())
                .isTrue();
    }

    // Kullanici duzenleme formunun var olan kullanicinin bilgileriyle acildigini dogrular.
    @Test
    void editUserPageAddsExistingUserToModel()
            throws Exception {

        AppUser targetUser =
                saveUser(
                        "admin.edit.target",
                        "Admin Edit Target",
                        Role.USER,
                        true
                );

        mockMvc.perform(
                get("/admin/users/{userId}/edit", targetUser.getId())
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-edit"))
                .andExpect(model().attributeExists(
                        "userUpdateDto",
                        "roles"
                ));
    }

    // Kullanici guncelleme formunun bilgileri kaydedip listeye yonlendirdigini dogrular.
    @Test
    void updateUserRedirectsAndPersistsChanges()
            throws Exception {

        AppUser targetUser =
                saveUser(
                        "admin.update.target",
                        "Admin Update Target",
                        Role.USER,
                        true
                );

        mockMvc.perform(
                post("/admin/users/{userId}/edit", targetUser.getId())
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("fullName", "Admin Updated Target")
                        .param("role", "API_USER")
                        .param("enabled", "true")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        AppUser updatedUser =
                appUserRepository
                        .findByUsername("admin.update.target")
                        .orElseThrow();

        assertThat(updatedUser.getFullName())
                .isEqualTo("Admin Updated Target");

        assertThat(updatedUser.getRole())
                .isEqualTo(Role.API_USER);
    }

    // Admin tarafindan sifre sifirlamanin yeni hash olusturup gecici sifre bayragini actigini dogrular.
    @Test
    void resetUserPasswordRedirectsAndStoresTemporaryPassword()
            throws Exception {

        AppUser targetUser =
                saveUser(
                        "admin.reset.target",
                        "Admin Reset Target",
                        Role.USER,
                        true
                );

        targetUser.setMustChangePassword(false);
        appUserRepository.saveAndFlush(targetUser);

        mockMvc.perform(
                post(
                        "/admin/users/{userId}/reset-password",
                        targetUser.getId()
                )
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("newPassword", "ResetByAdmin123!")
                        .param("confirmPassword", "ResetByAdmin123!")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        AppUser updatedUser =
                appUserRepository
                        .findByUsername("admin.reset.target")
                        .orElseThrow();

        assertThat(passwordEncoder.matches(
                "ResetByAdmin123!",
                updatedUser.getPassword()
        ))
                .isTrue();

        assertThat(updatedUser.isMustChangePassword())
                .isTrue();
    }

    // Kullanici durum degistirme isleminin hesabi pasife alip listeye yonlendirdigini dogrular.
    @Test
    void toggleUserStatusRedirectsAndDisablesUser()
            throws Exception {

        AppUser targetUser =
                saveUser(
                        "admin.toggle.target",
                        "Admin Toggle Target",
                        Role.USER,
                        true
                );

        mockMvc.perform(
                post(
                        "/admin/users/{userId}/toggle-status",
                        targetUser.getId()
                )
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        AppUser updatedUser =
                appUserRepository
                        .findByUsername("admin.toggle.target")
                        .orElseThrow();

        assertThat(updatedUser.isEnabled())
                .isFalse();
    }

    // Admin PLC listesinin ortak plc-list template'ini admin modunda actigini dogrular.
    @Test
    void adminPlcListAddsAdminModelAttributes()
            throws Exception {

        savePlcInfo(
                "ADMIN-LIST-PLC",
                "10.40.0.1",
                "ACTIVE",
                LocalDateTime.of(2026, 7, 6, 8, 0)
        );

        mockMvc.perform(
                get("/admin/plcs")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("plc-list"))
                .andExpect(model().attribute("plcCount", 1))
                .andExpect(model().attribute("isAdmin", true))
                .andExpect(model().attribute("plcList", hasSize(1)));
    }

    // Yeni PLC formunun bos DTO ile acildigini dogrular.
    @Test
    void createPlcPageAddsEmptyDto()
            throws Exception {

        mockMvc.perform(
                get("/admin/plcs/new")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/plc-create"))
                .andExpect(model().attributeExists("plcCreateDto"));
    }

    // Gecerli PLC formunun yeni PLC kaydini olusturup listeye yonlendirdigini dogrular.
    @Test
    void createPlcRedirectsAndPersistsPlc()
            throws Exception {

        mockMvc.perform(
                post("/admin/plcs")
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("plcId", "ADMIN-CREATE-PLC")
                        .param("plcIp", "10.40.0.2")
                        .param("status", "active")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/plcs"))
                .andExpect(flash().attributeExists("successMessage"));

        PlcInfo storedPlc =
                plcInfoRepository
                        .findById("ADMIN-CREATE-PLC")
                        .orElseThrow();

        assertThat(storedPlc.getPlcIp())
                .isEqualTo("10.40.0.2");

        assertThat(storedPlc.getStatus())
                .isEqualTo("ACTIVE");
    }

    // Mevcut PLC duzenleme formunun PLC ID ve guncelleme DTO'su ile acildigini dogrular.
    @Test
    void editPlcPageAddsExistingPlcToModel()
            throws Exception {

        savePlcInfo(
                "ADMIN-EDIT-PLC",
                "10.40.0.3",
                "PASSIVE",
                LocalDateTime.of(2026, 7, 6, 9, 0)
        );

        mockMvc.perform(
                get("/admin/plcs/{plcId}/edit", "ADMIN-EDIT-PLC")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(view().name("admin/plc-edit"))
                .andExpect(model().attribute("plcId", "ADMIN-EDIT-PLC"))
                .andExpect(model().attributeExists("plcUpdateDto"));
    }

    // Olmayan PLC duzenleme isteginin hata mesajiyla listeye yonlendirildigini dogrular.
    @Test
    void editPlcPageRedirectsMissingPlcToList()
            throws Exception {

        mockMvc.perform(
                get("/admin/plcs/{plcId}/edit", "MISSING-ADMIN-PLC")
                        .with(user("admin.controller").roles("ADMIN"))
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/plcs"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    // Gecerli PLC guncelleme formunun kaydi degistirip listeye yonlendirdigini dogrular.
    @Test
    void updatePlcRedirectsAndPersistsChanges()
            throws Exception {

        savePlcInfo(
                "ADMIN-UPDATE-PLC",
                "10.40.0.4",
                "ACTIVE",
                LocalDateTime.of(2026, 7, 6, 10, 0)
        );

        mockMvc.perform(
                post("/admin/plcs/{plcId}/edit", "ADMIN-UPDATE-PLC")
                        .with(user("admin.controller").roles("ADMIN"))
                        .with(csrf())
                        .param("plcIp", "10.40.0.5")
                        .param("status", "nocomm")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/plcs"))
                .andExpect(flash().attributeExists("successMessage"));

        PlcInfo updatedPlc =
                plcInfoRepository
                        .findById("ADMIN-UPDATE-PLC")
                        .orElseThrow();

        assertThat(updatedPlc.getPlcIp())
                .isEqualTo("10.40.0.5");

        assertThat(updatedPlc.getStatus())
                .isEqualTo("NOCOMM");
    }

    private AppUser saveUser(
            String username,
            String fullName,
            Role role,
            boolean enabled
    ) {
        AppUser appUser =
                appUserRepository
                        .findByUsername(username)
                        .orElseGet(AppUser::new);

        appUser.setUsername(username);
        appUser.setFullName(fullName);
        appUser.setRole(role);
        appUser.setEnabled(enabled);
        appUser.setMustChangePassword(false);
        appUser.setPassword(
                passwordEncoder.encode(PASSWORD)
        );

        return appUserRepository.saveAndFlush(appUser);
    }

    private void savePlcInfo(
            String plcId,
            String plcIp,
            String status,
            LocalDateTime lastStatusDate
    ) {
        PlcInfo plcInfo = new PlcInfo();

        plcInfo.setPlcId(plcId);
        plcInfo.setPlcIp(plcIp);
        plcInfo.setStatus(status);
        plcInfo.setLastStatusDate(lastStatusDate);

        plcInfoRepository.saveAndFlush(plcInfo);
    }
}
