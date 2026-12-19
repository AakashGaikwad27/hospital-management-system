package com.healthmanagement.hospitalmanagement.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
    jwtFilterRegistration() {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, authException) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_UNAUTHORIZED);

                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write("""
                                            {
                                                "status": 401,
                                                "success": false,
                                                "message": "Authentication required"
                                            }
                                            """);
                                })

                        .accessDeniedHandler(
                                (request, response, accessDeniedException) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_FORBIDDEN);

                                    response.setContentType(
                                            "application/json");

                                    response.getWriter().write("""
                                            {
                                                "status": 403,
                                                "success": false,
                                                "message": "Access denied"
                                            }
                                            """);
                                }))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/register",
                                "/auth/login",
                                "/auth/verification/request",
                                "/auth/verification/confirm"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/user/me"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/user/me/password"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/user/me/profile"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/doctor/me"
                        ).hasRole("DOCTOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/patient/me"
                        ).hasRole("PATIENT")

                        .requestMatchers(HttpMethod.GET, "/doctor/directory", "/department/directory")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")

                        .requestMatchers(HttpMethod.POST, "/patient/add")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers(
                                "/user/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/patient/**",
                                "/doctor/**",
                                "/department/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/scheduling/me/schedules", "/scheduling/me/leaves").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/scheduling/doctors/{doctorId}/availability").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "RECEPTIONIST")
                        .requestMatchers("/scheduling/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/appointments").hasAnyRole("ADMIN", "RECEPTIONIST", "PATIENT")
                        .requestMatchers(HttpMethod.PATCH, "/appointments/{id}/reschedule").hasAnyRole("ADMIN", "RECEPTIONIST", "PATIENT")
                        .requestMatchers(HttpMethod.PATCH, "/appointments/{id}/status").hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/appointments/me/daily").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/appointments/statistics").hasAnyRole("ADMIN", "DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/appointments", "/appointments/{id}", "/appointments/{id}/history").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.PATCH, "/appointments/{id}/cancel").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.GET, "/medical-records/statistics").hasAnyRole("ADMIN", "DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/medical-records/{id}/amendments").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/medical-records", "/medical-records/{id}").hasAnyRole("DOCTOR", "PATIENT")
                        .requestMatchers(HttpMethod.POST, "/medical-records", "/medical-records/{id}/amendments").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT, "/medical-records/{id}").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PATCH, "/medical-records/{id}/finalize").hasRole("DOCTOR")
                         .requestMatchers(HttpMethod.GET, "/medicines/all").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/medicines", "/medicines/{id}").hasAnyRole("ADMIN", "DOCTOR")
                        .requestMatchers(HttpMethod.POST, "/medicines").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/medicines/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/prescriptions/statistics").hasAnyRole("ADMIN", "DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/prescriptions/{id}/history").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/prescriptions", "/prescriptions/{id}", "/prescriptions/{id}/pdf").hasAnyRole("DOCTOR", "PATIENT")
                        .requestMatchers(HttpMethod.POST, "/prescriptions").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT, "/prescriptions/{id}").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PATCH, "/prescriptions/{id}/issue", "/prescriptions/{id}/cancel").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.GET, "/billing/statistics").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/billing/invoices/{id}/history").hasAnyRole("ADMIN", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.PATCH, "/billing/invoices/{id}/cancel").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/billing/payments/{id}/refunds").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/billing/invoices", "/billing/invoices/{id}/payments").hasAnyRole("ADMIN", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.PUT, "/billing/invoices/{id}").hasAnyRole("ADMIN", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.PATCH, "/billing/invoices/{id}/issue").hasAnyRole("ADMIN", "RECEPTIONIST")
                        .requestMatchers(HttpMethod.GET, "/billing/invoices", "/billing/invoices/{id}", "/billing/invoices/{id}/payments", "/billing/invoices/{id}/pdf", "/billing/payments/{id}/pdf").hasAnyRole("ADMIN", "RECEPTIONIST", "PATIENT")
                        .anyRequest().denyAll())

                .authenticationProvider(authenticationProvider())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}