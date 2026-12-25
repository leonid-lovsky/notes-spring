package com.example.notes.web.thymeleaf.security;

import com.example.notes.web.thymeleaf.WebConstants;
import com.example.notes.web.thymeleaf.user.UserWebConstants;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .authorizeHttpRequests(authorize -> authorize
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(WebConstants.WELCOME_URL).permitAll()
                .requestMatchers(WebConstants.WEBJARS_URL_PATTERN).permitAll()
                .requestMatchers(UserWebConstants.SIGN_UP_URL).permitAll()
                .requestMatchers(UserWebConstants.LOGIN_URL).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage(UserWebConstants.LOGIN_URL)
                .loginProcessingUrl(UserWebConstants.LOGIN_URL)
                .failureUrl(UserWebConstants.LOGIN_FAILURE_URL)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl(UserWebConstants.LOGOUT_URL)
                .logoutSuccessUrl(UserWebConstants.LOGOUT_SUCCESS_URL)
                .permitAll()
            );
        return http.build();
    }
}
