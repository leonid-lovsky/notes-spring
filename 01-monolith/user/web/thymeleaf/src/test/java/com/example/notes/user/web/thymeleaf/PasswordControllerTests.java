package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.UpdatePasswordService;
import com.example.notes.user.service.WrongPasswordException;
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

@WebMvcTest(PasswordController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(PasswordControllerTests.TEST_USER_ID)
class PasswordControllerTests {

    static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, new Username("Bob"), CREATED_AT);
    private static final Password PASSWORD = new Password("correct horse");
    private static final Password NEW_PASSWORD = new Password("other horse");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @MockitoBean
    private UpdatePasswordService updatePasswordService;

    @Test
    void initUpdateForm() throws Exception {
        this.mockMvc.perform(get("/account/password"))
            .andExpect(status().isOk())
            .andExpect(view().name("users/updatePasswordForm"));
    }

    @Test
    void processUpdateFormSuccess() throws Exception {
        given(this.updatePasswordService.update(USER_ID, PASSWORD, NEW_PASSWORD)).willReturn(Optional.of(USER));

        this.mockMvc.perform(post("/account/password").with(csrf()).param("currentPassword", "correct horse").param("newPassword", "other horse"))
            .andExpect(redirectedUrl("/account"))
            .andExpect(flash().attribute("message", "account.password.updated"));
    }

    @Test
    void processUpdateFormHasErrors() throws Exception {
        this.mockMvc.perform(post("/account/password").with(csrf()).param("currentPassword", "correct horse").param("newPassword", "horse"))
            .andExpect(model().attributeHasFieldErrorCode("passwordForm", "newPassword", "password.too-short"))
            .andExpect(view().name("users/updatePasswordForm"));

        verifyNoInteractions(this.updatePasswordService);
    }

    @Test
    void processUpdateFormWrongPassword() throws Exception {
        given(this.updatePasswordService.update(USER_ID, PASSWORD, NEW_PASSWORD)).willThrow(new WrongPasswordException());

        this.mockMvc.perform(post("/account/password").with(csrf()).param("currentPassword", "correct horse").param("newPassword", "other horse"))
            .andExpect(model().attributeHasFieldErrorCode("passwordForm", "currentPassword", "password.wrong"))
            .andExpect(view().name("users/updatePasswordForm"));
    }
}
