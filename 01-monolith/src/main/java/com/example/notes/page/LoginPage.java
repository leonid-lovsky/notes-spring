package com.example.notes.page;

import java.util.List;

public record LoginPage(List<Message> messages) implements Page {

    @Override
    public Text title() {
        return PageConstants.LOGIN_TITLE;
    }
}
