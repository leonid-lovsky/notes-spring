package com.example.notes.user.web.rest;

import com.example.notes.core.web.rest.ProblemDetailAuthenticationEntryPoint;
import com.example.notes.core.web.rest.ProblemDetailFactory;
import com.example.notes.core.web.rest.RESTSecurityConfiguration;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.UpdateUsernameService;
import com.example.notes.user.service.UsernameTakenException;
import com.example.notes.user.service.WrongPasswordException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRESTController.class)
@Import({RESTSecurityConfiguration.class, ProblemDetailFactory.class, ProblemDetailAuthenticationEntryPoint.class})
@WithMockUser(UserRESTControllerTests.TEST_USER_ID)
class UserRESTControllerTests {

    static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final Username USERNAME = new Username("Bob");
    private static final Password PASSWORD = new Password("correct horse");
    private static final Password NEW_PASSWORD = new Password("other horse");
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, USERNAME, CREATED_AT);
    private static final String NEW_USER = "{\"username\":\"Bob\",\"password\":\"correct horse\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateUserService createUserService;

    @MockitoBean
    private ReadUserService readUserService;

    @MockitoBean
    private UpdateUsernameService updateUsernameService;

    @MockitoBean
    private UpdatePasswordService updatePasswordService;

    @MockitoBean
    private DeleteUserService deleteUserService;

    @Test
    @WithAnonymousUser
    void addUserSuccess() throws Exception {
        given(this.createUserService.create(USERNAME, PASSWORD)).willReturn(USER);

        this.mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(NEW_USER))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/user"))
            .andExpect(jsonPath("$.username").value("Bob"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void addUserUsernameTaken() throws Exception {
        given(this.createUserService.create(USERNAME, PASSWORD)).willThrow(new UsernameTakenException(USERNAME));

        this.mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(NEW_USER))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("signup.username.taken"))
            .andExpect(jsonPath("$.detail").value("Username Bob is already taken"));
    }

    @Test
    void getUser() throws Exception {
        given(this.readUserService.readById(USER_ID)).willReturn(Optional.of(USER));

        this.mockMvc.perform(get("/api/user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TEST_USER_ID));
    }

    @Test
    void updateUsernameInvalid() throws Exception {
        this.mockMvc.perform(put("/api/user/username").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"-Bob\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("username.first-letter"));

        verifyNoInteractions(this.updateUsernameService);
    }

    @Test
    void updatePasswordWrong() throws Exception {
        given(this.updatePasswordService.update(USER_ID, PASSWORD, NEW_PASSWORD)).willThrow(new WrongPasswordException());

        this.mockMvc.perform(put("/api/user/password").contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"correct horse\",\"newPassword\":\"other horse\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("password.wrong"));
    }
}
