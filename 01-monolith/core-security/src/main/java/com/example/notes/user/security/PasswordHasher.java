package com.example.notes.user.security;

import com.example.notes.user.model.values.Password;
import com.example.notes.user.model.values.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(Password password);
}
