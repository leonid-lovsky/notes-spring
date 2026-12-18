package com.example.notes.service;

import com.example.notes.model.ModelConstants;
import com.example.notes.model.User;
import com.example.notes.storage.UserStorage;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RepositoryUserDetailsService implements UserDetailsService {

    private final UserStorage userStorage;

    public RepositoryUserDetailsService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String normalizedUsername = User.normalize(username);
        User account = this.userStorage.findByNormalizedUsername(normalizedUsername)
            .orElseThrow(() -> new UsernameNotFoundException(ModelConstants.USER_NOT_FOUND_MESSAGE.formatted(username)));
        String userUUID = account.getUUID().toString();
        return org.springframework.security.core.userdetails.User.withUsername(userUUID)
            .password(account.getPasswordHash())
            .build();
    }
}
