package com.example.notes.security;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.security.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityPasswordHasher implements PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    public SpringSecurityPasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PasswordHash hash(Password password) {
        String encodedPassword = this.passwordEncoder.encode(password.value());
        return new PasswordHash(encodedPassword);
    }
}
