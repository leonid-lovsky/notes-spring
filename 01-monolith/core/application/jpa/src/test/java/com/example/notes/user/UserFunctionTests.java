package com.example.notes.user;

import com.example.notes.core.database.postgresql.PostgreSQLContainerConfiguration;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.UserDeletionStarted;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.test.context.ActiveProfiles;

@ApplicationModuleTest(extraIncludes = "core")
@ActiveProfiles("database-postgresql")
@Import(PostgreSQLContainerConfiguration.class)
class UserFunctionTests {

    @Autowired
    private CreateUserService createUserService;

    @Autowired
    private DeleteUserService deleteUserService;

    @Test
    void deletionIsAnnouncedToTheOtherFunctions(AssertablePublishedEvents events) {
        User user = this.createUserService.create(new Username("Bob"), new Password("correct horse"));

        this.deleteUserService.delete(user.id());

        events.assertThat().contains(UserDeletionStarted.class).matching(event -> event.id().equals(user.id()));
    }
}
