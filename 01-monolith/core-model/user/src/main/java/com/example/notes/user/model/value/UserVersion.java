package com.example.notes.user.model.value;

public record UserVersion(long value) {

    public static final UserVersion INITIAL = new UserVersion(0);
}
