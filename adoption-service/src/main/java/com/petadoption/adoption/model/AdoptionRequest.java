package com.petadoption.adoption.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "adoption_requests")
public class AdoptionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long petId;

    @Column(nullable = false)
    private Long shelterId;

    @Column(nullable = false)
    private String adopterName;

    @Column(nullable = false)
    private String adopterEmail;

    @Column(nullable = false)
    private String adopterPhone;

    private String notes;

    @Enumerated(EnumType.STRING)
    private AdoptionStatus status;

    private LocalDateTime requestDate;
    private LocalDateTime approvedDate;
    
    public AdoptionRequest() {}
    
    public AdoptionRequest(Long id, Long petId, Long shelterId, String adopterName, String adopterEmail, String adopterPhone, String notes, AdoptionStatus status, LocalDateTime requestDate, LocalDateTime approvedDate) {
        this.id = id; this.petId = petId; this.shelterId = shelterId; this.adopterName = adopterName;
        this.adopterEmail = adopterEmail; this.adopterPhone = adopterPhone; this.notes = notes;
        this.status = status; this.requestDate = requestDate; this.approvedDate = approvedDate;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }
    public Long getShelterId() { return shelterId; }
    public void setShelterId(Long shelterId) { this.shelterId = shelterId; }
    public String getAdopterName() { return adopterName; }
    public void setAdopterName(String adopterName) { this.adopterName = adopterName; }
    public String getAdopterEmail() { return adopterEmail; }
    public void setAdopterEmail(String adopterEmail) { this.adopterEmail = adopterEmail; }
    public String getAdopterPhone() { return adopterPhone; }
    public void setAdopterPhone(String adopterPhone) { this.adopterPhone = adopterPhone; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public AdoptionStatus getStatus() { return status; }
    public void setStatus(AdoptionStatus status) { this.status = status; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
    public LocalDateTime getApprovedDate() { return approvedDate; }
    public void setApprovedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; }
    
    // Builder
    public static AdoptionRequestBuilder builder() { return new AdoptionRequestBuilder(); }
    
    public static class AdoptionRequestBuilder {
        private Long id, petId, shelterId; private String adopterName, adopterEmail, adopterPhone, notes;
        private AdoptionStatus status; private LocalDateTime requestDate, approvedDate;
        
        public AdoptionRequestBuilder id(Long id) { this.id = id; return this; }
        public AdoptionRequestBuilder petId(Long petId) { this.petId = petId; return this; }
        public AdoptionRequestBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
        public AdoptionRequestBuilder adopterName(String adopterName) { this.adopterName = adopterName; return this; }
        public AdoptionRequestBuilder adopterEmail(String adopterEmail) { this.adopterEmail = adopterEmail; return this; }
        public AdoptionRequestBuilder adopterPhone(String adopterPhone) { this.adopterPhone = adopterPhone; return this; }
        public AdoptionRequestBuilder notes(String notes) { this.notes = notes; return this; }
        public AdoptionRequestBuilder status(AdoptionStatus status) { this.status = status; return this; }
        public AdoptionRequestBuilder requestDate(LocalDateTime requestDate) { this.requestDate = requestDate; return this; }
        public AdoptionRequestBuilder approvedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; return this; }
        public AdoptionRequest build() { return new AdoptionRequest(id, petId, shelterId, adopterName, adopterEmail, adopterPhone, notes, status, requestDate, approvedDate); }
    }

    public enum AdoptionStatus {
        PENDING, APPROVED, REJECTED, COMPLETED
    }
}
