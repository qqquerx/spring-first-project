package com.qqquerx.service;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Note;
import com.qqquerx.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoteService {
    private final NoteRepository repository;

    public NoteService(NoteRepository repository) {
        this.repository = repository;
    }

    public List<NoteResponse> getAll() {
        return repository.findAll().stream()
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse getById(int id) {
        return NoteResponse.from(findOrThrow(id));
    }

    public NoteResponse create(CreateNoteRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Note note = new Note(repository.nextId(), request.title(), request.text(), request.priority(), request.tags(), request.deadline(), now, now);
        return NoteResponse.from(repository.save(note));
    }

    public NoteResponse update(int id, CreateNoteRequest request) {
        Note existing = findOrThrow(id);
        LocalDateTime upd = LocalDateTime.now();
        Note note = new Note(existing.id(), request.title(), request.text(), request.priority(), request.tags(), request.deadline(), existing.createdAt(), upd);
        return NoteResponse.from(repository.save(note));
    }

    public void deleteById(int id) {
        if(!repository.delete(id)) {
            throw new NoteNotFoundException(id);
        }
    }

    private Note findOrThrow(int id) {
        return repository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }
}
