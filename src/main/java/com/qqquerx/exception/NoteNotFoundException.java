package com.qqquerx.exception;

public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(int id) {
        super("Заметка с id " + id + " не найдена");
    }
}
