package com.example.notes.common.validation;

import java.util.List;

public record Rules(List<Rule> all) {

    public static Rules of(Rule... rules) {
        List<Rule> all = List.of(rules);
        return new Rules(all);
    }

    public List<Rule> brokenBy(String text) {
        return this.all.stream()
            .filter(rule -> !rule.isKeptBy().test(text))
            .toList();
    }

    public void require(String text) {
        List<String> brokenRules = this.brokenBy(text).stream()
            .map(Rule::name)
            .toList();
        if (!brokenRules.isEmpty()) {
            throw new IllegalArgumentException(RuleConstants.BROKEN_RULES_MESSAGE.formatted(brokenRules));
        }
    }
}
