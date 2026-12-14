package com.example.notes.configuration;

import com.example.notes.controller.WebConstants;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .authorizeHttpRequests(authorize -> authorize
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(WebConstants.WELCOME_URL).permitAll()
                .requestMatchers(WebConstants.WEBJARS_URL_PATTERN).permitAll()
                .requestMatchers(WebConstants.SIGN_UP_URL).permitAll()
                .requestMatchers(WebConstants.LOGIN_URL).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage(WebConstants.LOGIN_URL)
                .loginProcessingUrl(WebConstants.LOGIN_URL)
                .failureUrl(WebConstants.LOGIN_FAILURE_URL)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl(WebConstants.LOGOUT_URL)
                .logoutSuccessUrl(WebConstants.LOGOUT_SUCCESS_URL)
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
