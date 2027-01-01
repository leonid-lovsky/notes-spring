package com.example.notes.user.service.spring;

import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.security.PasswordVerifier;
import com.example.notes.user.service.VerifyPasswordService;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import org.springframework.stereotype.Service;

@Service
class SpringVerifyPasswordService implements VerifyPasswordService {

    private final ReadPasswordHashStorage readPasswordHashStorage;
    private final PasswordVerifier passwordVerifier;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    SpringVerifyPasswordService(ReadPasswordHashStorage readPasswordHashStorage, PasswordVerifier passwordVerifier) {
        this.readPasswordHashStorage = readPasswordHashStorage;
        this.passwordVerifier = passwordVerifier;
    }

    @Override
    public boolean verify(UserId id, Password password) {
        return this.readPasswordHashStorage.readByUserId(id)
            .filter(passwordHash -> this.passwordVerifier.matches(password, passwordHash))
            .isPresent();
    }
}
