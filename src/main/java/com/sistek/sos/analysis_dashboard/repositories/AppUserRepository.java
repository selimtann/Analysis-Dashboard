package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository
        extends JpaRepository<AppUser, Long> {

    // Login ve hesap islemleri icin kullaniciyi benzersiz kullanici adiyla arar.
    Optional<AppUser> findByUsername(
            String username
    );


    // Yeni hesap veya baslangic kullanicisi olusturmadan once kullanici adi cakismasini kontrol eder.
    boolean existsByUsername(
            String username
    );

    // Son aktif admin korumasinda kullanilan etkin rol sayisini hesaplar.
    long countByRoleAndEnabledTrue(
            Role role
    );
}
