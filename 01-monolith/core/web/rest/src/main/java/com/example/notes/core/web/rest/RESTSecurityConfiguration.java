package com.example.notes.core.web.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class RESTSecurityConfiguration {

    private static final int BEFORE_THE_PAGES = 1;

    @Bean
    @Order(BEFORE_THE_PAGES)
    SecurityFilterChain restSecurityFilterChain(HttpSecurity http, ProblemDetailAuthenticationEntryPoint authenticationEntryPoint) {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                .requestMatchers("/api/docs/**", "/api/swagger-ui.html", "/api/swagger-ui/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(CsrfConfigurer::disable);
        return http.build();
    }
}
