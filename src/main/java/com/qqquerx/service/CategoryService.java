package com.qqquerx.service;


import com.qqquerx.dto.CategoryResponse;
import com.qqquerx.exception.CategoryAlreadyExistsException;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Category;
import com.qqquerx.dto.CreateCategoryRequest;
import com.qqquerx.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<CategoryResponse> getAll() {
        return repository.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse getById(Long id) {
        return CategoryResponse.from(findOrThrow(id));
    }

    @Transactional
    public void delete(Long id) {
        Category cat = findOrThrow(id);
        cat.getNotes().forEach(n -> n.setCategory(null));
        repository.delete(cat);
    }

    @Transactional
    public CategoryResponse update(Long id, CreateCategoryRequest req) {
        Category cat = findOrThrow(id);
        if (repository.existsByNameAndIdNot(req.name(), id)) {
            throw new CategoryAlreadyExistsException(req.name());
        }
        cat.setName(req.name());
        return CategoryResponse.from(cat);
    }

    @Transactional
    public CategoryResponse create(CreateCategoryRequest req) {
        if (repository.existsByName(req.name())) {
            throw new CategoryAlreadyExistsException(req.name());
        }
        return CategoryResponse.from(repository.save(Category.createCategory(req.name())));
    }

    private Category findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }
}
