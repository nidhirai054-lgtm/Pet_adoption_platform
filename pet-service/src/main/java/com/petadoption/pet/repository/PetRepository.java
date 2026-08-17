package com.petadoption.pet.repository;

import com.petadoption.pet.model.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByShelterId(Long shelterId);
    List<Pet> findByStatus(Pet.PetStatus status);
    Page<Pet> findAll(Pageable pageable);
    Page<Pet> findByStatus(Pet.PetStatus status, Pageable pageable);
    Page<Pet> findBySpeciesIgnoreCase(String species, Pageable pageable);
    @Query("SELECT p FROM Pet p WHERE " +
           "(:species IS NULL OR LOWER(p.species) = LOWER(:species)) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:breed IS NULL OR LOWER(p.breed) LIKE LOWER(CONCAT('%', :breed, '%'))) AND " +
           "(:shelterId IS NULL OR p.shelterId = :shelterId)")
    Page<Pet> findWithFilters(@Param("species") String species,
                              @Param("status") Pet.PetStatus status,
                              @Param("breed") String breed,
                              @Param("shelterId") Long shelterId,
                              Pageable pageable);
}
