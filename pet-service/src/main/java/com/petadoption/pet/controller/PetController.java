package com.petadoption.pet.controller;

import com.petadoption.pet.dto.PetDto;
import com.petadoption.pet.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/pets")
@Tag(name = "Pet", description = "Pet management endpoints")
public class PetController {

    private final PetService petService;
    
    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    @Operation(summary = "Create a pet listing")
    public ResponseEntity<PetDto.Response> create(@Valid @RequestBody PetDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pet by ID")
    public ResponseEntity<PetDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(petService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all pets with optional filters and pagination")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false) String species,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) Long shelterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.ok(petService.getWithFilters(species, status, breed, shelterId, page, size, sortBy));
    }

    @GetMapping("/shelter/{shelterId}")
    @Operation(summary = "Get pets by shelter")
    public ResponseEntity<List<PetDto.Response>> getByShelterId(@PathVariable Long shelterId) {
        return ResponseEntity.ok(petService.getByShelterId(shelterId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a pet")
    public ResponseEntity<PetDto.Response> update(@PathVariable Long id, @Valid @RequestBody PetDto.Request request) {
        return ResponseEntity.ok(petService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a pet")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        petService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/health-records")
    @Operation(summary = "Add health record to a pet")
    public ResponseEntity<PetDto.HealthRecordDto> addHealthRecord(@PathVariable Long id,
            @Valid @RequestBody PetDto.HealthRecordDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.addHealthRecord(id, dto));
    }

    @GetMapping("/{id}/health-records")
    @Operation(summary = "Get health records for a pet")
    public ResponseEntity<List<PetDto.HealthRecordDto>> getHealthRecords(@PathVariable Long id) {
        return ResponseEntity.ok(petService.getHealthRecords(id));
    }

    @PostMapping("/{id}/vaccinations")
    @Operation(summary = "Add vaccination record to a pet")
    public ResponseEntity<PetDto.VaccinationDto> addVaccination(@PathVariable Long id,
            @Valid @RequestBody PetDto.VaccinationDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petService.addVaccination(id, dto));
    }

    @GetMapping("/{id}/vaccinations")
    @Operation(summary = "Get vaccination history for a pet")
    public ResponseEntity<List<PetDto.VaccinationDto>> getVaccinations(@PathVariable Long id) {
        return ResponseEntity.ok(petService.getVaccinations(id));
    }
}
