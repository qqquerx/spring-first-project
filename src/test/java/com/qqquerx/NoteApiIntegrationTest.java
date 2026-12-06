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

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "jwt.secret=K8hDDll0LDuKW2EBe3+vrYFmj6Nye6lLORweny8lL00=")
@AutoConfigureMockMvc
@Testcontainers
class NoteApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private MockMvc mockMvc;

    private static String unName() {
        return "user_" + UUID.randomUUID().toString().substring(0,8);
    }

    private String registerAndGetToken(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "username": "%s",
                          "password": "password1!"
                        }
                        """.formatted(username)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void createNoteWithCategory_thenGetById_returnsNoteWithCategory() throws Exception {
        String token = registerAndGetToken(unName());
        MvcResult catResult = mockMvc.perform(post("/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Тестовая"
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        Number categoryId = JsonPath.read(catResult.getResponse().getContentAsString(), "$.id");

        MvcResult noteResult = mockMvc.perform(post("/notes").header("Authorization", "Bearer " + token)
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

        mockMvc.perform(get("/notes/{id}", noteId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Магазин"))
                .andExpect(jsonPath("$.category.name").value("Тестовая"));
    }

    @Test
    void deleteCategory_whenCategoryHasNotes_notesRemainWithoutCategory() throws Exception {
        String token = registerAndGetToken(unName());
        MvcResult catResult = mockMvc.perform(post("/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Тестируемая"
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        Number categoryId = JsonPath.read(catResult.getResponse().getContentAsString(), "$.id");

        MvcResult noteResult = mockMvc.perform(post("/notes").header("Authorization", "Bearer " + token)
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

        mockMvc.perform(delete("/categories/{id}", categoryId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/notes/{id}", noteId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Супермаркет"))
                .andExpect(jsonPath("$.category").isEmpty());

        mockMvc.perform(get("/categories/{id}", categoryId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Категория с id " + categoryId + " не найдена"));
    }

    @Test
    void login_whenCredentialsValid_returnsToken() throws Exception {
        String name = unName();
        registerAndGetToken(name);
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "username": "%s",
                          "password": "password1!"
                        }
                        """.formatted(name)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String loginToken = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        mockMvc.perform(get("/notes").header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isOk());
    }

    @Test
    void register_whenUsernameTaken_returns409() throws Exception {
        String name = unName();
        registerAndGetToken(name);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "username": "%s",
                          "password": "password1!"
                        }
                        """.formatted(name)))
                .andExpect(status().isConflict());
    }

    @Test
    void login_whenPasswordWrong_returns401() throws Exception {
        String name = unName();
        registerAndGetToken(name);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "username": "%s",
                          "password": "wrongPassword67!"
                        }
                        """.formatted(name)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getById_whenNoteBelongsToAnotherUser_returns404() throws Exception {
        String ownerToken = registerAndGetToken(unName());
        String otherToken = registerAndGetToken(unName());
        MvcResult noteResult = mockMvc.perform(post("/notes").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "title": "Магазин",
                              "text": "Купить протеин",
                              "priority": 1
                            }
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        Number noteId = JsonPath.read(noteResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/notes/{id}", noteId).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/notes/{id}", noteId).header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());
    }

    @Test
    void getAll_whenOtherUserHasNotes_returnsOnlyOwn() throws Exception {
        String ownerToken = registerAndGetToken(unName());
        String otherToken = registerAndGetToken(unName());
        mockMvc.perform(post("/notes").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "title": "Магазин",
                              "text": "Купить шоколадку",
                              "priority": 1
                            }
                            """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/notes").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "title": "Ларек",
                              "text": "Купить сосиску в тесте",
                              "priority": 1
                            }
                            """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/notes").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/notes").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
