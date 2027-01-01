package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.user.domain.User;
import com.example.notes.user.domain.UserCreatedAt;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.domain.Username;
import com.example.notes.user.service.ReadUserService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AccountController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(AccountControllerTests.TEST_USER_ID)
class AccountControllerTests {

    static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final UserCreatedAt CREATED_AT = new UserCreatedAt(Instant.parse("2026-12-19T10:15:30.123Z"));
    private static final User USER = new User(USER_ID, new Username("Bob"), CREATED_AT);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    void showAccount() throws Exception {
        given(this.readUserService.readById(USER_ID)).willReturn(Optional.of(USER));

        this.mockMvc.perform(get("/account"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("user", USER))
            .andExpect(view().name("users/accountDetails"));
    }

    @Test
    void showAccountNotFound() throws Exception {
        given(this.readUserService.readById(USER_ID)).willReturn(Optional.empty());

        this.mockMvc.perform(get("/account"))
            .andExpect(status().isNotFound());
    }
}
