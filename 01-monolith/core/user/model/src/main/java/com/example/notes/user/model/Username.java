package com.example.notes.user.model;

import com.example.notes.common.validation.Characters;
import com.example.notes.common.validation.Rule;
import com.example.notes.common.validation.Rules;

import java.util.Locale;

public record Username(String value) {

    public static final Rules RULES = Rules.of(
        Rule.required("username.required"),
        Rule.longest("username.too-long", UserConstants.USERNAME_MAX_LENGTH),
        Rule.onlyCharacters("username.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.HYPHEN),
        Rule.startsWithOneOf("username.first-letter", Characters.LATIN_LETTERS),
        Rule.doesNotContain("username.double-hyphen", Characters.HYPHEN + Characters.HYPHEN),
        Rule.doesNotEndWith("username.last-hyphen", Characters.HYPHEN)
    );

    public Username {
        RULES.require(value);
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    public String normalized() {
        return normalize(this.value);
    }
}
