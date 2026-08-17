package com.petadoption.adoption.service;

import com.petadoption.adoption.config.NotificationClient;
import com.petadoption.adoption.config.PetClient;
import com.petadoption.adoption.config.ShelterClient;
import com.petadoption.adoption.dto.AdoptionDto;
import com.petadoption.adoption.exception.ResourceNotFoundException;
import com.petadoption.adoption.model.AdoptionRequest;
import com.petadoption.adoption.repository.AdoptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdoptionServiceTest {

    @Mock private AdoptionRepository adoptionRepository;
    @Mock private PetClient petClient;
    @Mock private ShelterClient shelterClient;
    @Mock private NotificationClient notificationClient;
    @InjectMocks private AdoptionService adoptionService;

    private AdoptionRequest buildAdoption() {
        return AdoptionRequest.builder()
                .id(1L).petId(1L).shelterId(1L)
                .adopterName("Jane").adopterEmail("jane@test.com").adopterPhone("1234567890")
                .status(AdoptionRequest.AdoptionStatus.PENDING).build();
    }

    private AdoptionDto.Request buildRequest() {
        AdoptionDto.Request req = new AdoptionDto.Request();
        req.setPetId(1L); req.setShelterId(1L);
        req.setAdopterName("Jane"); req.setAdopterEmail("jane@test.com");
        req.setAdopterPhone("1234567890");
        return req;
    }

    @Test
    void create_success() {
        when(petClient.getPetById(1L)).thenReturn(new Object());
        when(shelterClient.getShelterById(1L)).thenReturn(new Object());
        when(adoptionRepository.save(any())).thenReturn(buildAdoption());
        AdoptionDto.Response response = adoptionService.create(buildRequest());
        assertEquals("Jane", response.getAdopterName());
        assertEquals(AdoptionRequest.AdoptionStatus.PENDING, response.getStatus());
    }

    @Test
    void create_petNotFound_throws() {
        when(petClient.getPetById(99L)).thenThrow(new RuntimeException("not found"));
        AdoptionDto.Request req = buildRequest();
        req.setPetId(99L);
        assertThrows(ResourceNotFoundException.class, () -> adoptionService.create(req));
    }

    @Test
    void getById_success() {
        when(adoptionRepository.findById(1L)).thenReturn(Optional.of(buildAdoption()));
        AdoptionDto.Response response = adoptionService.getById(1L);
        assertEquals(1L, response.getId());
    }

    @Test
    void getById_notFound_throws() {
        when(adoptionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> adoptionService.getById(99L));
    }

    @Test
    void getAll_success() {
        when(adoptionRepository.findAll()).thenReturn(List.of(buildAdoption()));
        assertEquals(1, adoptionService.getAll().size());
    }

    @Test
    void updateStatus_approved() {
        AdoptionRequest adoption = buildAdoption();
        when(adoptionRepository.findById(1L)).thenReturn(Optional.of(adoption));
        when(adoptionRepository.save(any())).thenReturn(adoption);
        when(notificationClient.sendAdoptionStatusEmail(any())).thenReturn(Map.of("success", true));
        AdoptionDto.Response response = adoptionService.updateStatus(1L, AdoptionRequest.AdoptionStatus.APPROVED);
        assertNotNull(response);
    }

    @Test
    void updateStatus_rejected() {
        AdoptionRequest adoption = buildAdoption();
        when(adoptionRepository.findById(1L)).thenReturn(Optional.of(adoption));
        when(adoptionRepository.save(any())).thenReturn(adoption);
        when(notificationClient.sendAdoptionStatusEmail(any())).thenReturn(Map.of("success", true));
        AdoptionDto.Response response = adoptionService.updateStatus(1L, AdoptionRequest.AdoptionStatus.REJECTED);
        assertNotNull(response);
    }

    @Test
    void delete_success() {
        when(adoptionRepository.findById(1L)).thenReturn(Optional.of(buildAdoption()));
        adoptionService.delete(1L);
        verify(adoptionRepository, times(1)).delete(any());
    }

    @Test
    void delete_notFound_throws() {
        when(adoptionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> adoptionService.delete(99L));
    }

    @Test
    void getByShelterId_success() {
        when(adoptionRepository.findByShelterId(1L)).thenReturn(List.of(buildAdoption()));
        assertEquals(1, adoptionService.getByShelterId(1L).size());
    }
}
