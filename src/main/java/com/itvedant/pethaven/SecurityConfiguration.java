package com.itvedant.pethaven;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            // Basic-auth REST API: no server-side session is kept
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Safe-to-put-online headers. nosniff and frame-DENY are Spring Security defaults; we add:
            //  - HSTS: once seen over https, the browser never downgrades to http (1 year, sub-domains)
            //  - Referrer-Policy: don't leak the full URL to other sites
            .headers(headers -> headers
                .httpStrictTransportSecurity(hsts -> hsts
                        .includeSubDomains(true)
                        .maxAgeInSeconds(31536000))
                .referrerPolicy(ref -> ref
                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
            .authorizeHttpRequests(auth -> auth
                // Public
                .requestMatchers("/users/register", "/error").permitAll()
                // API documentation (Swagger UI)
                .requestMatchers("/", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // Health check for the host (Render / uptime), open and read-only
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                // Login (needs email + password)
                .requestMatchers("/users/login").authenticated()

                // View animals and categories: USER and ADMIN
                .requestMatchers(HttpMethod.GET, "/animals/**", "/categories/**").hasAnyRole("USER", "ADMIN")

                // Add / update / delete animals and categories: ADMIN only
                .requestMatchers("/animals/**", "/categories/**").hasRole("ADMIN")

                // Send request and view own requests: USER only
                .requestMatchers("/adoptions/request/**", "/adoptions/my").hasRole("USER")

                // View all, approve, reject: ADMIN only
                .requestMatchers("/adoptions/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}