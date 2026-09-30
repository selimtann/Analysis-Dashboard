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

    public Long getId() {
        return id;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    @Override
    public Collection<? extends GrantedAuthority>
    getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}