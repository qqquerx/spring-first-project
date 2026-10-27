package com.qqquerx.service;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import com.qqquerx.repository.CategoryRepository;
import com.qqquerx.repository.NoteRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class NoteService {
    private final NoteRepository repository;
    private final CategoryRepository catRepository;

    public NoteService(NoteRepository repository, CategoryRepository catRepository) {
        this.repository = repository;
        this.catRepository = catRepository;
    }

    public List<NoteResponse> getAll() {
        return repository.findAll().stream()
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse getById(Long id) {
        return NoteResponse.from(findOrThrow(id));
    }

    @Transactional
    public NoteResponse create(CreateNoteRequest request) {
        return NoteResponse.from(repository.save(Note.createNote(request.title(), request.text(), request.priority(), request.tags(), request.deadline(), findOrThrowCat(request.categoryId()))));
    }

    @Transactional
    public NoteResponse update(Long id, CreateNoteRequest req) {
        Note existing = findOrThrow(id);
        LocalDateTime upd = LocalDateTime.now();
        existing.setTitle(req.title());
        existing.setText(req.text());
        existing.setPriority(req.priority());
        existing.setDeadline(req.deadline());
        existing.setTags(Objects.requireNonNullElseGet(req.tags(), ArrayList::new));
        existing.setUpdatedAt(upd);
        existing.setCategory(findOrThrowCat(req.categoryId()));
        return NoteResponse.from(repository.save(existing));
    }

    @Transactional
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new NoteNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Note findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }

    private Category findOrThrowCat(Long id) {
        if (id == null) {
            return null;
        }
        return catRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }


}
