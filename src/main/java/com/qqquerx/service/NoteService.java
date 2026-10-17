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

    public NoteResponse getById(Long id) {
        return NoteResponse.from(findOrThrow(id));
    }

    public NoteResponse create(CreateNoteRequest request) {
        return NoteResponse.from(repository.save(Note.createNote(request.title(), request.text(), request.priority(), request.tags(), request.deadline())));
    }

    public NoteResponse update(Long id, CreateNoteRequest req) {
        Note existing = findOrThrow(id);
        LocalDateTime upd = LocalDateTime.now();
        existing.setTitle(req.title());
        existing.setText(req.text());
        existing.setPriority(req.priority());
        existing.setDeadline(req.deadline());
        existing.setTags(req.tags());
        existing.setUpdatedAt(upd);
        return NoteResponse.from(repository.save(existing));
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new NoteNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Note findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }
}
