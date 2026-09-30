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
public class InitialAdminInitializer
        implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-admin.username}")
    private String adminUsername;

    @Value("${app.initial-admin.password}")
    private String adminPassword;

    @Value("${app.initial-admin.full-name}")
    private String adminFullName;

    public InitialAdminInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Uygulama baslangicinda ortam degiskenlerindeki bilgilerle ilk admin yoksa olusturur.
    @Override
    public void run(ApplicationArguments args) {

        if (appUserRepository.existsByUsername(adminUsername)) {
            return;
        }

        AppUser admin = new AppUser();

        admin.setUsername(adminUsername);
        admin.setPassword(
                passwordEncoder.encode(adminPassword)
        );
        admin.setFullName(adminFullName);
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);

        /*
         * Başlangıç adminine verilen şifre geçicidir.
         * Admin ilk web girişinde kendi şifresini
         * değiştirmek zorunda olacaktır.
         */
        admin.setMustChangePassword(true);

        appUserRepository.save(admin);
    }
}
