package com.petadoption.shelter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petadoption.shelter.dto.ShelterDto;
import com.petadoption.shelter.model.Shelter;
import com.petadoption.shelter.service.ShelterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShelterController.class)
class ShelterControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ShelterService shelterService;

    private ShelterDto.Response buildResponse() {
        return ShelterDto.Response.builder().id(1L).name("Happy Paws").address("123 Main St")
                .city("New York").phone("9876543210").email("shelter@happypaws.com")
                .status(Shelter.ShelterStatus.ACTIVE).build();
    }

    private ShelterDto.Request buildRequest() {
        ShelterDto.Request req = new ShelterDto.Request();
        req.setName("Happy Paws"); req.setAddress("123 Main St");
        req.setCity("New York"); req.setPhone("9876543210");
        req.setEmail("shelter@happypaws.com");
        return req;
    }

    @Test
    void create_returns201() throws Exception {
        when(shelterService.create(any())).thenReturn(buildResponse());
        mockMvc.perform(post("/api/shelters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Happy Paws"));
    }

    @Test
    void getById_returns200() throws Exception {
        when(shelterService.getById(1L)).thenReturn(buildResponse());
        mockMvc.perform(get("/api/shelters/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getAll_returns200() throws Exception {
        when(shelterService.getAll()).thenReturn(List.of(buildResponse()));
        mockMvc.perform(get("/api/shelters"))
                .andExpect(status().isOk());
    }

    @Test
    void update_returns200() throws Exception {
        when(shelterService.update(eq(1L), any())).thenReturn(buildResponse());
        mockMvc.perform(put("/api/shelters/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Happy Paws"));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/shelters/1"))
                .andExpect(status().isNoContent());
    }
}
