package com.qqquerx.repository;

import com.qqquerx.model.Category;
import com.qqquerx.model.Note;
import com.qqquerx.model.Role;
import com.qqquerx.model.User;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Set;
import java.util.stream.Collectors;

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

    private User owner;

    @BeforeEach
    void setUp() {
        owner = em.persistAndFlush(User.createUser("vasya", "hash", Role.USER));
    }

    @Test
    void findAll_whenNotesHaveCategories_loadsCategoriesEagerly() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Category cat2 = em.persistAndFlush(Category.createCategory("Test"));
        Note note1 = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1, owner));
        Note note2 = em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), cat2, owner));
        em.clear();

        List<Note> notes = repository.findAllByOwnerId(owner.getId());

        assertEquals(2, notes.size());
        assertEquals(Set.of(note1.getId(), note2.getId()), notes.stream().map(Note::getId).collect(Collectors.toSet()));
        assertTrue(Hibernate.isInitialized(notes.get(0).getCategory()));
        assertTrue(Hibernate.isInitialized(notes.get(1).getCategory()));
    }

    @Test
    void findAll_whenNotesNotHaveCategories_returnsNotesWithNullCategory() {
        em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, owner));
        em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), null, owner));
        em.clear();

        List<Note> notes = repository.findAllByOwnerId(owner.getId());

        assertEquals(2, notes.size());
        assertEquals(Set.of("Магазин", "Супермаркет"), notes.stream().map(Note::getTitle).collect(Collectors.toSet()));
        assertNull(notes.get(0).getCategory());
        assertNull(notes.get(1).getCategory());
    }

    @Test
    void findById_whenNoteHasCategory_returnsNoteWithCategory() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Note saved = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1, owner));
        em.clear();

        Note note = repository.findByIdAndOwnerId(saved.getId(), owner.getId()).orElseThrow();

        assertEquals(saved.getId(), note.getId());
        assertTrue(Hibernate.isInitialized(note.getCategory()));
    }

    @Test
    void findById_whenNoteNotHasCategory_returnsNoteWithNullCategory() {
        Note saved = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, owner));
        em.clear();

        Note note = repository.findByIdAndOwnerId(saved.getId(), owner.getId()).orElseThrow();

        assertEquals(saved.getId(), note.getId());
        assertNull(note.getCategory());
    }

    @Test
    void deleteById_whenCategoryHasNotes_setsNotesCategoryToNull() {
        Category cat1 = em.persistAndFlush(Category.createCategory("Тестовая"));
        Note note1 = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), cat1, owner));
        Note note2 = em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), cat1, owner));
        em.clear();

        catRepository.deleteById(cat1.getId());
        em.flush();
        em.clear();

        note1 = em.find(Note.class, note1.getId());
        note2 = em.find(Note.class, note2.getId());
        assertNull(note1.getCategory());
        assertNull(note2.getCategory());
    }

    @Test
    void findAllByOwnerId_whenOtherUserHasNotes_returnsOnlyOwnerNotes() {
        User otherOwner = em.persistAndFlush(User.createUser("petya", "hash", Role.USER));
        em.persistAndFlush(Note.createNote("Магазин", "Купить молоко", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, otherOwner));
        Note note1 = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, owner));
        Note note2 = em.persistAndFlush(Note.createNote("Супермаркет", "Купить ванильную колу", 1, List.of("вкусно"), LocalDate.of(2027, 7, 7), null, owner));
        em.clear();

        List<Note> notes = repository.findAllByOwnerId(owner.getId());

        assertEquals(2, notes.size());
        assertEquals(Set.of(note1.getId(), note2.getId()), notes.stream().map(Note::getId).collect(Collectors.toSet()));
    }

    @Test
    void findByIdAndOwnerId_whenNoteBelongsToAnotherUser_returnsEmpty() {
        User otherOwner = em.persistAndFlush(User.createUser("petya", "hash", Role.USER));
        Note note = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, owner));
        em.clear();

        assertEquals(Optional.empty(), repository.findByIdAndOwnerId(note.getId(), otherOwner.getId()));
    }

    @Test
    void existsByIdAndOwnerId_whenOwnNote_returnsTrue() {
        Note note = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, owner));
        em.clear();

        assertTrue(repository.existsByIdAndOwnerId(note.getId(), owner.getId()));
    }

    @Test
    void existsByIdAndOwnerId_whenNoteBelongsToAnotherUser_returnsFalse() {
        User otherOwner = em.persistAndFlush(User.createUser("petya", "hash", Role.USER));
        Note note = em.persistAndFlush(Note.createNote("Магазин", "Купить протеин", 3, List.of("срочно"), LocalDate.of(2027, 7, 7), null, otherOwner));
        em.clear();

        assertFalse(repository.existsByIdAndOwnerId(note.getId(), owner.getId()));
    }
}