package com.qqquerx.controller;

import com.qqquerx.dto.CategoryResponse;
import com.qqquerx.dto.CreateCategoryRequest;
import com.qqquerx.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categories")
@Tag(name = "categories", description = "работа с категориями")
public class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(summary = "Получить все категории")
    @ApiResponse(responseCode = "200", description = "Категории найдены")
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @Operation(summary = "Получить категорию по id")
    @ApiResponse(responseCode = "200", description = "Категория найдена")
    @ApiResponse(responseCode = "404", description = "Категория не найдена", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Создать категорию")
    @ApiResponse(responseCode = "201", description = "Категория создана")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @PostMapping
    public ResponseEntity<CategoryResponse> add(@Valid @RequestBody CreateCategoryRequest req) {
        CategoryResponse response = service.create(req);
        URI location = URI.create("/categories/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Удалить категорию по id")
    @ApiResponse(responseCode = "204", description = "Категория удалена")
    @ApiResponse(responseCode = "404", description = "Категории нет", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Изменить категорию по id")
    @ApiResponse(responseCode = "200", description = "Категория изменена")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "404", description = "Категория не найдена", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> put(@PathVariable @Positive Long id, @Valid @RequestBody CreateCategoryRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }
}
