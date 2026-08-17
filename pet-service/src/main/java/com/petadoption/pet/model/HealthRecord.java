package com.petadoption.pet.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "health_records")
public class HealthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @Column(nullable = false)
    private String diagnosis;

    private String treatment;
    private String veterinarian;
    private LocalDate recordDate;
    private String notes;
    
    public HealthRecord() {}
    
    public HealthRecord(Long id, Pet pet, String diagnosis, String treatment, String veterinarian, LocalDate recordDate, String notes) {
        this.id = id; this.pet = pet; this.diagnosis = diagnosis; this.treatment = treatment;
        this.veterinarian = veterinarian; this.recordDate = recordDate; this.notes = notes;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }
    public String getVeterinarian() { return veterinarian; }
    public void setVeterinarian(String veterinarian) { this.veterinarian = veterinarian; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    // Builder pattern
    public static HealthRecordBuilder builder() { return new HealthRecordBuilder(); }
    
    public static class HealthRecordBuilder {
        private Long id; private Pet pet; private String diagnosis, treatment, veterinarian, notes; private LocalDate recordDate;
        
        public HealthRecordBuilder id(Long id) { this.id = id; return this; }
        public HealthRecordBuilder pet(Pet pet) { this.pet = pet; return this; }
        public HealthRecordBuilder diagnosis(String diagnosis) { this.diagnosis = diagnosis; return this; }
        public HealthRecordBuilder treatment(String treatment) { this.treatment = treatment; return this; }
        public HealthRecordBuilder veterinarian(String veterinarian) { this.veterinarian = veterinarian; return this; }
        public HealthRecordBuilder recordDate(LocalDate recordDate) { this.recordDate = recordDate; return this; }
        public HealthRecordBuilder notes(String notes) { this.notes = notes; return this; }
        public HealthRecord build() { return new HealthRecord(id, pet, diagnosis, treatment, veterinarian, recordDate, notes); }
    }
}
