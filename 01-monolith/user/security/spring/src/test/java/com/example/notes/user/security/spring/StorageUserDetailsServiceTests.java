package com.example.notes.user.security.spring;

import com.example.notes.user.domain.NormalizedUsername;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.PasswordHash;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.security.PasswordHasher;
import com.example.notes.user.security.PasswordVerifier;
import com.example.notes.user.storage.ReadPasswordHashStorage;
import com.example.notes.user.storage.ReadUserStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@SpringJUnitConfig({StorageUserDetailsService.class, PasswordEncoderConfiguration.class, SpringSecurityPasswordHasher.class, SpringSecurityPasswordVerifier.class})
class StorageUserDetailsServiceTests {

    private static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";
    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, new Username("Bob"), CREATED_AT);
    private static final Password PASSWORD = new Password("correct horse");
    private static final Password OTHER_PASSWORD = new Password("wrong horse");

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordHasher passwordHasher;

    @Autowired
    private PasswordVerifier passwordVerifier;

    @MockitoBean
    private ReadUserStorage readUserStorage;

    @MockitoBean
    private ReadPasswordHashStorage readPasswordHashStorage;

    @BeforeEach
    void storeTheUser() {
        PasswordHash passwordHash = this.passwordHasher.hash(PASSWORD);
        given(this.readUserStorage.readByNormalizedUsername(new NormalizedUsername("bob"))).willReturn(Optional.of(USER));
        given(this.readPasswordHashStorage.readByUserId(USER_ID)).willReturn(Optional.of(passwordHash));
    }

    @Test
    @WithUserDetails(value = "BOB", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void signedInUserIsKnownByTheIdentifier() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        assertThat(authentication).isNotNull().extracting(Authentication::getName).isEqualTo(TEST_USER_ID);
    }

    @Test
    void missingUserIsNotFound() {
        assertThatThrownBy(() -> this.userDetailsService.loadUserByUsername("Alice")).isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void hashVerifiesOnlyItsPassword() {
        PasswordHash passwordHash = this.passwordHasher.hash(PASSWORD);

        assertThat(passwordHash.value()).startsWith("{bcrypt}").doesNotContain(PASSWORD.value());
        assertThat(this.passwordVerifier.matches(PASSWORD, passwordHash)).isTrue();
        assertThat(this.passwordVerifier.matches(OTHER_PASSWORD, passwordHash)).isFalse();
    }
}
