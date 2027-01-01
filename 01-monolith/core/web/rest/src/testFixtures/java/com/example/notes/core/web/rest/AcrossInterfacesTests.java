package com.example.notes.core.web.rest;

import org.htmlunit.WebClient;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlTextArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AcrossInterfacesTests {

    private static final String CONTENT = "Купить:\n\n  молоко 😀";
    private static final String OTHER_CONTENT = "Купить хлеб";
    private static final String THIRD_CONTENT = "Купить сыр";

    private String host;
    private TestAPI api;
    private WebClient browser;

    @BeforeEach
    void openBothInterfaces(@LocalServerPort int port) {
        this.host = "http://localhost:" + port;
        this.api = TestAPI.onPort(port);
        this.browser = new WebClient();
        this.browser.getOptions().setJavaScriptEnabled(false);
        this.browser.getOptions().setCssEnabled(false);
    }

    @AfterEach
    void closeBrowser() {
        this.browser.close();
    }

    @Test
    void noteOfTheAPIIsReadAndEditedOnThePages() throws IOException {
        String username = this.api.signUp();
        TestAPI user = this.api.signedInAs(username, TestAPI.PASSWORD);
        TestNote note = user.createNote(CONTENT);
        signIn(username);

        HtmlPage notePage = open("/notes/" + note.id());
        HtmlPage form = open("/notes/" + note.id() + "/edit");
        sendContent(form, OTHER_CONTENT);
        TestNote editedNote = user.readNote(note.id());

        assertThat(textsOf(notePage, "#content")).singleElement().asString().isEqualToNormalizingNewlines(CONTENT);
        assertThat(editedNote.content()).isEqualTo(OTHER_CONTENT);
        assertThat(editedNote.version()).isGreaterThan(note.version());
    }

    @Test
    void noteOfThePagesIsReadAndUpdatedThroughTheAPI() throws IOException {
        String username = this.api.signUp();
        TestAPI user = this.api.signedInAs(username, TestAPI.PASSWORD);
        signIn(username);

        HtmlPage notePage = sendContent(open("/notes/new"), CONTENT);
        UUID noteId = noteIdOf(notePage);
        TestNote note = user.readNote(noteId);
        user.put("/api/notes/" + noteId, Map.of("version", note.version(), "content", OTHER_CONTENT)).expectStatus().isOk();
        HtmlPage notesPage = open("/notes");

        assertThat(note.content()).isEqualToNormalizingNewlines(CONTENT);
        assertThat(textsOf(notesPage, ".list-group-item span")).containsExactly(OTHER_CONTENT);
    }

    @Test
    void editOfThePageThatTheAPIHasOvertakenBecomesANewNote() throws IOException {
        String username = this.api.signUp();
        TestAPI user = this.api.signedInAs(username, TestAPI.PASSWORD);
        TestNote note = user.createNote(CONTENT);
        signIn(username);

        HtmlPage form = open("/notes/" + note.id() + "/edit");
        user.put("/api/notes/" + note.id(), Map.of("version", note.version(), "content", OTHER_CONTENT));
        HtmlPage separateNotePage = sendContent(form, THIRD_CONTENT);

        assertThat(noteIdOf(separateNotePage)).isNotEqualTo(note.id());
        assertThat(user.readNote(note.id()).content()).isEqualTo(OTHER_CONTENT);
    }

    @Test
    void accountDeletedThroughTheAPIIsGoneOnThePages() throws IOException {
        String username = this.api.signUp();
        this.api.signedInAs(username, TestAPI.PASSWORD).delete("/api/user").expectStatus().isNoContent();

        HtmlPage page = signIn(username);

        assertThat(textsOf(page, ".alert-danger")).hasSize(1);
    }

    private HtmlPage open(String url) throws IOException {
        return this.browser.getPage(this.host + url);
    }

    private HtmlPage signIn(String username) throws IOException {
        HtmlPage form = open("/login");
        HtmlInput usernameField = form.getHtmlElementById("username");
        usernameField.setValue(username);
        HtmlInput passwordField = form.getHtmlElementById("password");
        passwordField.setValue(TestAPI.PASSWORD);
        return send(passwordField);
    }

    private static HtmlPage sendContent(HtmlPage form, String content) throws IOException {
        HtmlTextArea contentField = form.getHtmlElementById("content");
        contentField.setText(content);
        return send(contentField);
    }

    private static HtmlPage send(HtmlElement field) throws IOException {
        HtmlElement button = field.getEnclosingForm().querySelector("button[type=submit]");
        return button.click();
    }

    private static UUID noteIdOf(HtmlPage notePage) {
        String path = notePage.getUrl().getPath();
        return UUID.fromString(path.substring("/notes/".length()));
    }

    private static List<String> textsOf(HtmlPage page, String selector) {
        return page.querySelectorAll(selector).stream()
            .map(DomNode::getTextContent)
            .toList();
    }
}
