package com.petadoption.pet.service;

import com.petadoption.pet.dto.PetDto;
import com.petadoption.pet.exception.ResourceNotFoundException;
import com.petadoption.pet.model.HealthRecord;
import com.petadoption.pet.model.Pet;
import com.petadoption.pet.model.Vaccination;
import com.petadoption.pet.repository.HealthRecordRepository;
import com.petadoption.pet.repository.PetRepository;
import com.petadoption.pet.repository.VaccinationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class PetService {

    private final PetRepository petRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final VaccinationRepository vaccinationRepository;

    public PetService(PetRepository petRepository, HealthRecordRepository healthRecordRepository, VaccinationRepository vaccinationRepository) {
        this.petRepository = petRepository;
        this.healthRecordRepository = healthRecordRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    public PetDto.Response create(PetDto.Request request) {
        Pet pet = Pet.builder()
                .name(request.getName()).species(request.getSpecies())
                .breed(request.getBreed()).age(request.getAge())
                .description(request.getDescription()).shelterId(request.getShelterId())
                .imageUrl(request.getImageUrl())
                .status(Pet.PetStatus.AVAILABLE).build();
        return toResponse(petRepository.save(pet));
    }

    public PetDto.Response getById(Long id) {
        return toResponse(findById(id));
    }

    @Async
    public CompletableFuture<List<PetDto.Response>> getAllAsync() {
        return CompletableFuture.completedFuture(
                petRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList()));
    }

    public Map<String, Object> getWithFilters(String species, String statusStr, String breed, Long shelterId, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Pet.PetStatus status = null;
        if (statusStr != null) {
            try { status = Pet.PetStatus.valueOf(statusStr.toUpperCase()); } catch (Exception ignored) {}
        }
        Page<Pet> petPage = petRepository.findWithFilters(species, status, breed, shelterId, pageable);
        Map<String, Object> response = new HashMap<>();
        response.put("content", petPage.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
        response.put("totalElements", petPage.getTotalElements());
        response.put("totalPages", petPage.getTotalPages());
        response.put("currentPage", petPage.getNumber());
        response.put("pageSize", petPage.getSize());
        return response;
    }

    public List<PetDto.Response> getAll() {
        return petRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<PetDto.Response> getByShelterId(Long shelterId) {
        return petRepository.findByShelterId(shelterId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PetDto.Response update(Long id, PetDto.Request request) {
        Pet pet = findById(id);
        pet.setName(request.getName()); pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed()); pet.setAge(request.getAge());
        pet.setDescription(request.getDescription()); pet.setShelterId(request.getShelterId());
        pet.setImageUrl(request.getImageUrl());
        return toResponse(petRepository.save(pet));
    }

    public void delete(Long id) {
        petRepository.delete(findById(id));
    }

    public PetDto.HealthRecordDto addHealthRecord(Long petId, PetDto.HealthRecordDto dto) {
        Pet pet = findById(petId);
        HealthRecord record = HealthRecord.builder()
                .pet(pet).diagnosis(dto.getDiagnosis()).treatment(dto.getTreatment())
                .veterinarian(dto.getVeterinarian()).recordDate(dto.getRecordDate()).notes(dto.getNotes()).build();
        return toHealthRecordDto(healthRecordRepository.save(record));
    }

    public PetDto.VaccinationDto addVaccination(Long petId, PetDto.VaccinationDto dto) {
        Pet pet = findById(petId);
        Vaccination vaccination = Vaccination.builder()
                .pet(pet).vaccineName(dto.getVaccineName()).vaccinationDate(dto.getVaccinationDate())
                .nextDueDate(dto.getNextDueDate()).administeredBy(dto.getAdministeredBy()).build();
        return toVaccinationDto(vaccinationRepository.save(vaccination));
    }

    public List<PetDto.HealthRecordDto> getHealthRecords(Long petId) {
        return healthRecordRepository.findByPetId(petId).stream().map(this::toHealthRecordDto).collect(Collectors.toList());
    }

    public List<PetDto.VaccinationDto> getVaccinations(Long petId) {
        return vaccinationRepository.findByPetId(petId).stream().map(this::toVaccinationDto).collect(Collectors.toList());
    }

    private Pet findById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + id));
    }

    private PetDto.Response toResponse(Pet pet) {
        return PetDto.Response.builder()
                .id(pet.getId()).name(pet.getName()).species(pet.getSpecies())
                .breed(pet.getBreed()).age(pet.getAge()).description(pet.getDescription())
                .imageUrl(pet.getImageUrl())
                .status(pet.getStatus()).shelterId(pet.getShelterId())
                .build();
    }

    private PetDto.HealthRecordDto toHealthRecordDto(HealthRecord r) {
        return PetDto.HealthRecordDto.builder().id(r.getId()).diagnosis(r.getDiagnosis())
                .treatment(r.getTreatment()).veterinarian(r.getVeterinarian())
                .recordDate(r.getRecordDate()).notes(r.getNotes()).build();
    }

    private PetDto.VaccinationDto toVaccinationDto(Vaccination v) {
        return PetDto.VaccinationDto.builder().id(v.getId()).vaccineName(v.getVaccineName())
                .vaccinationDate(v.getVaccinationDate()).nextDueDate(v.getNextDueDate())
                .administeredBy(v.getAdministeredBy()).build();
    }
}
