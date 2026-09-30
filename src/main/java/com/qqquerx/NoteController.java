package com.qqquerx;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {
    private final List<Note> notes = new ArrayList<>();

    @GetMapping
    public List<Note> getAll() {
        return notes;
    }

    @PostMapping
    public Note add(@RequestBody Note note) {
        notes.add(note);
        return note;
    }

    @DeleteMapping
    public Note delete(@RequestBody Note note) {
        notes.remove(note);
        return note;
    }
}
