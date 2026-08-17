package com.petadoption.pet.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "vaccinations")
public class Vaccination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(nullable = false)
    private String vaccineName;

    private LocalDate vaccinationDate;
    private LocalDate nextDueDate;
    private String administeredBy;
    
    public Vaccination() {}
    
    public Vaccination(Long id, Pet pet, String vaccineName, LocalDate vaccinationDate, LocalDate nextDueDate, String administeredBy) {
        this.id = id; this.pet = pet; this.vaccineName = vaccineName;
        this.vaccinationDate = vaccinationDate; this.nextDueDate = nextDueDate; this.administeredBy = administeredBy;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }
    public String getVaccineName() { return vaccineName; }
    public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }
    public LocalDate getVaccinationDate() { return vaccinationDate; }
    public void setVaccinationDate(LocalDate vaccinationDate) { this.vaccinationDate = vaccinationDate; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
    public String getAdministeredBy() { return administeredBy; }
    public void setAdministeredBy(String administeredBy) { this.administeredBy = administeredBy; }
    
    // Builder pattern
    public static VaccinationBuilder builder() { return new VaccinationBuilder(); }
    
    public static class VaccinationBuilder {
        private Long id; private Pet pet; private String vaccineName, administeredBy; private LocalDate vaccinationDate, nextDueDate;
        
        public VaccinationBuilder id(Long id) { this.id = id; return this; }
        public VaccinationBuilder pet(Pet pet) { this.pet = pet; return this; }
        public VaccinationBuilder vaccineName(String vaccineName) { this.vaccineName = vaccineName; return this; }
        public VaccinationBuilder vaccinationDate(LocalDate vaccinationDate) { this.vaccinationDate = vaccinationDate; return this; }
        public VaccinationBuilder nextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; return this; }
        public VaccinationBuilder administeredBy(String administeredBy) { this.administeredBy = administeredBy; return this; }
        public Vaccination build() { return new Vaccination(id, pet, vaccineName, vaccinationDate, nextDueDate, administeredBy); }
    }
}
