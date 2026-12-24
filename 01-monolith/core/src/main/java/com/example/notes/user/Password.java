package com.example.notes.user;

import com.example.notes.value.ValueValidator;

public record Password(@ValidPassword String value) {

    public Password {
        ValueValidator.validate(Password.class, value);
    }

    // the text that a record makes of its fields would put the password into a log
    @Override
    public String toString() {
        return UserConstants.PASSWORD_TEXT;
    }
}
