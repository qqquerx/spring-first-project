package com.qqquerx;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class NoteApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createNoteWithCategory_thenGetById_returnsNoteWithCategory() throws Exception {
        MvcResult catResult = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Тестовая"
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        Number categoryId = JsonPath.read(catResult.getResponse().getContentAsString(), "$.id");

        MvcResult noteResult = mockMvc.perform(post("/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "title": "Магазин",
                              "text": "Купить протеин",
                              "priority": 1,
                              "categoryId": %d
                            }
                            """.formatted(categoryId.longValue())))
                .andExpect(status().isCreated())
                .andReturn();
        Number noteId = JsonPath.read(noteResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/notes/{id}", noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Магазин"))
                .andExpect(jsonPath("$.category.name").value("Тестовая"));
    }

    @Test
    void deleteCategory_whenCategoryHasNotes_notesRemainWithoutCategory() throws Exception {
        MvcResult catResult = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Тестируемая"
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        Number categoryId = JsonPath.read(catResult.getResponse().getContentAsString(), "$.id");

        MvcResult noteResult = mockMvc.perform(post("/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "title": "Супермаркет",
                              "text": "Купить фреш",
                              "priority": 5,
                              "categoryId": %d
                            }
                            """.formatted(categoryId.longValue())))
                .andExpect(status().isCreated())
                .andReturn();
        Number noteId = JsonPath.read(noteResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(delete("/categories/{id}", categoryId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/notes/{id}", noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Супермаркет"))
                .andExpect(jsonPath("$.category").isEmpty());

        mockMvc.perform(get("/categories/{id}", categoryId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Категория с id " + categoryId + " не найдена"));
    }
}
