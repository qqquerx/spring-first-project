package com.qqquerx.controller;

import com.qqquerx.dto.LoginRequest;
import com.qqquerx.dto.RegisterRequest;
import com.qqquerx.dto.TokenResponse;
import com.qqquerx.dto.UserResponse;
import com.qqquerx.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "auth", description = "регистрация и вход")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @Operation(summary = "Зарегистрироваться")
    @ApiResponse(responseCode = "201", description = "Успешно зарегистрирован")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "409", description = "Пользователь уже существует", content = @Content)
    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@RequestBody @Valid RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(req));
    }

    @Operation(summary = "Войти")
    @ApiResponse(responseCode = "200", description = "Успешно вошел")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "401", description = "Неправильный логин или пароль", content = @Content)
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest req) {
        return ResponseEntity.ok(service.login(req));
    }
}
