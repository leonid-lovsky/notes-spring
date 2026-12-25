package com.example.notes.user.model;

import com.example.notes.common.validation.Characters;
import com.example.notes.common.validation.Rule;
import com.example.notes.common.validation.Rules;

public record Password(String value) {

    public static final Rules RULES = Rules.of(
        Rule.required("password.required"),
        Rule.shortest("password.too-short", UserConstants.PASSWORD_MIN_LENGTH),
        Rule.longest("password.too-long", UserConstants.PASSWORD_MAX_LENGTH),
        Rule.onlyCharacters("password.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.SPACE + Characters.SPECIAL_CHARACTERS)
    );

    public Password {
        RULES.require(value);
    }

    // the text that a record makes of its fields would put the password into a log
    @Override
    public String toString() {
        return UserConstants.PASSWORD_TEXT;
    }
}
