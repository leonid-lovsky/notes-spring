package com.example.notes.user.model;

import com.example.notes.validation.Characters;
import com.example.notes.validation.Rule;
import com.example.notes.validation.Rules;
import com.example.notes.common.model.ValueObject;

import java.util.Objects;

public record Username(String value) implements ValueObject {

    public static final Rules<String> RULES = Rules.of(
        Username.class,
        Rule.required("username.required"),
        Rule.longest("username.too-long", UserConstants.USERNAME_MAX_CHARACTERS),
        Rule.onlyCharacters("username.characters", Characters.LATIN_LETTERS + Characters.DIGITS + Characters.HYPHEN),
        Rule.startsWithOneOf("username.first-letter", Characters.LATIN_LETTERS),
        Rule.doesNotContain("username.double-hyphen", Characters.HYPHEN + Characters.HYPHEN),
        Rule.doesNotEndWith("username.last-hyphen", Characters.HYPHEN)
    );

    public Username {
        Objects.requireNonNull(value, UserConstants.VALUE_NULL_MESSAGE);
        RULES.require(value);
    }

    public NormalizedUsername normalized() {
        return new NormalizedUsername(this.value);
    }

    @Override
    public String toString() {
        return UserConstants.HIDDEN_USERNAME;
    }
}
