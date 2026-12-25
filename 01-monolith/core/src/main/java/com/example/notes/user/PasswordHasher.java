package com.example.notes.user;

public interface PasswordHasher {

    PasswordHash hash(Password password);
}
