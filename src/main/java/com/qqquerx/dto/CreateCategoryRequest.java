package com.qqquerx.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @Schema(description = "Заголовок", example = "Учеба")
        @NotBlank(message ="Название обязательно")
        @Size(min = 2, max = 100)
        String name

        ) {
}
