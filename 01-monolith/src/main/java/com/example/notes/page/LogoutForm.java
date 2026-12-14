package com.example.notes.page;

import java.util.List;

public class LogoutForm implements Form {

    @Override
    public List<FormField> fields() {
        return List.of();
    }

    @Override
    public Text submit() {
        return PageConstants.LOGOUT_SUBMIT;
    }
}
