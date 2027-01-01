package com.example.notes.user.security;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;

public interface PasswordVerifier {

    boolean matches(Password password, PasswordHash passwordHash);
}
