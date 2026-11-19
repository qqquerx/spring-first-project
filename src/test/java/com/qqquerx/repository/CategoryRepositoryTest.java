package com.qqquerx.repository;

import com.qqquerx.model.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class CategoryRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private CategoryRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    void existsByName_whenNameExists_returnsTrue() {
        em.persistAndFlush(Category.createCategory("Тестовая"));//!!! не называть: Работа; Учёба; Личное; ->
        //т.к. уже существуют (миграции)

        boolean result = repository.existsByName("Тестовая");

        assertTrue(result);
    }

    @Test
    void existsByName_whenNameNotExists_returnsFalse() {
        boolean result = repository.existsByName("Тестовая");

        assertFalse(result);
    }

    @Test
    void existsByNameAndIdNot_whenNameExists_returnsTrue() {
        em.persistAndFlush(Category.createCategory("Тестовая"));
        Category cat = em.persistAndFlush(Category.createCategory("Квесты"));

        boolean result = repository.existsByNameAndIdNot("Тестовая", cat.getId());

        assertTrue(result);
    }

    @Test
    void existsByNameAndIdNot_whenNameExists_returnsFalse() {
        Category cat = em.persistAndFlush(Category.createCategory("Тестовая"));

        boolean result = repository.existsByNameAndIdNot("Тестовая", cat.getId());

        assertFalse(result);
    }

    @Test
    void saveCategory_whenNameAlreadyExists_throwsDataIntegrityViolationException() {
        em.persistAndFlush(Category.createCategory("Тестовая"));
        Category cat = Category.createCategory("Тестовая");

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveAndFlush(cat));
    }
}