package com.qqquerx.repository;

import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class NoteRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private NoteRepository repository;

    @Autowired
    private CategoryRepository catRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    void findAll_whenNotesHaveCategories_loadsCategoriesEagerly() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Category cat2 = em.persistAndFlush(Category.createCategory("Test"));
        em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1));
        em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), cat2));
        em.clear();

        List<Note> notes = repository.findAll();

        assertEquals(2, notes.size());
        assertTrue(Hibernate.isInitialized(notes.get(0).getCategory()));
        assertTrue(Hibernate.isInitialized(notes.get(1).getCategory()));
    }

    @Test
    void findAll_whenNotesNotHaveCategories_returnsNotesWithNullCategory() {
        em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null));
        em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), null));
        em.clear();

        List<Note> notes = repository.findAll();

        assertEquals(2, notes.size());
        assertNull(notes.get(0).getCategory());
        assertNull(notes.get(1).getCategory());
    }

    @Test
    void findById_whenNoteHasCategory_returnsNoteWithCategory() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Note saved = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1));
        em.clear();

        Note note = repository.findById(saved.getId()).orElseThrow();

        assertTrue(Hibernate.isInitialized(note.getCategory()));
    }

    @Test
    void findById_whenNoteNotHasCategory_returnsNoteWithNullCategory() {
        Note saved = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null));
        em.clear();

        Note note = repository.findById(saved.getId()).orElseThrow();

        assertNull(note.getCategory());
    }

    @Test
    void deleteById_whenCategoryHasNotes_setsNotesCategoryToNull() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Note note1 = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1));
        Note note2 = em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), cat1));
        em.clear();

        catRepository.deleteById(cat1.getId());
        em.flush();
        em.clear();

        note1 = em.find(Note.class, note1.getId());
        note2 = em.find(Note.class, note2.getId());
        assertNull(note1.getCategory());
        assertNull(note2.getCategory());
    }
}