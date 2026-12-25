package com.example.notes.user.security;

import com.example.notes.user.model.value.Password;
import com.example.notes.user.model.value.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(Password password);
}
