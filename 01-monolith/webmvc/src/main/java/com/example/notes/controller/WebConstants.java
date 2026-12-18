package com.example.notes.controller;

public final class WebConstants {

    public static final String WELCOME_URL = "/";
    static final String WELCOME_VIEW = "welcome";

    public static final String SIGN_UP_URL = "/signup";
    static final String SIGN_UP_VIEW = "signup";
    static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    static final String USERNAME_FIELD = "username";
    static final String USERNAME_TAKEN_CODE = "signup.username.taken";

    public static final String LOGIN_URL = "/login";
    static final String LOGIN_ERROR_PARAMETER = "error";
    static final String LOGIN_REGISTERED_PARAMETER = "registered";
    static final String LOGIN_LOGOUT_PARAMETER = "logout";
    public static final String LOGIN_FAILURE_URL = LOGIN_URL + "?" + LOGIN_ERROR_PARAMETER;
    static final String LOGIN_VIEW = "login";
    static final String LOGIN_FORM_ATTRIBUTE = "loginForm";
    static final String REGISTERED_REDIRECT = "redirect:" + LOGIN_URL + "?" + LOGIN_REGISTERED_PARAMETER;

    public static final String LOGOUT_URL = "/logout";
    public static final String LOGOUT_SUCCESS_URL = LOGIN_URL + "?" + LOGIN_LOGOUT_PARAMETER;
    static final String LOGOUT_VIEW = "logout";
    static final String LOGOUT_FORM_ATTRIBUTE = "logoutForm";

    static final String NOTES_URL = "/notes";
    static final String NOTES_VIEW = "notes";
    static final String NOTES_ATTRIBUTE = "notes";

    static final String NEW_NOTE_URL = NOTES_URL + "/new";
    static final String NOTE_FORM_VIEW = "note-form";
    static final String NOTE_FORM_ATTRIBUTE = "noteForm";

    public static final String WEBJARS_URL_PATTERN = "/webjars/**";

    static final String SIGNED_IN_USERNAME_ATTRIBUTE = "signedInUsername";

    private WebConstants() {

    }
}
