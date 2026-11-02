package com.qqquerx.service;

import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.model.Note;
import com.qqquerx.repository.CategoryRepository;
import com.qqquerx.repository.NoteRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
class NoteServiceTest {

    @Mock
    private NoteRepository repository;

    @Mock
    private CategoryRepository catRepository;

    @InjectMocks
    private NoteService service;

    @Test
    void getById_whenNoteExists_returnsNote() {
        // Подготовка(Arrange)
        Note note = Note.createNote("Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), null);
        note.setId(1L);
        note.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        when(repository.findById(1L)).thenReturn(Optional.of(note));
        NoteResponse expected = new NoteResponse(1L, "Магазин", "Купить протеин", 1, List.of("срочно"), LocalDate.of(2027, 7, 7), LocalDateTime.of(2026, 1, 1, 12, 0), null);

        // Сам тест(Act)
        NoteResponse result = service.getById(1L);

        //Проверка результата(Assert)
        assertEquals(expected, result);
    }

    @Test
    void getById_whenNoteNotExists_throwsNoteNotFoundException() {
        //Arrange
        when(repository.findById(1L)).thenReturn(Optional.empty());

        //Act + Assert
        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.getById(1L));
        assertEquals("Заметка с id 1 не найдена", ex.getMessage());
    }

    @Test
    void deleteById_whenNoteExists_deletesNote() {
        //Arrange
        when(repository.existsById(1L)).thenReturn(true);

        //Act
        service.deleteById(1L);

        //Assert
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_whenNoteNotExists_throwsNoteNotFoundException() {
        //Arrange
        when(repository.existsById(1L)).thenReturn(false);

        //Act + Assert
        NoteNotFoundException ex = assertThrows(NoteNotFoundException.class, () -> service.deleteById(1L));
        assertEquals("Заметка с id 1 не найдена", ex.getMessage());
        verify(repository, never()).deleteById(any());
    }
}