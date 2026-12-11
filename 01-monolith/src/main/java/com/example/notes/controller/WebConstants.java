package com.example.notes.controller;

public final class WebConstants {

    public static final String SIGN_UP_URL = "/signup";
    static final String SIGN_UP_VIEW = "signup";
    static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    static final String USERNAME_FIELD = "username";
    static final String USERNAME_TAKEN_CODE = "signup.username.taken";

    public static final String LOGIN_URL = "/login";
    public static final String LOGIN_FAILURE_URL = LOGIN_URL + "?error";
    static final String LOGIN_VIEW = "login";
    static final String REGISTERED_REDIRECT = "redirect:" + LOGIN_URL + "?registered";

    public static final String LOGOUT_URL = "/logout";
    public static final String LOGOUT_SUCCESS_URL = LOGIN_URL + "?logout";
    static final String LOGOUT_VIEW = "logout";

    public static final String DEFAULT_UI_CSS_URL = "/default-ui.css";

    private WebConstants() {

    }
}
