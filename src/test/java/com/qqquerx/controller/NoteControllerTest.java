package com.qqquerx.controller;

import com.qqquerx.dto.CreateNoteRequest;
import com.qqquerx.dto.NoteResponse;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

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
    void put_whenRequestValid_returns20
}