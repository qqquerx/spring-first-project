package com.qqquerx.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CreateNoteRequest(
        @Schema(description = "Заголовок", example = "Магазин")
        @NotBlank(message ="Название обязательно")
        @Size(min = 2, max = 100)
        String title,

        @Schema(description = "Заметка", example = "Купить протеин")
        @NotBlank(message = "Заметка обязательна")
        @Size(min = 2, max = 2000)
        String text,

        @Schema(description = "Приоритет", example = "1")
        @NotNull(message = "Приоритет обязателен")
        @Positive
        @Max(value = 5)
        Integer priority,

        @ArraySchema(
                arraySchema = @Schema(description = "Теги"),
                schema = @Schema(description = "Тег", example = "срочно")
        )
        @Size(max = 5, message = "Максимум 5 тегов")
        List<@NotBlank(message = "Тег не должен быть пустым") String> tags,

        @Schema(description = "Дедлайн(необязательно)", example = "2027-07-07")
        @FutureOrPresent(message = "Дата не может быть в прошлом")
        LocalDate deadline,

        @Schema(description = "id категории(необязательно)", example = "67")
        @Positive
        Long categoryId

        ) {
}
