package com.example.notes.page;

public final class PageConstants {

    static final String USERNAME_FIELD = "username";
    static final String PASSWORD_FIELD = "password";

    static final Text LOGIN_TITLE = new Text("login.title");
    static final Text LOGIN_USERNAME = new Text("login.username");
    static final Text LOGIN_PASSWORD = new Text("login.password");
    static final Text LOGIN_SUBMIT = new Text("login.submit");
    private static final Text LOGIN_ERROR_TEXT = new Text("login.error");
    public static final Message LOGIN_ERROR = new Message(MessageType.ERROR, LOGIN_ERROR_TEXT);
    private static final Text LOGIN_UNAVAILABLE_TEXT = new Text("login.unavailable");
    public static final Message LOGIN_UNAVAILABLE = new Message(MessageType.ERROR, LOGIN_UNAVAILABLE_TEXT);
    private static final Text LOGIN_REGISTERED_TEXT = new Text("login.registered");
    public static final Message LOGIN_REGISTERED = new Message(MessageType.SUCCESS, LOGIN_REGISTERED_TEXT);
    private static final Text LOGIN_LOGOUT_TEXT = new Text("login.logout");
    public static final Message LOGIN_LOGOUT = new Message(MessageType.SUCCESS, LOGIN_LOGOUT_TEXT);

    static final Text LOGOUT_TITLE = new Text("logout.title");
    static final Text LOGOUT_SUBMIT = new Text("logout.submit");

    static final Text SIGN_UP_TITLE = new Text("signup.title");
    static final Text SIGN_UP_USERNAME = new Text("signup.username");
    static final Text SIGN_UP_PASSWORD = new Text("signup.password");
    static final Text SIGN_UP_SUBMIT = new Text("signup.submit");

    private PageConstants() {

    }
}
