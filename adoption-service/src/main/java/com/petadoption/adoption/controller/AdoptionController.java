package com.petadoption.adoption.controller;

import com.petadoption.adoption.dto.AdoptionDto;
import com.petadoption.adoption.model.AdoptionRequest;
import com.petadoption.adoption.service.AdoptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/adoptions")
@Tag(name = "Adoption", description = "Adoption request management endpoints")
public class AdoptionController {

    private final AdoptionService adoptionService;
    
    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @PostMapping
    @Operation(summary = "Submit an adoption request")
    public ResponseEntity<AdoptionDto.Response> create(@Valid @RequestBody AdoptionDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adoptionService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get adoption request by ID")
    public ResponseEntity<AdoptionDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(adoptionService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all adoption requests (async)")
    public CompletableFuture<ResponseEntity<List<AdoptionDto.Response>>> getAll() {
        return adoptionService.getAllAsync().thenApply(ResponseEntity::ok);
    }

    @GetMapping("/shelter/{shelterId}")
    @Operation(summary = "Get adoption requests by shelter")
    public ResponseEntity<List<AdoptionDto.Response>> getByShelterId(@PathVariable Long shelterId) {
        return ResponseEntity.ok(adoptionService.getByShelterId(shelterId));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update adoption request status")
    public ResponseEntity<AdoptionDto.Response> updateStatus(@PathVariable Long id,
            @RequestParam AdoptionRequest.AdoptionStatus status) {
        return ResponseEntity.ok(adoptionService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an adoption request")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        adoptionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
