package com.qqquerx;

import java.time.LocalDateTime;

public record Note(int id, String title, String text, Integer priority, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
