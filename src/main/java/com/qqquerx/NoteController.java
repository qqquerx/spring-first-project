package com.qqquerx;

import com.qqquerx.exception.NoteNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;

@RestController
@RequestMapping("/notes")
public class NoteController {
    private HashMap<Integer, Note> notes = new HashMap<>();
    private int id = 1;

    @GetMapping
    public List<NoteResponse> getAll() {
        return notes.values().stream()
                .map(NoteResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getById(@PathVariable @Positive int id) {
        Note note = notes.get(id);
        if (note == null) {
            throw new NoteNotFoundException(id);
        }
        return ResponseEntity.ok(NoteResponse.from(note));
    }


    @PostMapping
    public ResponseEntity<NoteResponse> add(@Valid @RequestBody CreateNoteRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Note note = new Note(id, request.title(), request.text(), request.priority(), request.tags(), request.deadline(), now, now);
        notes.put(id++, note);
        NoteResponse back = NoteResponse.from(note);
        return ResponseEntity.status(HttpStatus.CREATED).body(back);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive int id) {
        if (notes.remove(id) == null) {
            throw new NoteNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> put(@PathVariable @Positive int id, @Valid @RequestBody CreateNoteRequest request) {
        if (notes.get(id) == null) {
            throw new NoteNotFoundException(id);
        }
        LocalDateTime newUpd = LocalDateTime.now();
        Note note = new Note(id, request.title(), request.text(), request.priority(), request.tags(), request.deadline(), notes.get(id).createdAt(), newUpd);
        notes.put(id, note);
        NoteResponse back = NoteResponse.from(note);
        return ResponseEntity.ok(back);
    }
}
