package com.example.notes.page;

import java.util.List;

public record LogoutPage() implements Page {

    @Override
    public Text title() {
        return PageConstants.LOGOUT_TITLE;
    }

    @Override
    public List<Message> messages() {
        return List.of();
    }
}
