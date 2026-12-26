package com.example.notes.security;

import com.example.notes.user.model.values.UserId;
import com.example.notes.common.model.entity.Entity;
import com.example.notes.user.model.values.NormalizedUsername;
import com.example.notes.user.model.values.PasswordHash;
import com.example.notes.user.model.entity.User;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StorageUserDetailsService implements UserDetailsService {

    private final ReadUserStorage readUserStorage;
    private final ReadPasswordHashStorage readPasswordHashStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageUserDetailsService(ReadUserStorage readUserStorage, ReadPasswordHashStorage readPasswordHashStorage) {
        this.readUserStorage = readUserStorage;
        this.readPasswordHashStorage = readPasswordHashStorage;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        NormalizedUsername normalizedUsername = new NormalizedUsername(username);
        Entity<User, UserId> account = this.readUserStorage.readByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(SecurityConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        PasswordHash passwordHash = this.readPasswordHashStorage.readByUserId(account.id())
            .orElseThrow(() -> new UsernameNotFoundException(SecurityConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userId = account.id().asText();
        return org.springframework.security.core.userdetails.User.withUsername(userId)
            .password(passwordHash.value())
            .build();
    }
}
