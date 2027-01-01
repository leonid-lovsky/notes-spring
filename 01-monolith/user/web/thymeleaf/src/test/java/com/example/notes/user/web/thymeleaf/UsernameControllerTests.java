package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UpdateUsernameService;
import com.example.notes.user.service.UsernameTakenException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(UsernameController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(UsernameControllerTests.TEST_USER_ID)
class UsernameControllerTests {

    static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, new Username("Bob"), CREATED_AT);
    private static final Username NEW_USERNAME = new Username("Alice");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @MockitoBean
    private UpdateUsernameService updateUsernameService;

    @Test
    void initUpdateForm() throws Exception {
        given(this.readUserService.readById(USER_ID)).willReturn(Optional.of(USER));

        this.mockMvc.perform(get("/account/username"))
            .andExpect(status().isOk())
            .andExpect(view().name("users/updateUsernameForm"));
    }

    @Test
    void processUpdateFormSuccess() throws Exception {
        given(this.updateUsernameService.update(USER_ID, NEW_USERNAME)).willReturn(Optional.of(USER));

        this.mockMvc.perform(post("/account/username").with(csrf()).param("username", "Alice"))
            .andExpect(redirectedUrl("/account"))
            .andExpect(flash().attribute("message", "account.username.updated"));
    }

    @Test
    void processUpdateFormHasErrors() throws Exception {
        this.mockMvc.perform(post("/account/username").with(csrf()).param("username", "-Alice"))
            .andExpect(model().attributeHasFieldErrorCode("usernameForm", "username", "username.first-letter"))
            .andExpect(view().name("users/updateUsernameForm"));

        verifyNoInteractions(this.updateUsernameService);
    }

    @Test
    void processUpdateFormUsernameTaken() throws Exception {
        given(this.updateUsernameService.update(USER_ID, NEW_USERNAME)).willThrow(new UsernameTakenException(NEW_USERNAME));

        this.mockMvc.perform(post("/account/username").with(csrf()).param("username", "Alice"))
            .andExpect(model().attributeHasFieldErrorCode("usernameForm", "username", "signup.username.taken"))
            .andExpect(view().name("users/updateUsernameForm"));
    }
}
