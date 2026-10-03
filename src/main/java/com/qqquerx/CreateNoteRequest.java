package com.qqquerx;

import jakarta.validation.constraints.*;

public record CreateNoteRequest(
        @NotBlank(message ="Название обязательно")
        @Size(min = 2, max = 100)
        String title,

        @NotBlank(message = "Заметка обязательна")
        @Size(min = 2, max = 2000000)
        String text,

        @NotNull(message = "Приоритет обязателен")
        @Positive
        @Max(value = 5)
        Integer priority

        ) {
}
