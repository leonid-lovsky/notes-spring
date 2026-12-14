package com.example.notes.page;

public record LogoutPage() implements Page {

    @Override
    public Text title() {
        return PageConstants.LOGOUT_TITLE;
    }
}
