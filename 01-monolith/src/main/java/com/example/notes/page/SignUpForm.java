package com.example.notes.page;

import com.example.notes.model.Password;
import com.example.notes.model.Username;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class SignUpForm implements Form {

    @Nullable
    @Username
    private String username;

    @Nullable
    @Password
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
        FormField username = new FormField(PageConstants.USERNAME_FIELD, FieldType.TEXT, PageConstants.SIGN_UP_USERNAME);
        FormField password = new FormField(PageConstants.PASSWORD_FIELD, FieldType.PASSWORD, PageConstants.SIGN_UP_PASSWORD);
        return List.of(username, password);
    }

    @Override
    public Text submit() {
        return PageConstants.SIGN_UP_SUBMIT;
    }
}
