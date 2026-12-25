package com.example.notes.web.thymeleaf.user;

public interface UserWebConstants {

    String SIGN_UP_URL = "/signup";
    String SIGN_UP_VIEW = "signup";
    String SIGN_UP_FORM_ATTRIBUTE = "signUpForm";
    String USERNAME_FIELD = "username";
    String PASSWORD_FIELD = "password";
    String USERNAME_TAKEN_CODE = "signup.username.taken";

    String LOGIN_URL = "/login";
    String LOGIN_ERROR_PARAMETER = "error";
    String LOGIN_REGISTERED_PARAMETER = "registered";
    String LOGIN_LOGOUT_PARAMETER = "logout";
    String LOGIN_FAILURE_URL = LOGIN_URL + "?" + LOGIN_ERROR_PARAMETER;
    String LOGIN_VIEW = "login";
    String LOGIN_FORM_ATTRIBUTE = "loginForm";
    String REGISTERED_REDIRECT = "redirect:" + LOGIN_URL + "?" + LOGIN_REGISTERED_PARAMETER;

    String LOGOUT_URL = "/logout";
    String LOGOUT_SUCCESS_URL = LOGIN_URL + "?" + LOGIN_LOGOUT_PARAMETER;
    String LOGOUT_VIEW = "logout";
    String LOGOUT_FORM_ATTRIBUTE = "logoutForm";
}
