package com.qqquerx.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record Note(int id, String title, String text, Integer priority, List<String> tags, LocalDate deadline, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
