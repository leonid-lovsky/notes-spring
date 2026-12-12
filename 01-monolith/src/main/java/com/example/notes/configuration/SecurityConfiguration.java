package com.example.notes.configuration;

import com.example.notes.controller.WebConstants;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

import java.util.Map;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationFailureHandler authenticationFailureHandler) {
        http
            .authorizeHttpRequests(authorize -> authorize
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(WebConstants.DEFAULT_UI_CSS_URL).permitAll()
                .requestMatchers(WebConstants.SIGN_UP_URL).permitAll()
                .requestMatchers(WebConstants.LOGIN_URL).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage(WebConstants.LOGIN_URL)
                .loginProcessingUrl(WebConstants.LOGIN_URL)
                .failureHandler(authenticationFailureHandler)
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
    public AuthenticationFailureHandler authenticationFailureHandler() {
        String internalErrorName = InternalAuthenticationServiceException.class.getName();
        Map<String, String> failureURLs = Map.of(internalErrorName, WebConstants.LOGIN_UNAVAILABLE_URL);
        ExceptionMappingAuthenticationFailureHandler failureHandler = new ExceptionMappingAuthenticationFailureHandler();
        failureHandler.setDefaultFailureUrl(WebConstants.LOGIN_FAILURE_URL);
        failureHandler.setExceptionMappings(failureURLs);
        return failureHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
