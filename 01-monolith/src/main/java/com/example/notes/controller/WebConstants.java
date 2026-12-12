package com.example.notes.controller;

public final class WebConstants {

    public static final String SIGN_UP_URL = "/signup";
    static final String SIGN_UP_VIEW = "signup";
    static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    static final String USERNAME_FIELD = "username";
    static final String USERNAME_TAKEN_CODE = "signup.username.taken";

    public static final String LOGIN_URL = "/login";
    static final String LOGIN_ERROR_PARAMETER = "error";
    static final String LOGIN_UNAVAILABLE_PARAMETER = "unavailable";
    public static final String LOGIN_FAILURE_URL = LOGIN_URL + "?" + LOGIN_ERROR_PARAMETER;
    public static final String LOGIN_UNAVAILABLE_URL = LOGIN_URL + "?" + LOGIN_UNAVAILABLE_PARAMETER;
    static final String LOGIN_VIEW = "login";
    static final String LOGIN_FORM_ATTRIBUTE = "loginForm";
    static final String LOGIN_ERROR_CODE = "login.error";
    static final String LOGIN_UNAVAILABLE_CODE = "login.unavailable";
    static final String REGISTERED_REDIRECT = "redirect:" + LOGIN_URL + "?registered";

    public static final String LOGOUT_URL = "/logout";
    public static final String LOGOUT_SUCCESS_URL = LOGIN_URL + "?logout";
    static final String LOGOUT_VIEW = "logout";
    static final String LOGOUT_FORM_ATTRIBUTE = "logoutForm";

    public static final String DEFAULT_UI_CSS_URL = "/default-ui.css";

    private WebConstants() {

    }
}
