package com.example.notes.user.security.spring;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.security.PasswordVerifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class SpringSecurityPasswordVerifier implements PasswordVerifier {

    private final PasswordEncoder passwordEncoder;

    SpringSecurityPasswordVerifier(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean matches(Password password, PasswordHash passwordHash) {
        return this.passwordEncoder.matches(password.value(), passwordHash.value());
    }
}
