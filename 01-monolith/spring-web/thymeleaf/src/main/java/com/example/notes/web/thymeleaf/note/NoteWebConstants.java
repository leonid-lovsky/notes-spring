package com.example.notes.web.thymeleaf.note;

final class NoteWebConstants {

    static final String NOTES_URL = "/notes";
    static final String NOTES_VIEW = "notes";
    static final String NOTES_ATTRIBUTE = "notes";

    static final String NOTE_ID_VARIABLE = "noteId";
    static final String NOTE_URL = NOTES_URL + "/{" + NOTE_ID_VARIABLE + "}";
    static final String NOTE_VIEW = "note";
    static final String NOTE_REDIRECT = "redirect:" + NOTE_URL;
    static final String NOTE_ATTRIBUTE = "note";
    static final String NEW_NOTE_URL = NOTES_URL + "/new";
    static final String EDIT_NOTE_URL = NOTE_URL + "/edit";
    static final String NOTE_FORM_VIEW = "note-form";
    static final String NOTE_FORM_ATTRIBUTE = "noteForm";
    static final String CONTENT_FIELD = "content";
    static final long UNKNOWN_VERSION = -1;

    private NoteWebConstants() {

    }
}
