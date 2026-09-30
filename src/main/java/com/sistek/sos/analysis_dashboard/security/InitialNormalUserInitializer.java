package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InitialNormalUserInitializer
        implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-user.username}")
    private String userUsername;

    @Value("${app.initial-user.password}")
    private String userPassword;

    @Value("${app.initial-user.full-name}")
    private String userFullName;

    public InitialNormalUserInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Uygulama baslangicinda yapilandirilan normal kullanici mevcut degilse BCrypt parolayla olusturur.
    @Override
    public void run(ApplicationArguments args) {

        if (appUserRepository.existsByUsername(userUsername)) {
            return;
        }

        AppUser user = new AppUser();

        user.setUsername(userUsername);
        user.setPassword(
                passwordEncoder.encode(userPassword)
        );
        user.setFullName(userFullName);
        user.setRole(Role.USER);
        user.setEnabled(true);

        appUserRepository.save(user);
    }
}
