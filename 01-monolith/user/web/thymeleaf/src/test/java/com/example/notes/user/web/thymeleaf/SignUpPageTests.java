package com.example.notes.user.web.thymeleaf;

import com.example.notes.core.web.thymeleaf.security.SecurityConfiguration;
import com.example.notes.user.service.CreateUserService;
import com.example.notes.user.service.ReadUserService;
import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(SignUpController.class)
@Import(SecurityConfiguration.class)
class SignUpPageTests {

    @Autowired
    private WebClient browser;

    @MockitoBean
    private CreateUserService createUserService;

    @MockitoBean
    private ReadUserService readUserService;

    @Test
    void refusedUsernameStaysInTheFormWithItsError() throws IOException {
        this.browser.getOptions().setJavaScriptEnabled(false);
        this.browser.getOptions().setCssEnabled(false);
        HtmlPage form = this.browser.getPage("http://localhost/signup");
        HtmlInput usernameField = form.getHtmlElementById("username");
        usernameField.setValue("-Bob");
        HtmlInput passwordField = form.getHtmlElementById("password");
        passwordField.setValue("correct horse");

        HtmlElement button = form.querySelector("button[type=submit]");
        HtmlPage page = button.click();

        HtmlInput refusedField = page.getHtmlElementById("username");
        assertThat(refusedField.getValue()).isEqualTo("-Bob");
        assertThat(page.querySelector(".invalid-feedback").getTextContent()).isEqualTo("Username must start with a Latin letter");
        verifyNoInteractions(this.createUserService);
    }
}
