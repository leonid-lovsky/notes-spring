package com.example.notes.security;

import com.example.notes.user.model.PasswordHash;
import com.example.notes.user.model.User;
import com.example.notes.user.model.UserConstants;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.out.ReadPasswordHashPort;
import com.example.notes.user.port.out.ReadUserPort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StorageUserDetailsService implements UserDetailsService {

    private final ReadUserPort readUserPort;
    private final ReadPasswordHashPort readPasswordHashPort;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageUserDetailsService(ReadUserPort readUserPort, ReadPasswordHashPort readPasswordHashPort) {
        this.readUserPort = readUserPort;
        this.readPasswordHashPort = readPasswordHashPort;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String normalizedUsername = Username.normalize(username);
        User account = this.readUserPort.readByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(UserConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        PasswordHash passwordHash = this.readPasswordHashPort.readByUserId(account.getId())
            .orElseThrow(() -> new UsernameNotFoundException(UserConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userId = account.getId().asText();
        return org.springframework.security.core.userdetails.User.withUsername(userId)
            .password(passwordHash.value())
            .build();
    }
}
