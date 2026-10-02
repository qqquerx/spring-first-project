package com.qqquerx;

import java.time.LocalDateTime;

public record Note(int id, String text, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
