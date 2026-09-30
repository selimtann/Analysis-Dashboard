package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.AbstractIntegrationTest;
import com.sistek.sos.analysis_dashboard.dto.UserCreateDto;
import com.sistek.sos.analysis_dashboard.dto.UserPasswordResetDto;
import com.sistek.sos.analysis_dashboard.dto.UserSummaryDto;
import com.sistek.sos.analysis_dashboard.dto.UserUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppUserServiceTest
        extends AbstractIntegrationTest {

    @Autowired
    private AppUserService appUserService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetUsers() {
        appUserRepository.deleteAllInBatch();

        saveUser(
                "admin",
                "Test Admin",
                Role.ADMIN,
                true,
                true,
                "AdminPass123!"
        );
    }

    // Ayni username ile ikinci kullanici olusturulmasinin reddedildigini dogrular.
    @Test
    void rejectsDuplicateUsername() {
        UserCreateDto dto = userCreateDto(
                "admin",
                "Duplicate Admin",
                "Duplicate123!",
                Role.USER
        );

        assertThatThrownBy(() -> appUserService.createUser(dto))
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("zaten");
    }

    // Yeni kullanicinin gecici sifresinin hash'lendigini ve DTO'nun sifre tasimadigini dogrular.
    @Test
    void createUserStoresHashedTemporaryPasswordAndReturnsSafeDto() {
        UserCreateDto dto = userCreateDto(
                "created.user",
                "Created User",
                "Created123!",
                Role.USER
        );

        UserSummaryDto summary =
                appUserService.createUser(dto);

        AppUser storedUser = appUserRepository
                .findByUsername("created.user")
                .orElseThrow();

        assertThat(storedUser.isMustChangePassword())
                .isTrue();

        assertThat(storedUser.getPassword())
                .isNotEqualTo("Created123!");

        assertThat(passwordEncoder.matches(
                "Created123!",
                storedUser.getPassword()
        ))
                .isTrue();

        assertThat(summary.getUsername())
                .isEqualTo("created.user");

        assertThat(UserSummaryDto.class.getDeclaredFields())
                .extracting(Field::getName)
                .doesNotContain("password");
    }

    // Sifre sifirlama sonrasi yeni sifrenin hash'lendigini ve zorunlu degisim bayragini dogrular.
    @Test
    void resetPasswordStoresHashedTemporaryPassword() {
        appUserService.createUser(
                userCreateDto(
                        "reset.user",
                        "Reset User",
                        "Original123!",
                        Role.USER
                )
        );

        AppUser user = appUserRepository
                .findByUsername("reset.user")
                .orElseThrow();

        user.setMustChangePassword(false);
        appUserRepository.save(user);

        UserPasswordResetDto resetDto =
                new UserPasswordResetDto(
                        user.getId(),
                        user.getUsername(),
                        "Reset123!",
                        "Reset123!"
                );

        appUserService.resetUserPassword(
                user.getId(),
                resetDto
        );

        AppUser updatedUser = appUserRepository
                .findByUsername("reset.user")
                .orElseThrow();

        assertThat(updatedUser.isMustChangePassword())
                .isTrue();

        assertThat(updatedUser.getPassword())
                .isNotEqualTo("Reset123!");

        assertThat(passwordEncoder.matches(
                "Reset123!",
                updatedUser.getPassword()
        ))
                .isTrue();
    }

    // Admin'in kendi hesabini pasife alamadigini dogrular.
    @Test
    void adminCannotDeactivateOwnAccount() {
        AppUser admin = appUserRepository
                .findByUsername("admin")
                .orElseThrow();

        UserUpdateDto updateDto =
                new UserUpdateDto(
                        admin.getId(),
                        admin.getUsername(),
                        admin.getFullName(),
                        Role.ADMIN,
                        false
                );

        assertThatThrownBy(() ->
                appUserService.updateUser(
                        admin.getId(),
                        updateDto,
                        "admin"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("Kendi hesab");
    }

    // Sistemdeki son aktif admin hesabinin pasife alinamadigini dogrular.
    @Test
    void lastActiveAdminCannotBeDeactivated() {
        AppUser admin = appUserRepository
                .findByUsername("admin")
                .orElseThrow();

        UserUpdateDto updateDto =
                new UserUpdateDto(
                        admin.getId(),
                        admin.getUsername(),
                        admin.getFullName(),
                        Role.ADMIN,
                        false
                );

        assertThatThrownBy(() ->
                appUserService.updateUser(
                        admin.getId(),
                        updateDto,
                        "another-admin"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessageContaining("son aktif admin");
    }

    private UserCreateDto userCreateDto(
            String username,
            String fullName,
            String password,
            Role role
    ) {
        UserCreateDto dto = new UserCreateDto();

        dto.setUsername(username);
        dto.setFullName(fullName);
        dto.setPassword(password);
        dto.setConfirmPassword(password);
        dto.setRole(role);
        dto.setEnabled(true);

        return dto;
    }

    private AppUser saveUser(
            String username,
            String fullName,
            Role role,
            boolean enabled,
            boolean mustChangePassword,
            String rawPassword
    ) {
        AppUser appUser = new AppUser();

        appUser.setUsername(username);
        appUser.setFullName(fullName);
        appUser.setRole(role);
        appUser.setEnabled(enabled);
        appUser.setMustChangePassword(mustChangePassword);
        appUser.setPassword(
                passwordEncoder.encode(rawPassword)
        );

        return appUserRepository.saveAndFlush(appUser);
    }
}
