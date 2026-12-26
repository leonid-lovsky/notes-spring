package com.example.notes.validation;

import java.util.List;

public record Rules<T>(List<Rule<T>> all) {

    @SafeVarargs
    public static <T> Rules<T> of(Rule<T>... rules) {
        List<Rule<T>> all = List.of(rules);
        return new Rules<>(all);
    }

    public List<Rule<T>> brokenBy(T value) {
        return this.all.stream()
            .filter(rule -> !rule.isKeptBy().test(value))
            .toList();
    }

    public void require(T value) {
        List<String> brokenRules = this.brokenBy(value).stream()
            .map(Rule::name)
            .toList();
        if (!brokenRules.isEmpty()) {
            throw new IllegalArgumentException(RuleConstants.BROKEN_RULES_MESSAGE.formatted(brokenRules));
        }
    }
}
