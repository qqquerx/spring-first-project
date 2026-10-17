package com.qqquerx.exception;

public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(Long id) {
        super("Заметка с id " + id + " не найдена");
    }
}
