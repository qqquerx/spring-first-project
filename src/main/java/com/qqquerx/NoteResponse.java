package com.qqquerx;

import java.time.LocalDateTime;

public record NoteResponse(int id, String title, String text, Integer priority, LocalDateTime createdAt) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.id(), note.title(), note.text(), note.priority(), note.createdAt());
    }
}
