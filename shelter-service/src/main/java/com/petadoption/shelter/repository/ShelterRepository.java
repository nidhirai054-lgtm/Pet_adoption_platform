package com.petadoption.shelter.repository;

import com.petadoption.shelter.model.Shelter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShelterRepository extends JpaRepository<Shelter, Long> {
    boolean existsByEmail(String email);
    Page<Shelter> findAll(Pageable pageable);
    @Query("SELECT s FROM Shelter s WHERE " +
           "(:city IS NULL OR LOWER(s.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Shelter> findWithFilters(@Param("city") String city,
                                  @Param("status") Shelter.ShelterStatus status,
                                  Pageable pageable);
}
