package com.example.notes.user.service.spring;

import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.UserDeletionStarted;
import com.example.notes.user.storage.DeleteUserStorage;
import com.example.notes.user.storage.ReadUserStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringJUnitConfig(SpringDeleteUserService.class)
@RecordApplicationEvents
class SpringDeleteUserServiceTests {

    private static final UserId USER_ID = UserId.parse("7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10");
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, new Username("Bob"), CREATED_AT);

    @MockitoSpyBean
    private DeleteUserService deleteUserService;

    @MockitoBean
    private ReadUserStorage readUserStorage;

    @MockitoBean
    private DeleteUserStorage deleteUserStorage;

    @Test
    void deletionIsAnnounced(@Autowired ApplicationEvents events) {
        given(this.readUserStorage.readById(USER_ID)).willReturn(Optional.of(USER));

        Optional<User> deletedUser = this.deleteUserService.delete(USER_ID);

        assertThat(deletedUser).contains(USER);
        assertThat(events.stream(UserDeletionStarted.class)).containsExactly(new UserDeletionStarted(USER_ID));
        verify(this.deleteUserService).delete(USER_ID);
        verify(this.deleteUserStorage).delete(USER_ID);
    }

    @Test
    void missingUserIsNotAnnounced(@Autowired ApplicationEvents events) {
        given(this.readUserStorage.readById(USER_ID)).willReturn(Optional.empty());

        Optional<User> deletedUser = this.deleteUserService.delete(USER_ID);

        assertThat(deletedUser).isEmpty();
        assertThat(events.stream(UserDeletionStarted.class)).isEmpty();
        verifyNoInteractions(this.deleteUserStorage);
    }
}
