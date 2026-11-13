package com.qqquerx.controller;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
import com.qqquerx.exception.NoteNotFoundException;
import com.qqquerx.service.NoteService;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;

@WebMvcTest(NoteController.class)
class NoteControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService service;

    @Test
    void getById_whenNoteExists_returns200AndJson() throws Exception {
        NoteResponse response = new NoteResponse(1L, "Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null, null);
        when(service.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/notes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Магазин"))
                .andExpect(jsonPath("$.priority").value(1))
                .andExpect(jsonPath("$.deadline").value("2027-07-07"));
    }

    @Test
    void getAll_whenNotesExist_returns200AndJson() throws Exception {
        NoteResponse response1 = new NoteResponse(1L, "Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null, null);
        NoteResponse response2 = new NoteResponse(2L, "Школа", "Записаться на кружок", 3, null, LocalDate.of(2028, 7, 1), null, null);
        List<NoteResponse> responses = List.of(response1, response2);
        when(service.getAll()).thenReturn(responses);

        mockMvc.perform(get("/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Магазин"))
                .andExpect(jsonPath("$[0].priority").value(1))
                .andExpect(jsonPath("$[0].deadline").value("2027-07-07"))
                .andExpect(jsonPath("$[1].title").value("Школа"))
                .andExpect(jsonPath("$[1].priority").value(3))
                .andExpect(jsonPath("$[1].deadline").value("2028-07-01"));
    }

    @Test
    void add_whenRequestValid_returns201AndJson() throws Exception {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null);
        NoteResponse response = new NoteResponse(1L, "Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null, null);
        when(service.create(request)).thenReturn(response);

        mockMvc.perform(post("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "Магазин",
                          "text": "Купить протеин",
                          "priority": 1,
                          "deadline": "2027-07-07"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Магазин"))
                .andExpect(jsonPath("$.priority").value(1))
                .andExpect(jsonPath("$.deadline").value("2027-07-07"));
    }

    @Test
    void add_whenRequestNotValid_returns400AndJson() throws Exception {
        mockMvc.perform(post("/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "text": "Купить протеин",
                          "priority": 1,
                          "deadline": "2027-07-07"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value( "Название обязательно"));
        verify(service, never()).create(any());
    }

    @Test
    void delete_whenNoteExists_returns204() throws Exception {
        mockMvc.perform(delete("/notes/1"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(1L);
    }

    @Test
    void delete_whenNoteNotExists_returns404() throws Exception {
        doThrow(new NoteNotFoundException(1L)).when(service).deleteById(1L);

        mockMvc.perform(delete("/notes/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Заметка с id 1 не найдена"));
    }

    @Test
    void put_whenRequestValid_returns200AndJson() throws Exception {
        CreateNoteRequest request = new CreateNoteRequest("Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null);
        NoteResponse response = new NoteResponse(1L, "Магазин", "Купить протеин", 1, null, LocalDate.of(2027, 7, 7), null, null);
        when(service.update(1L, request)).thenReturn(response);

        mockMvc.perform(put("/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "title": "Магазин",
                          "text": "Купить протеин",
                          "priority": 1,
                          "deadline": "2027-07-07"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Магазин"))
                .andExpect(jsonPath("$.priority").value(1))
                .andExpect(jsonPath("$.deadline").value("2027-07-07"));
    }

    @Test
    void put_whenRequestNotValid_returns400AndJson() throws Exception {
        mockMvc.perform(put("/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "title": "Магазин",
                          "priority": 1,
                          "deadline": "2027-07-07"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.text").value( "Заметка обязательна"));
        verify(service, never()).update(anyLong(), any());
    }

    @Test
    void unknownPath_returns404() throws Exception {
        mockMvc.perform(get("/blabla"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("некорректный адрес"));
    }

    @Test
    void getById_whenNoteNotExists_returns404() throws Exception {
        when(service.getById(1L)).thenThrow(new NoteNotFoundException(1L));

        mockMvc.perform(get("/notes/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Заметка с id 1 не найдена"));
    }

    @Test
    void badRequest_returns400() throws Exception {
        mockMvc.perform(put("/notes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "title": "Магазин",
                          "text": "Купить протеин",
                          "priority" 1,
                          "deadline": "2027-07-07"
                        
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("некорректный JSON"));
    }

    @Test
    void getById_whenIdNotNumber_returns400() throws Exception {
        mockMvc.perform(get("/notes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("некорректный тип параметра"));
    }

    @Test
    void getById_whenIdNotPositive_returns400() throws Exception {
        mockMvc.perform(get("/notes/0"))
                .andExpect(status().isBadRequest());
        verify(service, never()).getById(any());
    }

    @Test
    void request_whenMethodNotAllowed_returns405() throws Exception {
        mockMvc.perform(put("/notes"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("метод не поддерживается"));
    }

    @Test
    void request_whenUnexpectedError_returns500() throws Exception {
        when(service.getById(1L)).thenThrow(new RuntimeException("что-то сломалось"));

        mockMvc.perform(get("/notes/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("непредвиденная ошибка"));
    }
}
