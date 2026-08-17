package com.petadoption.pet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petadoption.pet.dto.PetDto;
import com.petadoption.pet.service.PetService;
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

@WebMvcTest(PetController.class)
class PetControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private PetService petService;

    private PetDto.Response buildResponse() {
        return PetDto.Response.builder().id(1L).name("Buddy").species("Dog").shelterId(1L).build();
    }

    @Test
    void create_returns201() throws Exception {
        PetDto.Request req = new PetDto.Request();
        req.setName("Buddy"); req.setSpecies("Dog"); req.setShelterId(1L);
        when(petService.create(any())).thenReturn(buildResponse());
        mockMvc.perform(post("/api/pets").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Buddy"));
    }

    @Test
    void getById_returns200() throws Exception {
        when(petService.getById(1L)).thenReturn(buildResponse());
        mockMvc.perform(get("/api/pets/1")).andExpect(status().isOk());
    }

    @Test
    void getAll_returns200() throws Exception {
        when(petService.getAllAsync()).thenReturn(CompletableFuture.completedFuture(List.of(buildResponse())));
        mockMvc.perform(get("/api/pets")).andExpect(status().isOk());
    }

    @Test
    void getByShelterId_returns200() throws Exception {
        when(petService.getByShelterId(1L)).thenReturn(List.of(buildResponse()));
        mockMvc.perform(get("/api/pets/shelter/1")).andExpect(status().isOk());
    }

    @Test
    void update_returns200() throws Exception {
        PetDto.Request req = new PetDto.Request();
        req.setName("Buddy"); req.setSpecies("Dog"); req.setShelterId(1L);
        when(petService.update(eq(1L), any())).thenReturn(buildResponse());
        mockMvc.perform(put("/api/pets/1").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/pets/1")).andExpect(status().isNoContent());
    }

    @Test
    void addHealthRecord_returns201() throws Exception {
        PetDto.HealthRecordDto dto = new PetDto.HealthRecordDto();
        dto.setDiagnosis("Flu");
        when(petService.addHealthRecord(eq(1L), any())).thenReturn(dto);
        mockMvc.perform(post("/api/pets/1/health-records").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void getHealthRecords_returns200() throws Exception {
        when(petService.getHealthRecords(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/pets/1/health-records")).andExpect(status().isOk());
    }

    @Test
    void addVaccination_returns201() throws Exception {
        PetDto.VaccinationDto dto = new PetDto.VaccinationDto();
        dto.setVaccineName("Rabies");
        when(petService.addVaccination(eq(1L), any())).thenReturn(dto);
        mockMvc.perform(post("/api/pets/1/vaccinations").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    @Test
    void getVaccinations_returns200() throws Exception {
        when(petService.getVaccinations(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/pets/1/vaccinations")).andExpect(status().isOk());
    }
}
