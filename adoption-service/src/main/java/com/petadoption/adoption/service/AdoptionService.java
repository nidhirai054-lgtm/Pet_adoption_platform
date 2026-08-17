package com.petadoption.adoption.service;

import com.petadoption.adoption.config.NotificationClient;
import com.petadoption.adoption.config.PetClient;
import com.petadoption.adoption.config.ShelterClient;
import com.petadoption.adoption.dto.AdoptionDto;
import com.petadoption.adoption.exception.ResourceNotFoundException;
import com.petadoption.adoption.model.AdoptionRequest;
import com.petadoption.adoption.repository.AdoptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    private static final Logger log = LoggerFactory.getLogger(AdoptionService.class);

    private final AdoptionRepository adoptionRepository;
    private final PetClient petClient;
    private final ShelterClient shelterClient;
    private final NotificationClient notificationClient;

    public AdoptionService(AdoptionRepository adoptionRepository, PetClient petClient,
                           ShelterClient shelterClient, NotificationClient notificationClient) {
        this.adoptionRepository = adoptionRepository;
        this.petClient = petClient;
        this.shelterClient = shelterClient;
        this.notificationClient = notificationClient;
    }

    public AdoptionDto.Response create(AdoptionDto.Request request) {
        try {
            petClient.getPetById(request.getPetId());
        } catch (Exception e) {
            throw new ResourceNotFoundException("Pet not found with id: " + request.getPetId());
        }
        try {
            shelterClient.getShelterById(request.getShelterId());
        } catch (Exception e) {
            throw new ResourceNotFoundException("Shelter not found with id: " + request.getShelterId());
        }
        AdoptionRequest adoption = AdoptionRequest.builder()
                .petId(request.getPetId()).shelterId(request.getShelterId())
                .adopterName(request.getAdopterName()).adopterEmail(request.getAdopterEmail())
                .adopterPhone(request.getAdopterPhone()).notes(request.getNotes())
                .status(AdoptionRequest.AdoptionStatus.PENDING)
                .requestDate(LocalDateTime.now()).build();
        return toResponse(adoptionRepository.save(adoption));
    }

    public AdoptionDto.Response getById(Long id) {
        return toResponse(findById(id));
    }

    @Async
    public CompletableFuture<List<AdoptionDto.Response>> getAllAsync() {
        return CompletableFuture.completedFuture(
                adoptionRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList()));
    }

    public List<AdoptionDto.Response> getAll() {
        return adoptionRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public AdoptionDto.Response updateStatus(Long id, AdoptionRequest.AdoptionStatus status) {
        AdoptionRequest adoption = findById(id);
        adoption.setStatus(status);
        if (status == AdoptionRequest.AdoptionStatus.APPROVED) {
            adoption.setApprovedDate(LocalDateTime.now());
        }
        AdoptionRequest saved = adoptionRepository.save(adoption);

        // Send adoption status email via notification-service
        try {
            notificationClient.sendAdoptionStatusEmail(Map.of(
                "email", saved.getAdopterEmail(),
                "adopterName", saved.getAdopterName(),
                "petName", "Pet #" + saved.getPetId(),
                "status", status.name()
            ));
            log.info("Adoption status email triggered for adopter: {} status: {}",
                saved.getAdopterEmail(), status.name());
        } catch (Exception e) {
            log.warn("Failed to send adoption status email: {}", e.getMessage());
        }

        return toResponse(saved);
    }

    public void delete(Long id) {
        adoptionRepository.delete(findById(id));
    }

    public List<AdoptionDto.Response> getByShelterId(Long shelterId) {
        return adoptionRepository.findByShelterId(shelterId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AdoptionRequest findById(Long id) {
        return adoptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adoption request not found with id: " + id));
    }

    private AdoptionDto.Response toResponse(AdoptionRequest a) {
        return AdoptionDto.Response.builder()
                .id(a.getId()).petId(a.getPetId()).shelterId(a.getShelterId())
                .adopterName(a.getAdopterName()).adopterEmail(a.getAdopterEmail())
                .adopterPhone(a.getAdopterPhone()).notes(a.getNotes())
                .status(a.getStatus()).requestDate(a.getRequestDate()).approvedDate(a.getApprovedDate())
                .build();
    }
}
