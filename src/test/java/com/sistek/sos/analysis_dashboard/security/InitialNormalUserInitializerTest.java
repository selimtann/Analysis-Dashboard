package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class InitialNormalUserInitializerTest
        extends AbstractIntegrationTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Baslangic normal kullanicinin dogru rol ve hash'li sifreyle olustugunu dogrular.
    @Test
    void createsInitialUserWithHashedPassword() {
        AppUser user = appUserRepository
                .findByUsername("user")
                .orElseThrow();

        assertThat(user.getRole())
                .isEqualTo(Role.USER);

        assertThat(user.isEnabled())
                .isTrue();

        assertThat(user.getPassword())
                .isNotEqualTo("UserPass123!");

        assertThat(passwordEncoder.matches(
                "UserPass123!",
                user.getPassword()
        ))
                .isTrue();
    }
}
