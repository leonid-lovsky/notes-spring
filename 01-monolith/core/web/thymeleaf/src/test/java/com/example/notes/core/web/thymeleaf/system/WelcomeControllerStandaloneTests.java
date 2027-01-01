package com.example.notes.core.web.thymeleaf.system;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

class WelcomeControllerStandaloneTests {

    private final MockMvcTester mockMvc = MockMvcTester.of(new WelcomeController());

    @Test
    void welcome() {
        assertThat(this.mockMvc.get().uri("/")).hasStatusOk().hasViewName("welcome");
    }
}
