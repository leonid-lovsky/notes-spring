package com.example.notes.user.security;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(Password password);
}
