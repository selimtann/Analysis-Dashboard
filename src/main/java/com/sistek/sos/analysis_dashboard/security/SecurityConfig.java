package com.sistek.sos.analysis_dashboard.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Configuration
public class SecurityConfig {

    // Parolalari tek yonlu BCrypt hash'iyle saklamak ve dogrulamak icin ortak encoder saglar.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*
     * MandatoryPasswordChangeFilter bir Spring Bean olduğu için
     * Spring Boot tarafından genel servlet filtresi olarak ayrıca
     * kaydedilmesini engelleriz.
     *
     * Filtreyi aşağıda yalnızca web SecurityFilterChain içine
     * kontrollü biçimde ekleyeceğiz.
     */
    @Bean
    public FilterRegistrationBean<MandatoryPasswordChangeFilter>
    mandatoryPasswordChangeFilterRegistration(
            MandatoryPasswordChangeFilter filter
    ) {
        FilterRegistrationBean<MandatoryPasswordChangeFilter>
                registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    /*
     * REST API güvenlik zinciri
     *
     * /api/v1/** adresleri bu zincire girer.
     * ADMIN tüm desteklenen HTTP metotlarını kullanabilir.
     * API_USER yalnızca GET isteği gönderebilir.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .securityMatcher("/api/v1/**")

                .authorizeHttpRequests(authorize ->
                        authorize

                                /*
                                 * ADMIN ve API_USER API üzerinden
                                 * veri okuyabilir.
                                 */
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/v1/**"
                                )
                                .hasAnyRole(
                                        "ADMIN",
                                        "API_USER"
                                )

                                /*
                                 * API üzerinden veri oluşturma,
                                 * güncelleme ve silme işlemleri
                                 * yalnızca ADMIN rolüne açıktır.
                                 */
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/**"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/v1/**"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/v1/**"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/v1/**"
                                )
                                .hasRole("ADMIN")

                                /*
                                 * Tanımlanmamış diğer HTTP metotları
                                 * güvenlik amacıyla reddedilir.
                                 */
                                .anyRequest()
                                .denyAll()
                )

                /*
                 * API kullanıcı adı ve şifresi
                 * HTTP Basic ile gönderilecek.
                 */
                .httpBasic(
                        Customizer.withDefaults()
                )

                /*
                 * API tarafında oturum oluşturulmaz.
                 */
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                /*
                 * API stateless ve HTTP Basic kullandığı için
                 * yalnızca API güvenlik zincirinde CSRF kapatılır.
                 * Web formlarının CSRF koruması devam eder.
                 */
                .csrf(csrf ->
                        csrf.disable()
                )

                /*
                 * API zincirinde HTML form girişi kullanılmaz.
                 */
                .formLogin(form ->
                        form.disable()
                )

                .logout(logout ->
                        logout.disable()
                );

        return http.build();
    }

    /*
     * Thymeleaf web uygulaması güvenlik zinciri
     */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(
            HttpSecurity http,
            MandatoryPasswordChangeFilter
                    mandatoryPasswordChangeFilter,
            SecurityLogoutSuccessHandler
                    securityLogoutSuccessHandler
    ) throws Exception {

        http
                .authorizeHttpRequests(authorize ->
                        authorize

                                /*
                                 * Giriş ve hata sayfaları herkese açık.
                                 */
                                .requestMatchers(
                                        "/login",
                                        "/access-denied",
                                        "/error",
                                        "/css/**",
                                        "/js/**",
                                        "/images/**"
                                )
                                .permitAll()

                                /*
                                 * API adresleri web oturumuyla açılamaz.
                                 */
                                .requestMatchers("/api/**")
                                .denyAll()

                                /*
                                 * Admin alanı yalnızca ADMIN rolüne açık.
                                 */
                                .requestMatchers("/admin/**")
                                .hasRole("ADMIN")

                                /*
                                 * Hesap işlemleri yalnızca
                                 * ADMIN ve USER rollerine açıktır.
                                 * API_USER bu sayfalara erişemez.
                                 */
                                .requestMatchers("/account/**")
                                .hasAnyRole(
                                        "ADMIN",
                                        "USER"
                                )

                                /*
                                 * Normal web sayfaları:
                                 * ADMIN ve USER erişebilir.
                                 * API_USER erişemez.
                                 */
                                .requestMatchers(
                                        "/",
                                        "/plcs/**",
                                        "/lines/**"
                                )
                                .hasAnyRole(
                                        "ADMIN",
                                        "USER"
                                )

                                /*
                                 * Diğer web adresleri de yalnızca
                                 * ADMIN veya USER tarafından açılabilir.
                                 */
                                .anyRequest()
                                .hasAnyRole(
                                        "ADMIN",
                                        "USER"
                                )
                )

                /*
                 * Zorunlu şifre değişikliği filtresi,
                 * yetkilendirme kararı verilmeden hemen önce çalışır.
                 */
                .addFilterBefore(
                        mandatoryPasswordChangeFilter,
                        AuthorizationFilter.class
                )

                /*
                 * Özel login sayfası.
                 */
                .formLogin(form ->
                        form
                                .loginPage("/login")
                                .loginProcessingUrl("/login")
                                .successHandler(
                                        (request, response, authentication) -> {

                                            boolean isApiUser =
                                                    authentication
                                                            .getAuthorities()
                                                            .stream()
                                                            .anyMatch(authority ->
                                                                    authority
                                                                            .getAuthority()
                                                                            .equals(
                                                                                    "ROLE_API_USER"
                                                                            )
                                                            );

                                            /*
                                             * API_USER web paneline giremez.
                                             */
                                            if (isApiUser) {

                                                SecurityContextLogoutHandler
                                                        logoutHandler =
                                                        new SecurityContextLogoutHandler();

                                                logoutHandler.logout(
                                                        request,
                                                        response,
                                                        authentication
                                                );

                                                response.sendRedirect(
                                                        "/login?apiOnly"
                                                );

                                                return;
                                            }

                                            Object principal =
                                                    authentication
                                                            .getPrincipal();

                                            /*
                                             * Geçici şifreyle giriş yapan
                                             * ADMIN veya USER doğrudan
                                             * şifre değiştirme ekranına gider.
                                             */
                                            if (principal
                                                    instanceof
                                                    CustomUserPrincipal
                                                            customUserPrincipal
                                                    && customUserPrincipal
                                                    .isMustChangePassword()) {

                                                response.sendRedirect(
                                                        "/account/change-password"
                                                                + "?required"
                                                );

                                                return;
                                            }

                                            response.sendRedirect("/");
                                        }
                                )
                                .failureUrl("/login?error")
                                .permitAll()
                )

                /*
                 * Çıkış işlemi.
                 *
                 * SecurityLogoutSuccessHandler çıkış olayını
                 * security_log tablosuna kaydeder ve ardından
                 * login ekranına yönlendirir.
                 */
                .logout(logout ->
                        logout
                                .logoutUrl("/logout")
                                .logoutSuccessHandler(
                                        securityLogoutSuccessHandler
                                )
                                .permitAll()
                )

                /*
                 * Yetkisi olmayan kullanıcı özel 403 sayfasına gider.
                 */
                .exceptionHandling(exception ->
                        exception
                                .accessDeniedPage(
                                        "/access-denied"
                                )
                );

        return http.build();
    }
}
