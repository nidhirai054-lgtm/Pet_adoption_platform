package com.petadoption.pet.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String species;

    private String breed;
    private Integer age;
    private String description;
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    private PetStatus status;

    @Column(nullable = false)
    private Long shelterId;

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<HealthRecord> healthRecords = new ArrayList<>();

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Vaccination> vaccinations = new ArrayList<>();

    public Pet() {}
    
    public Pet(Long id, String name, String species, String breed, Integer age, String description, 
               PetStatus status, Long shelterId, List<HealthRecord> healthRecords, List<Vaccination> vaccinations) {
        this.id = id; this.name = name; this.species = species; this.breed = breed;
        this.age = age; this.description = description; this.status = status; this.shelterId = shelterId;
        this.healthRecords = healthRecords != null ? healthRecords : new ArrayList<>();
        this.vaccinations = vaccinations != null ? vaccinations : new ArrayList<>();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public PetStatus getStatus() { return status; }
    public void setStatus(PetStatus status) { this.status = status; }
    public Long getShelterId() { return shelterId; }
    public void setShelterId(Long shelterId) { this.shelterId = shelterId; }
    public List<HealthRecord> getHealthRecords() { return healthRecords; }
    public void setHealthRecords(List<HealthRecord> healthRecords) { this.healthRecords = healthRecords; }
    public List<Vaccination> getVaccinations() { return vaccinations; }
    public void setVaccinations(List<Vaccination> vaccinations) { this.vaccinations = vaccinations; }
    
    // Builder pattern
    public static PetBuilder builder() { return new PetBuilder(); }
    
    public static class PetBuilder {
        private Long id; private String name, species, breed, description, imageUrl; private Integer age;
        private PetStatus status; private Long shelterId;
        private List<HealthRecord> healthRecords = new ArrayList<>();
        private List<Vaccination> vaccinations = new ArrayList<>();
        
        public PetBuilder id(Long id) { this.id = id; return this; }
        public PetBuilder name(String name) { this.name = name; return this; }
        public PetBuilder species(String species) { this.species = species; return this; }
        public PetBuilder breed(String breed) { this.breed = breed; return this; }
        public PetBuilder age(Integer age) { this.age = age; return this; }
        public PetBuilder description(String description) { this.description = description; return this; }
        public PetBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public PetBuilder status(PetStatus status) { this.status = status; return this; }
        public PetBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
        public PetBuilder healthRecords(List<HealthRecord> healthRecords) { this.healthRecords = healthRecords; return this; }
        public PetBuilder vaccinations(List<Vaccination> vaccinations) { this.vaccinations = vaccinations; return this; }
        public Pet build() { 
            Pet p = new Pet(id, name, species, breed, age, description, status, shelterId, healthRecords, vaccinations);
            p.setImageUrl(imageUrl);
            return p;
        }
    }

    public enum PetStatus {
        AVAILABLE, ADOPTED, UNDER_TREATMENT
    }
}
