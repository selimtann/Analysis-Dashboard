package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final boolean enabled;
    private final boolean mustChangePassword;
    private final Collection<? extends GrantedAuthority> authorities;

    // Veritabani kullanicisini Spring Security'nin anlayacagi kimlik ve ROLE_* authority yapisina cevirir.
    public CustomUserPrincipal(
            AppUser appUser
    ) {
        this.id = appUser.getId();
        this.username = appUser.getUsername();
        this.password = appUser.getPassword();
        this.enabled = appUser.isEnabled();
        this.mustChangePassword =
                appUser.isMustChangePassword();

        this.authorities = List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + appUser.getRole().name()
                )
        );
    }

    // Servis veya controller katmaninda gerektiğinde kullanilmak uzere veritabani kullanici kimligini dondurur.
    public Long getId() {
        return id;
    }

    // Ilk giris veya admin sifirlama sonrasi parola degisimi gerekip gerekmedigini bildirir.
    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    // URL yetkilendirmesinde kullanilan ROLE_ADMIN, ROLE_USER veya ROLE_API_USER bilgisini dondurur.
    @Override
    public Collection<? extends GrantedAuthority>
    getAuthorities() {
        return authorities;
    }

    // Spring Security'nin kimlik dogrulamada karsilastiracagi saklanmis BCrypt hash'ini dondurur.
    @Override
    public String getPassword() {
        return password;
    }

    // Kimligi dogrulanan hesabin kullanici adini dondurur.
    @Override
    public String getUsername() {
        return username;
    }

    // Projede hesap son kullanma tarihi tutulmadigi icin hesabi suresi dolmamis kabul eder.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // Projede ayri bir kilit alani olmadigi icin hesabi kilitli degil kabul eder.
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    // Projede credential son kullanma tarihi tutulmadigi icin parolayi suresi dolmamis kabul eder.
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Veritabanindaki enabled alanini Spring Security hesap aktifligi olarak kullanir.
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
