package com.example.notes.page;

import java.util.List;

public record SignUpPage() implements Page {

    @Override
    public Text title() {
        return PageConstants.SIGN_UP_TITLE;
    }

    @Override
    public List<Message> messages() {
        return List.of();
    }
}
