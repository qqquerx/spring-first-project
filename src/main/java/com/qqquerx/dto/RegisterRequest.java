package com.qqquerx.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @Schema(description = "Логин", example = "supercoollogin")
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 50, message = "Логин от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Логин может содержать только латинские буквы, цифры и _-")
        String username,

        @Schema(description = "Пароль: от 8 символов, буква, цифра и спецсимвол", example = "your-Password1")
        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 72, message = "Пароль от 8 до 72 символов")
        @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$", message = "Пароль должен содержать букву, цифру и спецсимвол")
        String password
        ) {
}
