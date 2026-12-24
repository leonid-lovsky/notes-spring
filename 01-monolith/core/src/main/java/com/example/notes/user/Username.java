package com.example.notes.user;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record Username(String value) {

    public Username {
        Objects.requireNonNull(value, UserConstants.USERNAME_NULL_MESSAGE);
        Set<UsernameRule> brokenRules = brokenRules(value);
        if (!brokenRules.isEmpty()) {
            throw new InvalidUsernameException(value, brokenRules);
        }
    }

    static Set<UsernameRule> brokenRules(String value) {
        Set<UsernameRule> brokenRules = EnumSet.noneOf(UsernameRule.class);
        for (UsernameRule rule : UsernameRule.values()) {
            if (isBroken(rule, value)) {
                brokenRules.add(rule);
            }
        }
        return brokenRules;
    }

    private static boolean isBroken(UsernameRule rule, String value) {
        return switch (rule) {
            case REQUIRED -> value.isBlank();
            case MAX_LENGTH -> value.length() > UserConstants.USERNAME_MAX_LENGTH;
            case CHARACTERS -> !value.matches(UserConstants.USERNAME_CHARACTERS_PATTERN);
            case FIRST_LETTER -> !value.matches(UserConstants.USERNAME_FIRST_LETTER_PATTERN);
            case DOUBLE_HYPHEN -> !value.matches(UserConstants.USERNAME_DOUBLE_HYPHEN_PATTERN);
            case LAST_HYPHEN -> !value.matches(UserConstants.USERNAME_LAST_HYPHEN_PATTERN);
        };
    }

    public static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    public String normalized() {
        return normalize(this.value);
    }
}
