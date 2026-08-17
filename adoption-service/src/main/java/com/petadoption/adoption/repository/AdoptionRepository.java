package com.petadoption.adoption.repository;

import com.petadoption.adoption.model.AdoptionRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdoptionRepository extends JpaRepository<AdoptionRequest, Long> {
    List<AdoptionRequest> findByShelterId(Long shelterId);
    List<AdoptionRequest> findByAdopterEmail(String email);
    List<AdoptionRequest> findByStatus(AdoptionRequest.AdoptionStatus status);
}
