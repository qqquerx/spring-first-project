package com.qqquerx.dto;

import com.qqquerx.model.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateCategoryRequest(
        @Schema(description = "Заголовок", example = "Учеба")
        @NotBlank(message ="Название обязательно")
        @Size(min = 2, max = 100)
        String name

        ) {
}
