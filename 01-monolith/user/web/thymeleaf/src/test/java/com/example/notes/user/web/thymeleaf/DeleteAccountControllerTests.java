package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.user.domain.Password;
import com.example.notes.user.domain.UserId;
import com.example.notes.user.service.DeleteUserService;
import com.example.notes.user.service.ReadUserService;
import com.example.notes.user.service.VerifyPasswordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DeleteAccountController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(DeleteAccountControllerTests.TEST_USER_ID)
class DeleteAccountControllerTests {

    static final String TEST_USER_ID = "7f3c1d1e-5a55-4d0c-9b1e-2f6d3a8c4b10";

    private static final UserId USER_ID = UserId.parse(TEST_USER_ID);
    private static final Password PASSWORD = new Password("correct horse");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReadUserService readUserService;

    @MockitoBean
    private VerifyPasswordService verifyPasswordService;

    @MockitoBean
    private DeleteUserService deleteUserService;

    @Test
    void initDeleteForm() throws Exception {
        this.mockMvc.perform(get("/account/delete"))
            .andExpect(status().isOk())
            .andExpect(view().name("users/deleteAccount"));
    }

    @Test
    void processDeleteFormSuccess() throws Exception {
        given(this.verifyPasswordService.verify(USER_ID, PASSWORD)).willReturn(true);

        this.mockMvc.perform(post("/account/delete").with(csrf()).param("password", "correct horse"))
            .andExpect(redirectedUrl("/login"))
            .andExpect(flash().attribute("message", "account.deleted"));

        verify(this.deleteUserService).delete(USER_ID);
    }

    @Test
    void processDeleteFormWrongPassword() throws Exception {
        given(this.verifyPasswordService.verify(USER_ID, PASSWORD)).willReturn(false);

        this.mockMvc.perform(post("/account/delete").with(csrf()).param("password", "correct horse"))
            .andExpect(model().attributeHasFieldErrorCode("deleteAccountForm", "password", "password.wrong"))
            .andExpect(view().name("users/deleteAccount"));

        verifyNoInteractions(this.deleteUserService);
    }
}
