package com.petadoption.pet.service;

import com.petadoption.pet.dto.PetDto;
import com.petadoption.pet.exception.ResourceNotFoundException;
import com.petadoption.pet.model.HealthRecord;
import com.petadoption.pet.model.Pet;
import com.petadoption.pet.model.Vaccination;
import com.petadoption.pet.repository.HealthRecordRepository;
import com.petadoption.pet.repository.PetRepository;
import com.petadoption.pet.repository.VaccinationRepository;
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
class PetServiceTest {

    @Mock private PetRepository petRepository;
    @Mock private HealthRecordRepository healthRecordRepository;
    @Mock private VaccinationRepository vaccinationRepository;
    @InjectMocks private PetService petService;

    private Pet buildPet() {
        return Pet.builder().id(1L).name("Buddy").species("Dog").shelterId(1L)
                .status(Pet.PetStatus.AVAILABLE).build();
    }

    private PetDto.Request buildRequest() {
        PetDto.Request req = new PetDto.Request();
        req.setName("Buddy"); req.setSpecies("Dog"); req.setShelterId(1L);
        return req;
    }

    @Test
    void create_success() {
        when(petRepository.save(any())).thenReturn(buildPet());
        PetDto.Response response = petService.create(buildRequest());
        assertEquals("Buddy", response.getName());
    }

    @Test
    void getById_success() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(buildPet()));
        PetDto.Response response = petService.getById(1L);
        assertEquals(1L, response.getId());
    }

    @Test
    void getById_notFound_throws() {
        when(petRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> petService.getById(99L));
    }

    @Test
    void getAll_success() {
        when(petRepository.findAll()).thenReturn(List.of(buildPet()));
        assertEquals(1, petService.getAll().size());
    }

    @Test
    void update_success() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(buildPet()));
        when(petRepository.save(any())).thenReturn(buildPet());
        PetDto.Response response = petService.update(1L, buildRequest());
        assertEquals("Buddy", response.getName());
    }

    @Test
    void delete_success() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(buildPet()));
        petService.delete(1L);
        verify(petRepository, times(1)).delete(any());
    }

    @Test
    void addHealthRecord_success() {
        PetDto.HealthRecordDto dto = new PetDto.HealthRecordDto();
        dto.setDiagnosis("Flu");
        HealthRecord saved = HealthRecord.builder().id(1L).pet(buildPet()).diagnosis("Flu").build();
        when(petRepository.findById(1L)).thenReturn(Optional.of(buildPet()));
        when(healthRecordRepository.save(any())).thenReturn(saved);
        PetDto.HealthRecordDto result = petService.addHealthRecord(1L, dto);
        assertEquals("Flu", result.getDiagnosis());
    }

    @Test
    void getHealthRecords_success() {
        when(healthRecordRepository.findByPetId(1L)).thenReturn(
                List.of(HealthRecord.builder().id(1L).pet(buildPet()).diagnosis("Flu").build()));
        assertEquals(1, petService.getHealthRecords(1L).size());
    }

    @Test
    void getByShelterId_success() {
        when(petRepository.findByShelterId(1L)).thenReturn(List.of(buildPet()));
        assertEquals(1, petService.getByShelterId(1L).size());
    }

    @Test
    void addVaccination_success() {
        PetDto.VaccinationDto dto = new PetDto.VaccinationDto();
        dto.setVaccineName("Rabies");
        Vaccination saved = Vaccination.builder().id(1L).pet(buildPet()).vaccineName("Rabies").build();
        when(petRepository.findById(1L)).thenReturn(Optional.of(buildPet()));
        when(vaccinationRepository.save(any())).thenReturn(saved);
        PetDto.VaccinationDto result = petService.addVaccination(1L, dto);
        assertEquals("Rabies", result.getVaccineName());
    }

    @Test
    void getVaccinations_success() {
        when(vaccinationRepository.findByPetId(1L)).thenReturn(
                List.of(Vaccination.builder().id(1L).pet(buildPet()).vaccineName("Rabies").build()));
        assertEquals(1, petService.getVaccinations(1L).size());
    }

    @Test
    void update_notFound_throws() {
        when(petRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> petService.update(99L, buildRequest()));
    }

    @Test
    void delete_notFound_throws() {
        when(petRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> petService.delete(99L));
    }

    @Test
    void addHealthRecord_petNotFound_throws() {
        when(petRepository.findById(99L)).thenReturn(Optional.empty());
        PetDto.HealthRecordDto dto = new PetDto.HealthRecordDto();
        assertThrows(ResourceNotFoundException.class, () -> petService.addHealthRecord(99L, dto));
    }

    @Test
    void addVaccination_petNotFound_throws() {
        when(petRepository.findById(99L)).thenReturn(Optional.empty());
        PetDto.VaccinationDto dto = new PetDto.VaccinationDto();
        assertThrows(ResourceNotFoundException.class, () -> petService.addVaccination(99L, dto));
    }
}
