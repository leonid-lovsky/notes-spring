package com.example.notes.web.thymeleaf.note;

@SuppressWarnings("java:S1214")
interface NoteWebConstants {

    String NOTES_URL = "/notes";
    String NOTES_VIEW = "notes/notesList";
    String NOTES_ATTRIBUTE = "notes";

    String NOTE_ID_VARIABLE = "noteId";
    String NOTE_URL = NOTES_URL + "/{" + NOTE_ID_VARIABLE + "}";
    String NOTE_VIEW = "notes/noteDetails";
    String NOTE_REDIRECT = "redirect:" + NOTE_URL;
    String NOTE_ATTRIBUTE = "note";
    String NEW_NOTE_URL = NOTES_URL + "/new";
    String EDIT_NOTE_URL = NOTE_URL + "/edit";
    String NOTE_FORM_VIEW = "notes/createOrUpdateNoteForm";
    String NOTE_FORM_ATTRIBUTE = "noteForm";
    String CONTENT_FIELD = "content";
    long UNKNOWN_VERSION = -1;
}
