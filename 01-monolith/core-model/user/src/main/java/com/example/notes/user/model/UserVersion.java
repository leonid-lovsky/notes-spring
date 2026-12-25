package com.example.notes.user.model;

public record UserVersion(long value) {

    public static final UserVersion INITIAL = new UserVersion(0);
}
