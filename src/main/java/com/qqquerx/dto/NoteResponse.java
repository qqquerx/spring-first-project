package com.qqquerx.dto;

import com.qqquerx.model.Note;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record NoteResponse(Long id, String title, String text, Integer priority, List<String> tags, LocalDate deadline, LocalDateTime createdAt) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getText(), note.getPriority(), note.getTags(), note.getDeadline(), note.getCreatedAt());
    }
}
