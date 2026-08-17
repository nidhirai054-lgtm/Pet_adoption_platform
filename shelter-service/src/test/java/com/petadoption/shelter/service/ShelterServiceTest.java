package com.petadoption.shelter.service;

import com.petadoption.shelter.dto.ShelterDto;
import com.petadoption.shelter.exception.ResourceNotFoundException;
import com.petadoption.shelter.model.Shelter;
import com.petadoption.shelter.repository.ShelterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShelterServiceTest {

    @Mock private ShelterRepository shelterRepository;
    @InjectMocks private ShelterService shelterService;

    private Shelter buildShelter() {
        return Shelter.builder().id(1L).name("Happy Paws").address("123 Main St")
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
    void create_success() {
        when(shelterRepository.save(any())).thenReturn(buildShelter());
        ShelterDto.Response response = shelterService.create(buildRequest());
        assertEquals("Happy Paws", response.getName());
    }

    @Test
    void getById_success() {
        when(shelterRepository.findById(1L)).thenReturn(Optional.of(buildShelter()));
        ShelterDto.Response response = shelterService.getById(1L);
        assertEquals(1L, response.getId());
    }

    @Test
    void getById_notFound_throws() {
        when(shelterRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> shelterService.getById(99L));
    }

    @Test
    void getAll_success() {
        when(shelterRepository.findAll()).thenReturn(List.of(buildShelter()));
        assertEquals(1, shelterService.getAll().size());
    }

    @Test
    void update_success() {
        when(shelterRepository.findById(1L)).thenReturn(Optional.of(buildShelter()));
        when(shelterRepository.save(any())).thenReturn(buildShelter());
        ShelterDto.Response response = shelterService.update(1L, buildRequest());
        assertEquals("Happy Paws", response.getName());
    }

    @Test
    void delete_success() {
        when(shelterRepository.findById(1L)).thenReturn(Optional.of(buildShelter()));
        shelterService.delete(1L);
        verify(shelterRepository, times(1)).delete(any());
    }
}
