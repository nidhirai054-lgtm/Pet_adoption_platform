package com.petadoption.shelter.controller;

import com.petadoption.shelter.dto.ShelterDto;
import com.petadoption.shelter.service.ShelterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shelters")

@Tag(name = "Shelter", description = "Shelter management endpoints")
public class ShelterController {

    private final ShelterService shelterService;

    public ShelterController(ShelterService shelterService) {
        this.shelterService = shelterService;
    }

    @PostMapping
    @Operation(summary = "Create a shelter")
    public ResponseEntity<ShelterDto.Response> create(@Valid @RequestBody ShelterDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shelterService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get shelter by ID")
    public ResponseEntity<ShelterDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(shelterService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all shelters with optional filters and pagination")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.ok(shelterService.getWithFilters(city, status, page, size, sortBy));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a shelter")
    public ResponseEntity<ShelterDto.Response> update(@PathVariable Long id, @Valid @RequestBody ShelterDto.Request request) {
        return ResponseEntity.ok(shelterService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a shelter")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        shelterService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
