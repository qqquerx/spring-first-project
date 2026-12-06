package com.qqquerx.controller;

import com.qqquerx.config.SecurityConfig;
import com.qqquerx.dto.CategoryResponse;
import com.qqquerx.dto.CreateCategoryRequest;
import com.qqquerx.exception.CategoryAlreadyExistsException;
import com.qqquerx.exception.CategoryNotFoundException;
import com.qqquerx.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CategoryController.class, properties = "jwt.secret=K8hDDll0LDuKW2EBe3+vrYFmj6Nye6lLORweny8lL00=")
@Import(SecurityConfig.class)
class CategoryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService service;

    private static RequestPostProcessor user() {
        return SecurityMockMvcRequestPostProcessors.jwt().jwt(builder -> builder.subject("1"));
    }

    @Test
    void getAll_whenCategoriesExist_returns200AndJson() throws Exception {
        List<CategoryResponse> responses = List.of(new CategoryResponse(1L, "Личное"), new CategoryResponse(2L, "Работа"));
        when(service.getAll()).thenReturn(responses);

        mockMvc.perform(get("/categories").with(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Личное"))
                .andExpect(jsonPath("$[1].name").value("Работа"));
    }

    @Test
    void getById_whenCategoryExists_returns200AndJson() throws Exception {
        when(service.getById(1L)).thenReturn(new CategoryResponse(1L, "Личное"));

        mockMvc.perform(get("/categories/1").with(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Личное"));
    }

    @Test
    void getById_whenCategoryNotExists_returns404() throws Exception {
        when(service.getById(1L)).thenThrow(new CategoryNotFoundException(1L));

        mockMvc.perform(get("/categories/1").with(user()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Категория с id 1 не найдена"));
    }

    @Test
    void add_whenRequestValid_returns201AndLocation() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest("Личное");
        when(service.create(request)).thenReturn(new CategoryResponse(1L, "Личное"));

        mockMvc.perform(post("/categories").with(user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Личное"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/categories/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Личное"));
    }

    @Test
    void add_whenRequestNotValid_returns400() throws Exception {
        mockMvc.perform(post("/categories").with(user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Название обязательно"));
        verify(service, never()).create(any());
    }

    @Test
    void add_whenNameAlreadyExists_returns409() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest("Личное");
        when(service.create(request)).thenThrow(new CategoryAlreadyExistsException("Личное"));

        mockMvc.perform(post("/categories").with(user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Личное"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Категория с именем - Личное уже существует"));
    }

    @Test
    void put_whenRequestValid_returns200AndJson() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest("Публичное");
        when(service.update(1L, request)).thenReturn(new CategoryResponse(1L, "Публичное"));

        mockMvc.perform(put("/categories/1").with(user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Публичное"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Публичное"));
    }

    @Test
    void put_whenRequestNotValid_returns400() throws Exception {
        mockMvc.perform(put("/categories/1").with(user())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Название обязательно"));
        verify(service, never()).update(anyLong(), any());
    }

    @Test
    void delete_whenCategoryExists_returns204() throws Exception {
        mockMvc.perform(delete("/categories/1").with(user()))
                .andExpect(status().isNoContent());
        verify(service).delete(1L);
    }
}
