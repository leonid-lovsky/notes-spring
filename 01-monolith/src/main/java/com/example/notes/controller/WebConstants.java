package com.example.notes.controller;

public final class WebConstants {

    public static final String SIGN_UP_PATH = "/signup";
    static final String SIGN_UP_VIEW = "signup";
    static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    static final String USERNAME_FIELD = "username";
    static final String USERNAME_TAKEN_CODE = "signup.username.taken";
    static final String REGISTERED_REDIRECT = "redirect:/login?registered";

    public static final String LOGIN_PATH = "/login";
    public static final String LOGIN_FAILURE_URL = LOGIN_PATH + "?error";
    static final String LOGIN_VIEW = "login";

    public static final String LOGOUT_PATH = "/logout";
    public static final String LOGOUT_SUCCESS_URL = LOGIN_PATH + "?logout";
    static final String LOGOUT_VIEW = "logout";

    public static final String DEFAULT_UI_CSS_PATH = "/default-ui.css";

    private WebConstants() {

    }
}
