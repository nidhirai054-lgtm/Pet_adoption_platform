package com.petadoption.shelter.service;

import com.petadoption.shelter.dto.ShelterDto;
import com.petadoption.shelter.exception.ResourceNotFoundException;
import com.petadoption.shelter.model.Shelter;
import com.petadoption.shelter.repository.ShelterRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ShelterService {

    private final ShelterRepository shelterRepository;

    public ShelterService(ShelterRepository shelterRepository) {
        this.shelterRepository = shelterRepository;
    }

    public ShelterDto.Response create(ShelterDto.Request request) {
        Shelter shelter = Shelter.builder()
                .name(request.getName()).address(request.getAddress())
                .city(request.getCity()).phone(request.getPhone())
                .email(request.getEmail()).description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : Shelter.ShelterStatus.ACTIVE)
                .build();
        return toResponse(shelterRepository.save(shelter));
    }

    public ShelterDto.Response getById(Long id) {
        return toResponse(findById(id));
    }

    public Map<String, Object> getWithFilters(String city, String statusStr, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Shelter.ShelterStatus status = null;
        if (statusStr != null) {
            try { status = Shelter.ShelterStatus.valueOf(statusStr.toUpperCase()); } catch (Exception ignored) {}
        }
        Page<Shelter> shelterPage = shelterRepository.findWithFilters(city, status, pageable);
        Map<String, Object> response = new HashMap<>();
        response.put("content", shelterPage.getContent().stream().map(this::toResponse).collect(Collectors.toList()));
        response.put("totalElements", shelterPage.getTotalElements());
        response.put("totalPages", shelterPage.getTotalPages());
        response.put("currentPage", shelterPage.getNumber());
        response.put("pageSize", shelterPage.getSize());
        return response;
    }

    public List<ShelterDto.Response> getAll() {
        return shelterRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ShelterDto.Response update(Long id, ShelterDto.Request request) {
        Shelter shelter = findById(id);
        shelter.setName(request.getName()); shelter.setAddress(request.getAddress());
        shelter.setCity(request.getCity()); shelter.setPhone(request.getPhone());
        shelter.setEmail(request.getEmail()); shelter.setDescription(request.getDescription());
        if (request.getStatus() != null) shelter.setStatus(request.getStatus());
        return toResponse(shelterRepository.save(shelter));
    }

    public void delete(Long id) {
        shelterRepository.delete(findById(id));
    }

    private Shelter findById(Long id) {
        return shelterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelter not found with id: " + id));
    }

    private ShelterDto.Response toResponse(Shelter s) {
        return ShelterDto.Response.builder()
                .id(s.getId()).name(s.getName()).address(s.getAddress())
                .city(s.getCity()).phone(s.getPhone()).email(s.getEmail())
                .description(s.getDescription()).status(s.getStatus())
                .build();
    }
}
