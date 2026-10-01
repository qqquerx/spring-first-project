package com.qqquerx;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;

@RestController
@RequestMapping("/notes")
public class NoteController {
//    private final List<Note> notes = new ArrayList<>();
    private HashMap<Integer, Note> notes = new HashMap<>();
    private int id = 1;

    @GetMapping()
    public Collection<Note> getAll() {
        return notes.values();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getById(@PathVariable int id) {
        Note note = notes.get(id);
        if (note == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(note);
    }


    @PostMapping
    public ResponseEntity<Note> add(@RequestBody CreateNoteRequest request) {
        Note note = new Note(id, request.text());
        notes.put(id++, note);
        return ResponseEntity.status(HttpStatus.CREATED).body(note);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (notes.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> put(@PathVariable int id, @RequestBody CreateNoteRequest request) {
        if (notes.get(id) == null) {
            return ResponseEntity.notFound().build();
        }
        Note note = new Note(id, request.text());
        notes.put(id, note);
        return ResponseEntity.ok(note);
    }
}
