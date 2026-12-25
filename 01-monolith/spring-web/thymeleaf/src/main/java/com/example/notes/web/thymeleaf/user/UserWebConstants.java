package com.example.notes.web.thymeleaf.user;

public final class UserWebConstants {

    public static final String SIGN_UP_URL = "/signup";
    static final String SIGN_UP_VIEW = "signup";
    static final String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    static final String USERNAME_FIELD = "username";
    static final String PASSWORD_FIELD = "password";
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
    public static final String LOGOUT_FORM_ATTRIBUTE = "logoutForm";

    private UserWebConstants() {

    }
}
