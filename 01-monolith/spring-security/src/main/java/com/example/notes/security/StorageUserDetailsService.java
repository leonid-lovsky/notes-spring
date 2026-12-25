package com.example.notes.security;

import com.example.notes.user.model.User;
import com.example.notes.user.model.UserConstants;
import com.example.notes.user.model.Username;
import com.example.notes.user.port.out.UserStorage;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StorageUserDetailsService implements UserDetailsService {

    private final UserStorage userStorage;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public StorageUserDetailsService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String normalizedUsername = Username.normalize(username);
        User account = this.userStorage.readByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(UserConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userId = account.getId().asText();
        return org.springframework.security.core.userdetails.User.withUsername(userId)
            .password(account.getPasswordHash().value())
            .build();
    }
}
