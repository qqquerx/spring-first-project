package com.qqquerx.service;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import com.qqquerx.model.User;
import com.qqquerx.repository.CategoryRepository;
import com.qqquerx.repository.NoteRepository;
import com.qqquerx.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class NoteService {
    private final NoteRepository repository;
    private final CategoryRepository catRepository;
    private final UserRepository userRepository;

    public NoteService(NoteRepository repository, CategoryRepository catRepository, UserRepository userRepository) {
        this.repository = repository;
        this.catRepository = catRepository;
        this.userRepository = userRepository;
    }

    public List<NoteResponse> getAll(Long ownerId) {
        return repository.findAllByOwnerId(ownerId).stream()
                .map(NoteResponse::from)
                .toList();
    }

    public NoteResponse getById(Long id, Long ownerId) {
        return NoteResponse.from(findOrThrow(id, ownerId));
    }

    @Transactional
    public NoteResponse create(CreateNoteRequest request, Long ownerId) {
        User owner = userRepository.getReferenceById(ownerId);
        return NoteResponse.from(repository.save(Note.createNote(request.title(), request.text(), request.priority(), request.tags(), request.deadline(), findOrThrowCat(request.categoryId()), owner)));
    }

    @Transactional
    public NoteResponse update(Long id, CreateNoteRequest req, Long ownerId) {
        Note existing = findOrThrow(id, ownerId);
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
    public void deleteById(Long id, Long ownerId) {
        if (!repository.existsByIdAndOwnerId(id, ownerId)) {
            throw new NoteNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Note findOrThrow(Long id, Long ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId).orElseThrow(() -> new NoteNotFoundException(id));
    }

    private Category findOrThrowCat(Long id) {
        if (id == null) {
            return null;
        }
        return catRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }


}
