package com.example.notes.security;

import com.example.notes.user.User;
import com.example.notes.user.UserConstants;
import com.example.notes.user.UserStorage;
import com.example.notes.user.Username;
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
        User account = this.userStorage.findByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(UserConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userUUID = account.getUUID().toString();
        return org.springframework.security.core.userdetails.User.withUsername(userUUID)
            .password(account.getPasswordHash().value())
            .build();
    }
}
