package com.example.notes.user.security.spring;

import com.example.notes.user.domain.NormalizedUsername;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
class StorageUserDetailsService implements UserDetailsService {

    private static final String USER_NOT_FOUND_MESSAGE = "User %s not found";

    private final ReadUserStorage readUserStorage;
    private final ReadPasswordHashStorage readPasswordHashStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    StorageUserDetailsService(ReadUserStorage readUserStorage, ReadPasswordHashStorage readPasswordHashStorage) {
        this.readUserStorage = readUserStorage;
        this.readPasswordHashStorage = readPasswordHashStorage;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        NormalizedUsername normalizedUsername = new NormalizedUsername(username);
        User account = this.readUserStorage.readByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE.formatted(username)));
        PasswordHash passwordHash = this.readPasswordHashStorage.readByUserId(account.id())
            .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userId = account.id().asText();
        return org.springframework.security.core.userdetails.User.withUsername(userId)
            .password(passwordHash.value())
            .build();
    }
}
