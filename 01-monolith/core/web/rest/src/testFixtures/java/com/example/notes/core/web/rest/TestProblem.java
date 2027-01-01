package com.example.notes.core.web.rest;

import org.jspecify.annotations.Nullable;

record TestProblem(int status, @Nullable String detail, @Nullable String code) {

}
