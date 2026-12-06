package com.qqquerx.service;

import com.qqquerx.dto.CategoryResponse;
import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import com.qqquerx.model.User;
import com.qqquerx.model.Role;
import com.qqquerx.repository.CategoryRepository;
import com.qqquerx.repository.NoteRepository;
import com.qqquerx.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class})
class NoteServiceTest {
    private static final Long OWNER_ID = 1L;

    @Mock
    private NoteRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository catRepository;

    @InjectMocks
    private NoteService service;

    @Test
    void getById_whenNoteExists_returnsNote() {
        // Подготовка(Arrange)
        Note note = Note.createNote("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null, null);
        note.setId(1L);
        note.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(repository.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(note));
        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), LocalDateTime.of(2026, 1, 1, 12, 0), null);

        // Сам тест(Act)
        NoteResponse result = service.getById(1L, OWNER_ID);

        //Проверка результата(Assert)
        assertEquals(expected, result);
    }

    @Test
    void getById_whenNoteNotExists_throwsNoteNotFoundException() {
        //Arrange
        when(repository.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.empty());

        //Act + Assert
        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.getById(1L, OWNER_ID));
        assertEquals("Заметка с id 1 не найдена", ex.getMessage());
    }

    @Test
    void deleteById_whenNoteExists_deletesNote() {
        //Arrange
        when(repository.existsByIdAndOwnerId(1L, OWNER_ID)).thenReturn(true);

        //Act
        service.deleteById(1L, OWNER_ID);

        //Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_whenNoteNotExists_throwsNoteNotFoundException() {
        //Arrange
        when(repository.existsByIdAndOwnerId(1L, OWNER_ID)).thenReturn(false);

        //Act + Assert
        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.deleteById(1L, OWNER_ID));
        assertEquals("Заметка с id 1 не найдена", ex.getMessage());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void getAll_whenNotesExist_returnsNotes() {
        Note note1 = Note.createNote("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null, null);
        note1.setId(1L);
        Note note2 = Note.createNote("Работа", "Сделать JUnit тесты", 3, List.of("программирование"), LocalDate.of(2026, 12, 12), null, null);
        note2.setId(2L);
        List<Note> notes = List.of(note1, note2);
        when(repository.findAllByOwnerId(OWNER_ID)).thenReturn(notes);
        NoteResponse expected1 = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), note1.getCreatedAt(), null);
        NoteResponse expected2 = new NoteResponse(2L, "Работа", "Сделать JUnit тесты", 3, List.of("программирование"), LocalDate.of(2026, 12, 12), note2.getCreatedAt(), null);
        List<NoteResponse> expected = List.of(expected1, expected2);

        List<NoteResponse> result = service.getAll(OWNER_ID);

        assertEquals(expected, result);
    }

    @Test
    void getAll_whenNotesNotExist_returnsEmpty() {
        List<Note> notes = new ArrayList<>();
        when(repository.findAllByOwnerId(OWNER_ID)).thenReturn(notes);
        List<NoteResponse> expected = new ArrayList<>();

        List<NoteResponse> result = service.getAll(OWNER_ID);

        assertEquals(expected, result);
    }

    @Test
    void create_whenCategoryNull_returnsNewNote() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null);
        User owner = User.createUser("vasya", "hash", Role.USER);
        when(userRepository.getReferenceById(OWNER_ID)).thenReturn(owner);
        when(repository.save(any())).thenAnswer(invocation -> {
            Note saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        NoteResponse result = service.create(request, OWNER_ID);

        ArgumentCaptor<Note> captor = ArgumentCaptor.forClass(Note.class);
        verify(repository).save(captor.capture());
        Note resultNote = captor.getValue();
        assertEquals(owner, resultNote.getOwner());
        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), result.createdAt(), null);
        assertEquals(expected, result);
        verifyNoInteractions(catRepository);
    }

    @Test
    void create_whenCategoryExists_returnsNewNote() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), 1L);
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        User owner = User.createUser("vasya", "hash", Role.USER);
        when(userRepository.getReferenceById(OWNER_ID)).thenReturn(owner);
        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(repository.save(any())).thenAnswer(invocation -> {
            Note saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        NoteResponse result = service.create(request, OWNER_ID);

        ArgumentCaptor<Note> captor = ArgumentCaptor.forClass(Note.class);
        verify(repository).save(captor.capture());
        Note resultNote = captor.getValue();
        assertEquals(owner, resultNote.getOwner());
        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), result.createdAt(), new CategoryResponse(1L, "Личное"));
        assertEquals(expected, result);
    }

    @Test
    void create_whenCategoryNotExists_throwsCategoryNotFoundException() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), 1L);
        when(catRepository.findById(1L)).thenReturn(Optional.empty());

        CategoryNotFoundException ex = assertThrows(CategoryNotFoundException.class, () -> service.create(request, OWNER_ID));
        assertEquals("Категория с id 1 не найдена", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void update_whenNoteExistsAndCategoryExists_returnsNoteChanged() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), 1L);
        Note note = Note.createNote("Работа", "Сделать JUnit тесты", 3, List.of("программирование"), LocalDate.of(2026, 12, 12), null, null);
        note.setId(1L);
        Category cat = Category.createCategory("Личное");
        cat.setId(1L);
        when(repository.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(note));
        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(repository.save(any())).thenAnswer(invocation -> {
            Note saved = invocation.getArgument(0);
            saved.setId(note.getId());
            return saved;
        });

        NoteResponse result = service.update(1L, request, OWNER_ID);

        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), result.createdAt(), new CategoryResponse(1L, "Личное"));
        assertEquals(expected, result);
    }

    @Test
    void update_whenNoteExistsAndCategoryNull_returnsNoteChanged() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null);
        Note note = Note.createNote("Работа", "Сделать JUnit тесты", 3, List.of("программирование"), LocalDate.of(2026, 12, 12), null, null);
        note.setId(1L);
        when(repository.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(note));
        when(repository.save(any())).thenAnswer(invocation -> {
            Note saved = invocation.getArgument(0);
            saved.setId(note.getId());
            return saved;
        });

        NoteResponse result = service.update(1L, request, OWNER_ID);

        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), result.createdAt(), null);
        assertEquals(expected, result);
    }

    @Test
    void update_whenNoteExistsAndCategoryNotExists_throwsCategoryNotFoundException() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), 1L);
        Note note = Note.createNote("Работа", "Сделать JUnit тесты", 3, List.of("программирование"), LocalDate.of(2026, 12, 12), null, null);
        note.setId(1L);
        when(repository.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(note));
        when(catRepository.findById(1L)).thenReturn(Optional.empty());

        CategoryNotFoundException ex = assertThrows(CategoryNotFoundException.class, () -> service.update(1L, request, OWNER_ID));
        assertEquals("Категория с id 1 не найдена", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void update_whenNoteNotExists_throwsNoteNotFoundException() {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null);
        when(repository.findByIdAndOwnerId(2L, OWNER_ID)).thenReturn(Optional.empty());

        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.update(2L, request, OWNER_ID));
        assertEquals("Заметка с id 2 не найдена", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void getById_whenNoteBelongsToAnotherUser_throwsNoteNotFoundException() {
        when(repository.findByIdAndOwnerId(1L, 2L)).thenReturn(Optional.empty());

        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.getById(1L, 2L));
        assertEquals("Заметка с id 1 не найдена", ex.getMessage());
    }
}