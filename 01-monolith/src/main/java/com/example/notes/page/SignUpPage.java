package com.example.notes.page;

public record SignUpPage() implements Page {

    @Override
    public Text title() {
        return PageConstants.SIGN_UP_TITLE;
    }
}
