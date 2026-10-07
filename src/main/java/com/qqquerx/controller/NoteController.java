package com.qqquerx.controller;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
@Tag(name = "notes", description = "работа с заметками")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @Operation(summary = "Получить все заметки")
    @ApiResponse(responseCode = "200", description = "Заметки найдены")
    @GetMapping
    public List<NoteResponse> getAll() {
        return noteService.getAll();
    }


    @Operation(summary = "Получить заметку по id")
    @ApiResponse(responseCode = "200", description = "Заметка найдена")
    @ApiResponse(responseCode = "404", description = "Заметка не найдена", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getById(@PathVariable @Positive int id) {
        return ResponseEntity.ok(noteService.getById(id));
    }

    @Operation(summary = "Создать заметку")
    @ApiResponse(responseCode = "201", description = "Заметка создана")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @PostMapping
    public ResponseEntity<NoteResponse> add(@Valid @RequestBody CreateNoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(request));
    }

    @Operation(summary = "Удалить заметку по id")
    @ApiResponse(responseCode = "200", description = "Заметка удалена")
    @ApiResponse(responseCode = "404", description = "Заметки нет", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "ID заметки", example = "1")@PathVariable @Positive int id) {
        noteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Изменить заметку по id")
    @ApiResponse(responseCode = "200", description = "Заметка изменена")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "404", description = "Заметка не найдена", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> put(@Parameter(description = "ID заметки", example = "1")@PathVariable @Positive int id, @Valid @RequestBody CreateNoteRequest request) {
        return ResponseEntity.ok(noteService.update(id, request));
    }
}
