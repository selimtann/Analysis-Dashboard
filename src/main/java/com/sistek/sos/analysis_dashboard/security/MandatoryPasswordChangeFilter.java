package com.sistek.sos.analysis_dashboard.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class MandatoryPasswordChangeFilter
        extends OncePerRequestFilter {

    private static final String CHANGE_PASSWORD_PATH =
            "/account/change-password";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (!mustForcePasswordChange(authentication)) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestPath = request.getServletPath();

        if (isAllowedPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        response.sendRedirect(
                request.getContextPath()
                        + CHANGE_PASSWORD_PATH
                        + "?required"
        );
    }

    private boolean mustForcePasswordChange(
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication
                instanceof AnonymousAuthenticationToken) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        return principal instanceof CustomUserPrincipal
                customUserPrincipal
                && customUserPrincipal.isMustChangePassword();
    }

    private boolean isAllowedPath(
            String requestPath
    ) {
        return requestPath.equals(CHANGE_PASSWORD_PATH)
                || requestPath.equals("/logout")
                || requestPath.equals("/login")
                || requestPath.equals("/access-denied")
                || requestPath.equals("/error")
                || requestPath.equals("/favicon.ico")
                || requestPath.startsWith("/css/")
                || requestPath.startsWith("/js/")
                || requestPath.startsWith("/images/");
    }
}