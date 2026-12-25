package com.example.notes.common.validation;

import java.util.List;
import java.util.function.Predicate;

public record Rule(String name, List<Integer> limits, Predicate<String> isKeptBy) {

    private Rule(String name, Predicate<String> isKeptBy) {
        this(name, List.of(), isKeptBy);
    }

    public static Rule required(String name) {
        return new Rule(name, text -> !text.isBlank());
    }

    public static Rule shortest(String name, int length) {
        List<Integer> limits = List.of(length);
        return new Rule(name, limits, text -> text.length() >= length);
    }

    public static Rule longest(String name, int length) {
        List<Integer> limits = List.of(length);
        return new Rule(name, limits, text -> text.length() <= length);
    }

    public static Rule onlyCharacters(String name, String allowed) {
        return new Rule(name, text -> text.chars().allMatch(character -> allowed.indexOf(character) >= 0));
    }

    // a character with the code zero and half of a character made of two parts are no text
    public static Rule onlyText(String name) {
        return new Rule(name, text -> text.codePoints().allMatch(character -> character != 0 && Character.getType(character) != Character.SURROGATE));
    }

    public static Rule startsWithOneOf(String name, String allowed) {
        return new Rule(name, text -> !text.isEmpty() && allowed.indexOf(text.charAt(0)) >= 0);
    }

    public static Rule doesNotEndWith(String name, String forbidden) {
        return new Rule(name, text -> !text.endsWith(forbidden));
    }

    public static Rule doesNotContain(String name, String forbidden) {
        return new Rule(name, text -> !text.contains(forbidden));
    }
}
