package com.qqquerx.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CreateNoteRequest(
        @NotBlank(message ="Название обязательно")
        @Size(min = 2, max = 100)
        String title,

        @NotBlank(message = "Заметка обязательна")
        @Size(min = 2, max = 2000)
        String text,

        @NotNull(message = "Приоритет обязателен")
        @Positive
        @Max(value = 5)
        Integer priority,

        @Size(max = 5, message = "Максимум 5 тегов")
        List<@NotBlank(message = "Тег не должен быть пустым") String> tags,

        @FutureOrPresent(message = "Дата не может быть в прошлом")
        LocalDate deadline

        ) {
}
