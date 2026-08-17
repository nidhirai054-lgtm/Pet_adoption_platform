package com.petadoption.adoption.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petadoption.adoption.dto.AdoptionDto;
import com.petadoption.adoption.model.AdoptionRequest;
import com.petadoption.adoption.service.AdoptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdoptionController.class)
class AdoptionControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AdoptionService adoptionService;

    private AdoptionDto.Response buildResponse() {
        return AdoptionDto.Response.builder().id(1L).petId(1L).shelterId(1L)
                .adopterName("Jane").adopterEmail("jane@test.com")
                .status(AdoptionRequest.AdoptionStatus.PENDING).build();
    }

    @Test
    void create_returns201() throws Exception {
        AdoptionDto.Request req = new AdoptionDto.Request();
        req.setPetId(1L); req.setShelterId(1L); req.setAdopterName("Jane");
        req.setAdopterEmail("jane@test.com"); req.setAdopterPhone("1234567890");
        when(adoptionService.create(any())).thenReturn(buildResponse());
        mockMvc.perform(post("/api/adoptions").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void getById_returns200() throws Exception {
        when(adoptionService.getById(1L)).thenReturn(buildResponse());
        mockMvc.perform(get("/api/adoptions/1")).andExpect(status().isOk());
    }

    @Test
    void getAll_returns200() throws Exception {
        when(adoptionService.getAllAsync()).thenReturn(CompletableFuture.completedFuture(List.of(buildResponse())));
        mockMvc.perform(get("/api/adoptions")).andExpect(status().isOk());
    }

    @Test
    void getByShelterId_returns200() throws Exception {
        when(adoptionService.getByShelterId(1L)).thenReturn(List.of(buildResponse()));
        mockMvc.perform(get("/api/adoptions/shelter/1")).andExpect(status().isOk());
    }

    @Test
    void updateStatus_returns200() throws Exception {
        when(adoptionService.updateStatus(eq(1L), any())).thenReturn(buildResponse());
        mockMvc.perform(patch("/api/adoptions/1/status")
                        .param("status", "APPROVED"))
                .andExpect(status().isOk());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/adoptions/1")).andExpect(status().isNoContent());
    }
}
