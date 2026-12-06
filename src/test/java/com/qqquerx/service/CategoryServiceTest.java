package com.qqquerx.service;

import com.qqquerx.dto.CategoryResponse;
import com.qqquerx.dto.CreateCategoryRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.CategoryAlreadyExistsException;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import com.qqquerx.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
class CategoryServiceTest {
    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryService service;

    @Test
    void getAll_whenCategoriesExist_returnsCategories() {
        Category cat1 = Category.createCategory("Личное");
        cat1.setId(1L);
        Category cat2 = Category.createCategory("Подарки");
        cat2.setId(2L);
        List<Category> categories = List.of(cat1, cat2);
        when(repository.findAll()).thenReturn(categories);
        CategoryResponse expected1 = new CategoryResponse(1L, "Личное");
        CategoryResponse expected2 = new CategoryResponse(2L, "Подарки");
        List<CategoryResponse> expected = List.of(expected1, expected2);

        List<CategoryResponse> result = service.getAll();

        assertEquals(expected, result);
    }

    @Test
    void getAll_whenCategoriesNotExist_returnsEmpty() {
        List<Category> categories = new ArrayList<>();
        when(repository.findAll()).thenReturn(categories);
        List<CategoryResponse> expected = new ArrayList<>();

        List<CategoryResponse> result = service.getAll();

        assertEquals(expected, result);
    }

    @Test
    void getById_whenCategoryExists_returnsCategory() {
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(cat));
        CategoryResponse expected = new CategoryResponse(1L, "Личное");

        CategoryResponse result = service.getById(1L);

        assertEquals(expected, result);
    }

    @Test
    void getById_whenCategoryNotExists_throwsCategoryNotFoundException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        CategoryNotFoundException ex = assertThrows(CategoryNotFoundException.class, () -> service.getById(1L));
        assertEquals("Категория с id 1 не найдена", ex.getMessage());
    }

    @Test
    void delete_whenCategoryExists_deletesCategoryAndUnlinksNotes() {
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(cat));
        Note note = Note.createNote("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), cat, null);
        note.setId(1L);
        cat.getNotes().add(note);

        service.delete(1L);

        verify(repository).delete(cat);
        assertNull(note.getCategory());
    }

    @Test
    void delete_whenCategoryNotExists_throwsCategoryNotFoundException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        CategoryNotFoundException ex = assertThrows(CategoryNotFoundException.class, () -> service.delete(1L));
        assertEquals("Категория с id 1 не найдена", ex.getMessage());
        verify(repository, never()).delete(any());
    }

    @Test
    void update_whenCategoryExistsAndNameIsUnique_returnsUpdatedCategory() {
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        CreateCategoryRequest req = new CreateCategoryRequest("Публичное");
        when(repository.findById(1L)).thenReturn(Optional.of(cat));
        when(repository.existsByNameAndIdNot(req.name(), cat.getId())).thenReturn(false);
        CategoryResponse expected = new CategoryResponse(1L, "Публичное");

        CategoryResponse result = service.update(cat.getId(), req);

        assertEquals(expected, result);
    }

    @Test
    void update_whenCategoryExistsAndNameAlreadyTaken_throwsCategoryAlreadyExistsException() {
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        CreateCategoryRequest req = new CreateCategoryRequest("Публичное");
        when(repository.findById(1L)).thenReturn(Optional.of(cat));
        when(repository.existsByNameAndIdNot(req.name(), cat.getId())).thenReturn(true);

        CategoryAlreadyExistsException ex = assertThrows(CategoryAlreadyExistsException.class, () -> service.update(cat.getId(), req));
        assertEquals("Категория с именем - Публичное уже существует", ex.getMessage());
        assertEquals("Личное", cat.getName());
    }

    @Test
    void update_whenCategoryNotExists_throwsCategoryNotFoundException() {
        CreateCategoryRequest req = new CreateCategoryRequest("Публичное");
        when(repository.findById(2L)).thenReturn(Optional.empty());

        CategoryNotFoundException ex = assertThrows(CategoryNotFoundException.class, () -> service.update(2L, req));
        assertEquals("Категория с id 2 не найдена", ex.getMessage());
    }

    @Test
    void create_whenNameIsUnique_returnsNewCategory() {
        CreateCategoryRequest req = new CreateCategoryRequest("Личное");
        when(repository.existsByName(req.name())).thenReturn(false);
        when(repository.save(any())).thenAnswer(invocation -> {
            Category saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        CategoryResponse expected = new CategoryResponse(1L, "Личное");

        CategoryResponse result = service.create(req);

        assertEquals(expected, result);
    }

    @Test
    void create_whenNameAlreadyExists_throwsCategoryAlreadyExistsException() {
        CreateCategoryRequest req = new CreateCategoryRequest("Публичное");
        when(repository.existsByName(req.name())).thenReturn(true);

        CategoryAlreadyExistsException ex = assertThrows(CategoryAlreadyExistsException.class, () -> service.create(req));
        assertEquals("Категория с именем - Публичное уже существует", ex.getMessage());
        verify(repository, never()).save(any());
    }
}