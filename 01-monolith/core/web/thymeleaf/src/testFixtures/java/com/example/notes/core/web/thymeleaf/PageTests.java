package com.example.notes.core.web.thymeleaf;

import org.htmlunit.WebClient;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlTextArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class PageTests {

    private static final String HOST = "http://localhost:";
    private static final String SIGN_UP_URL = "/signup";
    private static final String LOGIN_URL = "/login";
    private static final String NOTES_URL = "/notes";
    private static final String NEW_NOTE_URL = "/notes/new";
    private static final String EDIT_PATH = "/edit";
    private static final String ACCOUNT_URL = "/account";
    private static final String USERNAME_URL = "/account/username";
    private static final String PASSWORD_URL = "/account/password";
    private static final String DELETE_ACCOUNT_URL = "/account/delete";
    private static final String CURRENT_PASSWORD_FIELD = "currentPassword";
    private static final String NEW_PASSWORD_FIELD = "newPassword";
    private static final String USERNAME_FIELD = "username";
    private static final String PASSWORD_FIELD = "password";
    private static final String NOTE_ID_FIELD = "noteId";
    private static final String CONTENT_FIELD = "content";
    private static final String BUTTON = "button[type=submit]";
    private static final String SIGNED_IN_USERNAME = ".navbar-text";
    private static final String FIELD_ERROR = ".invalid-feedback";
    private static final String FORM_ERROR = ".alert-danger";
    private static final String NOTE = ".list-group-item span";
    private static final String NOTE_LINK = ".list-group-item";
    private static final String NOTE_CONTENT = "#content";
    private static final String DELETE_LINK = "a[href$='/delete']";
    private static final String DELETE_BUTTON = ".btn-danger";
    private static final String EDIT_LINK = "a[href$='/edit']";
    private static final String PASSWORD = "correct horse";
    private static final String OTHER_PASSWORD = "wrong horse";
    private static final String CONTENT = "Купить молоко 😀 <b>сегодня</b>";
    private static final String OTHER_CONTENT = "Купить хлеб";
    private static final String THIRD_CONTENT = "Купить сыр";
    private static final String CONTENT_OF_SEVERAL_LINES = "Купить:\n\n  молоко\n  хлеб";
    private static final String CONTENT_AFTER_AN_EMPTY_LINE = "\n\nКупить молоко";
    private static final int NOT_FOUND = 404;
    private static final String CONTENT_WITH_A_FORBIDDEN_CHARACTER = CONTENT + "\u0000";
    private static final int LETTERS_OF_A_LONG_DOCUMENT = 300_000;

    @LocalServerPort
    private int port;

    private WebClient browser;

    @BeforeEach
    void openBrowser() {
        this.browser = new WebClient();
        this.browser.getOptions().setJavaScriptEnabled(false);
        this.browser.getOptions().setCssEnabled(false);
    }

    @AfterEach
    void closeBrowser() {
        this.browser.close();
    }

    @Test
    void userSignsUpAndSignsIn() throws IOException {
        String username = uniqueUsername();

        HtmlPage pageAfterSignUp = signUp(username);
        HtmlPage pageAfterSignIn = signIn(username, PASSWORD);

        assertThat(pathOf(pageAfterSignUp)).isEqualTo(LOGIN_URL);
        assertThat(textsOf(pageAfterSignIn, SIGNED_IN_USERNAME)).containsExactly(username);
    }

    @Test
    void takenUsernameIsRefusedInAnotherCase() throws IOException {
        String username = uniqueUsername();
        String sameUsername = username.toUpperCase(Locale.ROOT);
        signUp(username);

        HtmlPage page = signUp(sameUsername);

        assertThat(pathOf(page)).isEqualTo(SIGN_UP_URL);
        assertThat(textsOf(page, FIELD_ERROR)).singleElement().asString().contains(sameUsername);
    }

    @Test
    void wrongPasswordIsRefused() throws IOException {
        String username = uniqueUsername();
        signUp(username);

        HtmlPage page = signIn(username, OTHER_PASSWORD);

        assertThat(pathOf(page)).isEqualTo(LOGIN_URL);
        assertThat(textsOf(page, FORM_ERROR)).hasSize(1);
        assertThat(textsOf(page, SIGNED_IN_USERNAME)).isEmpty();
    }

    @Test
    void notesAreShownOnlyAfterSignIn() throws IOException {
        HtmlPage page = open(NOTES_URL);

        assertThat(pathOf(page)).isEqualTo(LOGIN_URL);
    }

    @Test
    void createdNoteIsOpenedAndListedAsItWasTyped() throws IOException {
        signUpAndSignIn();

        HtmlPage page = createNote(CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(textsOf(page, NOTE_CONTENT)).containsExactly(CONTENT);
        assertThat(textsOf(notesPage, NOTE)).containsExactly(CONTENT);
    }

    @Test
    void noteIsOpenedFromTheListWithItsLines() throws IOException {
        signUpAndSignIn();
        createNote(CONTENT_OF_SEVERAL_LINES);
        HtmlPage notesPage = open(NOTES_URL);

        HtmlPage page = openNote(notesPage);

        assertThat(textsOf(page, NOTE_CONTENT)).singleElement().asString().isEqualToNormalizingNewlines(CONTENT_OF_SEVERAL_LINES);
    }

    @Test
    void noteOfAnotherUserLooksLikeAMissingOne() throws IOException {
        signUpAndSignIn();
        String noteURL = pathOf(createNote(CONTENT));
        String missingNoteURL = NOTES_URL + "/" + UUID.randomUUID();
        this.browser.getCookieManager().clearCookies();
        signUpAndSignIn();
        this.browser.getOptions().setThrowExceptionOnFailingStatusCode(false);

        HtmlPage page = open(noteURL);
        HtmlPage missingPage = open(missingNoteURL);

        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(NOT_FOUND);
        assertThat(missingPage.getWebResponse().getStatusCode()).isEqualTo(NOT_FOUND);
        assertThat(page.getBody().getTextContent()).isEqualTo(missingPage.getBody().getTextContent());
    }

    @Test
    void formSentTwiceCreatesOneNote() throws IOException {
        signUpAndSignIn();
        HtmlPage form = open(NEW_NOTE_URL);

        HtmlPage firstPage = sendContent(form, CONTENT);
        HtmlPage secondPage = sendContent(form, CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(pathOf(secondPage)).isEqualTo(pathOf(firstPage));
        assertThat(textsOf(notesPage, NOTE)).containsExactly(CONTENT);
    }

    @Test
    void otherTextInAFormSentAgainIsNotLost() throws IOException {
        signUpAndSignIn();
        HtmlPage form = open(NEW_NOTE_URL);

        sendContent(form, CONTENT);
        HtmlPage page = sendContent(form, OTHER_CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(textsOf(page, NOTE_CONTENT)).containsExactly(OTHER_CONTENT);
        assertThat(textsOf(notesPage, NOTE)).containsExactlyInAnyOrder(CONTENT, OTHER_CONTENT);
    }

    @Test
    void identifierOfANoteOfAnotherUserChangesNothing() throws IOException {
        String username = signUpAndSignIn();
        HtmlPage form = open(NEW_NOTE_URL);
        String noteId = noteIdOf(form).getValue();
        sendContent(form, CONTENT);
        this.browser.getCookieManager().clearCookies();
        signUpAndSignIn();

        HtmlPage otherForm = open(NEW_NOTE_URL);
        noteIdOf(otherForm).setValue(noteId);
        sendContent(otherForm, CONTENT);
        HtmlPage otherPage = open(NOTES_URL);
        this.browser.getCookieManager().clearCookies();
        signIn(username, PASSWORD);
        HtmlPage page = open(NOTES_URL);

        assertThat(textsOf(otherPage, NOTE)).containsExactly(CONTENT);
        assertThat(textsOf(page, NOTE)).containsExactly(CONTENT);
    }

    @Test
    void longDocumentIsSaved() throws IOException {
        String longContent = "ж".repeat(LETTERS_OF_A_LONG_DOCUMENT);
        signUpAndSignIn();

        HtmlPage page = createNote(longContent);

        assertThat(textsOf(page, NOTE_CONTENT)).containsExactly(longContent);
    }

    @Test
    void refusedTextIsKeptInTheForm() throws IOException {
        signUpAndSignIn();

        HtmlPage page = createNote(CONTENT_WITH_A_FORBIDDEN_CHARACTER);

        assertThat(contentOf(page).getText()).startsWith(CONTENT);
        assertThat(textsOf(page, FIELD_ERROR)).hasSize(1);
        assertThat(textsOf(open(NOTES_URL), NOTE)).isEmpty();
    }

    @Test
    void noteIsEditedFromItsPage() throws IOException {
        signUpAndSignIn();
        HtmlPage notePage = createNote(CONTENT);

        HtmlPage form = openEditForm(notePage);
        String offeredContent = contentOf(form).getText();
        HtmlPage page = sendContent(form, OTHER_CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(offeredContent).isEqualTo(CONTENT);
        assertThat(pathOf(page)).isEqualTo(pathOf(notePage));
        assertThat(textsOf(page, NOTE_CONTENT)).containsExactly(OTHER_CONTENT);
        assertThat(textsOf(notesPage, NOTE)).containsExactly(OTHER_CONTENT);
    }

    @Test
    void textIsNotChangedByOpeningAndSavingIt() throws IOException {
        signUpAndSignIn();
        HtmlPage notePage = createNote(CONTENT_AFTER_AN_EMPTY_LINE);

        HtmlPage form = openEditForm(notePage);
        HtmlPage page = send(contentOf(form));

        assertThat(textsOf(page, NOTE_CONTENT)).singleElement().asString().isEqualToNormalizingNewlines(CONTENT_AFTER_AN_EMPTY_LINE);
    }

    @Test
    void editSentTwiceLeavesOneNote() throws IOException {
        signUpAndSignIn();
        HtmlPage notePage = createNote(CONTENT);
        HtmlPage form = openEditForm(notePage);

        sendContent(form, OTHER_CONTENT);
        HtmlPage page = sendContent(form, OTHER_CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(pathOf(page)).isEqualTo(pathOf(notePage));
        assertThat(textsOf(notesPage, NOTE)).containsExactly(OTHER_CONTENT);
    }

    @Test
    void textTypedOverAnOlderVersionBecomesANewNote() throws IOException {
        signUpAndSignIn();
        HtmlPage notePage = createNote(CONTENT);
        HtmlPage form = openEditForm(notePage);
        HtmlPage olderForm = openEditForm(notePage);

        sendContent(form, OTHER_CONTENT);
        HtmlPage page = sendContent(olderForm, THIRD_CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(pathOf(page)).isNotEqualTo(pathOf(notePage));
        assertThat(textsOf(page, NOTE_CONTENT)).containsExactly(THIRD_CONTENT);
        assertThat(textsOf(notesPage, NOTE)).containsExactlyInAnyOrder(OTHER_CONTENT, THIRD_CONTENT);
    }

    @Test
    void refusedEditIsCorrectedInTheSameForm() throws IOException {
        signUpAndSignIn();
        HtmlPage notePage = createNote(CONTENT);

        HtmlPage form = openEditForm(notePage);
        HtmlPage refusedForm = sendContent(form, CONTENT_WITH_A_FORBIDDEN_CHARACTER);
        HtmlPage page = sendContent(refusedForm, OTHER_CONTENT);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(textsOf(refusedForm, FIELD_ERROR)).hasSize(1);
        assertThat(pathOf(page)).isEqualTo(pathOf(notePage));
        assertThat(textsOf(notesPage, NOTE)).containsExactly(OTHER_CONTENT);
    }

    @Test
    void noteOfAnotherUserIsNotEdited() throws IOException {
        String username = signUpAndSignIn();
        String noteURL = pathOf(createNote(CONTENT));
        String editURL = noteURL + EDIT_PATH;
        this.browser.getCookieManager().clearCookies();
        signUpAndSignIn();
        HtmlPage ownNotePage = createNote(OTHER_CONTENT);
        HtmlPage ownForm = openEditForm(ownNotePage);
        this.browser.getOptions().setThrowExceptionOnFailingStatusCode(false);

        HtmlPage form = open(editURL);
        contentOf(ownForm).getEnclosingForm().setActionAttribute(editURL);
        HtmlPage page = sendContent(ownForm, THIRD_CONTENT);
        this.browser.getCookieManager().clearCookies();
        signIn(username, PASSWORD);
        HtmlPage notePage = open(noteURL);

        assertThat(form.getWebResponse().getStatusCode()).isEqualTo(NOT_FOUND);
        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(NOT_FOUND);
        assertThat(textsOf(notePage, NOTE_CONTENT)).containsExactly(CONTENT);
    }

    @Test
    void noteIsDeletedFromItsPage() throws IOException {
        signUpAndSignIn();
        createNote(OTHER_CONTENT);
        HtmlPage notePage = createNote(CONTENT);

        HtmlElement link = notePage.querySelector(DELETE_LINK);
        HtmlPage question = link.click();
        HtmlElement button = question.querySelector(DELETE_BUTTON);
        HtmlPage page = button.click();

        assertThat(pathOf(page)).isEqualTo(NOTES_URL);
        assertThat(textsOf(page, NOTE)).containsExactly(OTHER_CONTENT);
    }

    @Test
    void notesOfAnotherUserAreNotShown() throws IOException {
        signUpAndSignIn();
        createNote(CONTENT);
        this.browser.getCookieManager().clearCookies();
        signUpAndSignIn();

        HtmlPage page = open(NOTES_URL);

        assertThat(pathOf(page)).isEqualTo(NOTES_URL);
        assertThat(textsOf(page, NOTE)).isEmpty();
    }

    @Test
    void renamedUserSignsInWithTheNewUsername() throws IOException {
        signUpAndSignIn();
        String newUsername = uniqueUsername();

        HtmlPage form = open(USERNAME_URL);
        HtmlPage page = sendField(form, USERNAME_FIELD, newUsername);
        this.browser.getCookieManager().clearCookies();
        HtmlPage pageAfterSignIn = signIn(newUsername, PASSWORD);

        assertThat(pathOf(page)).isEqualTo(ACCOUNT_URL);
        assertThat(textsOf(page, SIGNED_IN_USERNAME)).containsExactly(newUsername);
        assertThat(textsOf(pageAfterSignIn, SIGNED_IN_USERNAME)).containsExactly(newUsername);
    }

    @Test
    void changedPasswordReplacesTheFormerOne() throws IOException {
        String username = signUpAndSignIn();

        HtmlPage form = open(PASSWORD_URL);
        HtmlInput currentPasswordField = form.getHtmlElementById(CURRENT_PASSWORD_FIELD);
        currentPasswordField.setValue(PASSWORD);
        HtmlPage page = sendField(form, NEW_PASSWORD_FIELD, OTHER_PASSWORD);
        this.browser.getCookieManager().clearCookies();
        HtmlPage pageWithTheFormerPassword = signIn(username, PASSWORD);
        HtmlPage pageWithTheNewPassword = signIn(username, OTHER_PASSWORD);

        assertThat(pathOf(page)).isEqualTo(ACCOUNT_URL);
        assertThat(textsOf(pageWithTheFormerPassword, FORM_ERROR)).hasSize(1);
        assertThat(textsOf(pageWithTheNewPassword, SIGNED_IN_USERNAME)).containsExactly(username);
    }

    @Test
    void accountIsDeletedWithItsNotesAfterThePassword() throws IOException {
        String username = signUpAndSignIn();
        createNote(CONTENT);

        HtmlPage refusedForm = sendField(open(DELETE_ACCOUNT_URL), PASSWORD_FIELD, OTHER_PASSWORD);
        HtmlPage page = sendField(open(DELETE_ACCOUNT_URL), PASSWORD_FIELD, PASSWORD);
        HtmlPage pageAfterSignIn = signIn(username, PASSWORD);
        signUp(username);
        signIn(username, PASSWORD);
        HtmlPage notesPage = open(NOTES_URL);

        assertThat(textsOf(refusedForm, FIELD_ERROR)).hasSize(1);
        assertThat(pathOf(page)).isEqualTo(LOGIN_URL);
        assertThat(textsOf(pageAfterSignIn, FORM_ERROR)).hasSize(1);
        assertThat(textsOf(notesPage, NOTE)).isEmpty();
    }

    private static HtmlPage sendField(HtmlPage form, String fieldId, String value) throws IOException {
        HtmlInput field = form.getHtmlElementById(fieldId);
        field.setValue(value);
        return send(field);
    }

    private String signUpAndSignIn() throws IOException {
        String username = uniqueUsername();
        signUp(username);
        signIn(username, PASSWORD);
        return username;
    }

    private HtmlPage signUp(String username) throws IOException {
        return sendCredentials(SIGN_UP_URL, username, PASSWORD);
    }

    private HtmlPage signIn(String username, String password) throws IOException {
        return sendCredentials(LOGIN_URL, username, password);
    }

    private HtmlPage sendCredentials(String url, String username, String password) throws IOException {
        HtmlPage page = open(url);
        HtmlInput usernameField = page.getHtmlElementById(USERNAME_FIELD);
        usernameField.setValue(username);
        HtmlInput passwordField = page.getHtmlElementById(PASSWORD_FIELD);
        passwordField.setValue(password);
        return send(passwordField);
    }

    private HtmlPage createNote(String content) throws IOException {
        HtmlPage form = open(NEW_NOTE_URL);
        return sendContent(form, content);
    }

    private static HtmlPage openNote(HtmlPage notesPage) throws IOException {
        HtmlElement link = notesPage.querySelector(NOTE_LINK);
        return link.click();
    }

    private static HtmlPage openEditForm(HtmlPage notePage) throws IOException {
        HtmlElement link = notePage.querySelector(EDIT_LINK);
        return link.click();
    }

    private static HtmlTextArea contentOf(HtmlPage form) {
        return form.getHtmlElementById(CONTENT_FIELD);
    }

    private static HtmlPage sendContent(HtmlPage form, String content) throws IOException {
        HtmlTextArea contentField = contentOf(form);
        contentField.setText(content);
        return send(contentField);
    }

    private static HtmlInput noteIdOf(HtmlPage form) {
        return form.getHtmlElementById(NOTE_ID_FIELD);
    }

    private HtmlPage open(String url) throws IOException {
        return this.browser.getPage(HOST + this.port + url);
    }

    private static HtmlPage send(HtmlElement field) throws IOException {
        HtmlForm formOfTheField = field.getEnclosingForm();
        HtmlElement button = formOfTheField.querySelector(BUTTON);
        return button.click();
    }

    private static String pathOf(HtmlPage page) {
        return page.getUrl().getPath();
    }

    private static List<String> textsOf(HtmlPage page, String selector) {
        return page.querySelectorAll(selector).stream()
            .map(DomNode::getTextContent)
            .toList();
    }

    private static String uniqueUsername() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return "Bob-" + uniquePart;
    }
}
