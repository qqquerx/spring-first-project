package com.qqquerx.dto;

import com.qqquerx.model.Note;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record NoteResponse(Long id, String title, String text, Integer priority, List<String> tags, LocalDate deadline, LocalDateTime createdAt, CategoryResponse category) {
    public static NoteResponse from(Note note) {
        List<String> tags = new ArrayList<>(note.getTags());
        return new NoteResponse(note.getId(), note.getTitle(), note.getText(), note.getPriority(), tags, note.getDeadline(), note.getCreatedAt(), note.getCategory() == null ? null : CategoryResponse.from(note.getCategory()));
    }
}
