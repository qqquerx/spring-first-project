package com.qqquerx.repository;

import com.qqquerx.model.Note;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class NoteRepository {
    private final Map<Integer, Note> notes = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public int nextId() {
        return idGenerator.getAndIncrement();
    }

    public List<Note> findAll() {
        return notes.values().stream().toList();
    }

    public Optional<Note> findById(int id) {
        return Optional.ofNullable(notes.get(id));
    }

    public Note save(Note note) {
        notes.put(note.id(), note);
        return note;
    }

    public boolean delete(int id) {
        return notes.remove(id) != null;
    }
}
