package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserSecurityTest {

    // CustomUserPrincipal'in AppUser alanlarini Spring Security UserDetails formatina tasidigini dogrular.
    @Test
    void customUserPrincipalMapsAppUserFieldsAndAuthorities() {
        AppUser appUser =
                appUser(
                        "principal.admin",
                        "encoded-password",
                        Role.ADMIN,
                        true,
                        true
                );

        CustomUserPrincipal principal =
                new CustomUserPrincipal(appUser);

        assertThat(principal.getUsername())
                .isEqualTo("principal.admin");

        assertThat(principal.getPassword())
                .isEqualTo("encoded-password");

        assertThat(principal.isEnabled())
                .isTrue();

        assertThat(principal.isMustChangePassword())
                .isTrue();

        assertThat(principal.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
    }

    // Pasif AppUser icin principal'in enabled durumunu false tasidigini dogrular.
    @Test
    void customUserPrincipalKeepsDisabledState() {
        AppUser appUser =
                appUser(
                        "principal.disabled",
                        "encoded-password",
                        Role.USER,
                        false,
                        false
                );

        CustomUserPrincipal principal =
                new CustomUserPrincipal(appUser);

        assertThat(principal.isEnabled())
                .isFalse();

        assertThat(principal.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    // UserDetailsService'in var olan kullaniciyi CustomUserPrincipal olarak yukledigini dogrular.
    @Test
    void customUserDetailsServiceLoadsExistingUser() {
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);

        AppUser appUser =
                appUser(
                        "details.api",
                        "encoded-password",
                        Role.API_USER,
                        true,
                        false
                );

        when(appUserRepository.findByUsername("details.api"))
                .thenReturn(Optional.of(appUser));

        CustomUserDetailsService service =
                new CustomUserDetailsService(appUserRepository);

        UserDetails userDetails =
                service.loadUserByUsername("details.api");

        assertThat(userDetails)
                .isInstanceOf(CustomUserPrincipal.class);

        assertThat(userDetails.getUsername())
                .isEqualTo("details.api");

        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_API_USER");
    }

    // UserDetailsService'in olmayan kullanici icin UsernameNotFoundException firlattigini dogrular.
    @Test
    void customUserDetailsServiceRejectsMissingUser() {
        AppUserRepository appUserRepository =
                mock(AppUserRepository.class);

        when(appUserRepository.findByUsername("missing.user"))
                .thenReturn(Optional.empty());

        CustomUserDetailsService service =
                new CustomUserDetailsService(appUserRepository);

        assertThatThrownBy(() ->
                service.loadUserByUsername("missing.user")
        )
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("missing.user");
    }

    private AppUser appUser(
            String username,
            String password,
            Role role,
            boolean enabled,
            boolean mustChangePassword
    ) {
        AppUser appUser = new AppUser();

        appUser.setUsername(username);
        appUser.setPassword(password);
        appUser.setFullName(username);
        appUser.setRole(role);
        appUser.setEnabled(enabled);
        appUser.setMustChangePassword(mustChangePassword);

        return appUser;
    }
}
