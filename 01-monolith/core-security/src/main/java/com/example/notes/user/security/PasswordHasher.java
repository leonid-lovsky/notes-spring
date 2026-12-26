package com.example.notes.user.security;

import com.example.notes.user.model.Password;
import com.example.notes.user.model.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(Password password);
}
