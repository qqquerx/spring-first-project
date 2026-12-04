package com.qqquerx.controller;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;

import com.qqquerx.service.NoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    public  ResponseEntity<List<NoteResponse>> getAll(@AuthenticationPrincipal Jwt jwt) {
        Long ownerId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(noteService.getAll(ownerId));
    }


    @Operation(summary = "Получить заметку по id")
    @ApiResponse(responseCode = "200", description = "Заметка найдена")
    @ApiResponse(responseCode = "404", description = "Заметка не найдена", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getById(@PathVariable @Positive Long id, @AuthenticationPrincipal Jwt jwt) {
        Long ownerId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(noteService.getById(id, ownerId));
    }

    @Operation(summary = "Создать заметку")
    @ApiResponse(responseCode = "201", description = "Заметка создана")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @PostMapping
    public ResponseEntity<NoteResponse> add(@Valid @RequestBody CreateNoteRequest request, @AuthenticationPrincipal Jwt jwt) {
        Long ownerId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(request, ownerId));
    }

    @Operation(summary = "Удалить заметку по id")
    @ApiResponse(responseCode = "204", description = "Заметка удалена")
    @ApiResponse(responseCode = "404", description = "Заметки нет", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id, @AuthenticationPrincipal Jwt jwt) {
        Long ownerId = Long.valueOf(jwt.getSubject());
        noteService.deleteById(id, ownerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Изменить заметку по id")
    @ApiResponse(responseCode = "200", description = "Заметка изменена")
    @ApiResponse(responseCode = "400", description = "Не соблюдены условия", content = @Content)
    @ApiResponse(responseCode = "404", description = "Заметка не найдена", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> put(@PathVariable @Positive Long id, @Valid @RequestBody CreateNoteRequest request, @AuthenticationPrincipal Jwt jwt) {
        Long ownerId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(noteService.update(id, request, ownerId));
    }
}
