package com.example.notes.page;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class LoginForm implements Form {

    @Nullable
    private String username;

    @Nullable
    private String password;

    @Nullable
    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Nullable
    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public List<FormField> fields() {
        FormField username = new FormField(PageConstants.USERNAME_FIELD, FieldType.TEXT, PageConstants.LOGIN_USERNAME);
        FormField password = new FormField(PageConstants.PASSWORD_FIELD, FieldType.PASSWORD, PageConstants.LOGIN_PASSWORD);
        return List.of(username, password);
    }

    @Override
    public Text submit() {
        return PageConstants.LOGIN_SUBMIT;
    }
}
