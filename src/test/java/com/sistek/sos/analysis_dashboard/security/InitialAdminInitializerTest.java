package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class InitialAdminInitializerTest
        extends AbstractIntegrationTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Baslangic admin kullanicisinin dogru rol ve hash'li sifreyle olustugunu dogrular.
    @Test
    void createsInitialAdminWithHashedTemporaryPassword() {
        AppUser admin = appUserRepository
                .findByUsername("admin")
                .orElseThrow();

        assertThat(admin.getRole())
                .isEqualTo(Role.ADMIN);

        assertThat(admin.isEnabled())
                .isTrue();

        assertThat(admin.isMustChangePassword())
                .isTrue();

        assertThat(admin.getPassword())
                .isNotEqualTo("AdminPass123!");

        assertThat(passwordEncoder.matches(
                "AdminPass123!",
                admin.getPassword()
        ))
                .isTrue();
    }
}
