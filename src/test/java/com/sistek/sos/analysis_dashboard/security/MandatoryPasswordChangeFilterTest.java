package com.sistek.sos.analysis_dashboard.security;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class MandatoryPasswordChangeFilterTest {

    private final MandatoryPasswordChangeFilter filter =
            new MandatoryPasswordChangeFilter();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // mustChangePassword true olan kullanicinin korunan sayfadan sifre degistirme ekranina yonlendirildigini dogrular.
    @Test
    void redirectsUserWithMandatoryPasswordChangeFromProtectedPage()
            throws ServletException, IOException {

        authenticate(
                "filter.must-change",
                true
        );

        MockHttpServletRequest request =
                requestForPath(
                        "/dashboard",
                        "/"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isEqualTo(
                        "/dashboard/account/change-password?required"
                );

        assertThat(filterChain.getRequest())
                .isNull();
    }

    // mustChangePassword true olsa bile sifre degistirme sayfasina izin verildigini dogrular.
    @Test
    void allowsChangePasswordPageForMandatoryPasswordUser()
            throws ServletException, IOException {

        authenticate(
                "filter.allowed-change",
                true
        );

        MockHttpServletRequest request =
                requestForPath(
                        "",
                        "/account/change-password"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isNull();

        assertThat(filterChain.getRequest())
                .isSameAs(request);
    }

    // mustChangePassword true olsa bile logout istegine izin verildigini dogrular.
    @Test
    void allowsLogoutForMandatoryPasswordUser()
            throws ServletException, IOException {

        authenticate(
                "filter.allowed-logout",
                true
        );

        MockHttpServletRequest request =
                requestForPath(
                        "",
                        "/logout"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isNull();

        assertThat(filterChain.getRequest())
                .isSameAs(request);
    }

    // mustChangePassword false olan kullanicinin korunan sayfaya devam edebildigini dogrular.
    @Test
    void allowsUserWithoutMandatoryPasswordChange()
            throws ServletException, IOException {

        authenticate(
                "filter.normal",
                false
        );

        MockHttpServletRequest request =
                requestForPath(
                        "",
                        "/"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isNull();

        assertThat(filterChain.getRequest())
                .isSameAs(request);
    }

    // Authentication yoksa filtrenin istegi oldugu gibi zincire biraktigini dogrular.
    @Test
    void allowsRequestWithoutAuthentication()
            throws ServletException, IOException {

        MockHttpServletRequest request =
                requestForPath(
                        "",
                        "/"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isNull();

        assertThat(filterChain.getRequest())
                .isSameAs(request);
    }

    // mustChangePassword true olsa bile static asset path'lerine izin verildigini dogrular.
    @Test
    void allowsStaticAssetPathsForMandatoryPasswordUser()
            throws ServletException, IOException {

        authenticate(
                "filter.asset",
                true
        );

        MockHttpServletRequest request =
                requestForPath(
                        "",
                        "/css/app.css"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain =
                new MockFilterChain();

        filter.doFilter(
                request,
                response,
                filterChain
        );

        assertThat(response.getRedirectedUrl())
                .isNull();

        assertThat(filterChain.getRequest())
                .isSameAs(request);
    }

    private void authenticate(
            String username,
            boolean mustChangePassword
    ) {
        AppUser appUser = new AppUser();

        appUser.setUsername(username);
        appUser.setPassword("encoded-password");
        appUser.setFullName(username);
        appUser.setRole(Role.USER);
        appUser.setEnabled(true);
        appUser.setMustChangePassword(mustChangePassword);

        TestingAuthenticationToken authentication =
                new TestingAuthenticationToken(
                        new CustomUserPrincipal(appUser),
                        appUser.getPassword()
                );

        authentication.setAuthenticated(true);

        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);
    }

    private MockHttpServletRequest requestForPath(
            String contextPath,
            String servletPath
    ) {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setContextPath(contextPath);
        request.setServletPath(servletPath);

        return request;
    }
}
