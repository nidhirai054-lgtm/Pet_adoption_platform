package com.petadoption.adoption.dto;

import com.petadoption.adoption.model.AdoptionRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class AdoptionDto {

    public static class Request {
        @NotNull private Long petId;
        @NotNull private Long shelterId;
        @NotBlank private String adopterName;
        @NotBlank @Email private String adopterEmail;
        @NotBlank private String adopterPhone;
        private String notes;
        
        public Request() {}
        public Request(Long petId, Long shelterId, String adopterName, String adopterEmail, String adopterPhone, String notes) {
            this.petId = petId; this.shelterId = shelterId; this.adopterName = adopterName;
            this.adopterEmail = adopterEmail; this.adopterPhone = adopterPhone; this.notes = notes;
        }
        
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
        
        public static RequestBuilder builder() { return new RequestBuilder(); }
        public static class RequestBuilder {
            private Long petId, shelterId; private String adopterName, adopterEmail, adopterPhone, notes;
            public RequestBuilder petId(Long petId) { this.petId = petId; return this; }
            public RequestBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
            public RequestBuilder adopterName(String adopterName) { this.adopterName = adopterName; return this; }
            public RequestBuilder adopterEmail(String adopterEmail) { this.adopterEmail = adopterEmail; return this; }
            public RequestBuilder adopterPhone(String adopterPhone) { this.adopterPhone = adopterPhone; return this; }
            public RequestBuilder notes(String notes) { this.notes = notes; return this; }
            public Request build() { return new Request(petId, shelterId, adopterName, adopterEmail, adopterPhone, notes); }
        }
    }

    public static class Response {
        private Long id, petId, shelterId;
        private String adopterName, adopterEmail, adopterPhone, notes;
        private AdoptionRequest.AdoptionStatus status;
        private LocalDateTime requestDate, approvedDate;
        
        public Response() {}
        public Response(Long id, Long petId, Long shelterId, String adopterName, String adopterEmail, String adopterPhone, String notes, AdoptionRequest.AdoptionStatus status, LocalDateTime requestDate, LocalDateTime approvedDate) {
            this.id = id; this.petId = petId; this.shelterId = shelterId; this.adopterName = adopterName;
            this.adopterEmail = adopterEmail; this.adopterPhone = adopterPhone; this.notes = notes;
            this.status = status; this.requestDate = requestDate; this.approvedDate = approvedDate;
        }
        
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
        public AdoptionRequest.AdoptionStatus getStatus() { return status; }
        public void setStatus(AdoptionRequest.AdoptionStatus status) { this.status = status; }
        public LocalDateTime getRequestDate() { return requestDate; }
        public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
        public LocalDateTime getApprovedDate() { return approvedDate; }
        public void setApprovedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; }
        
        public static ResponseBuilder builder() { return new ResponseBuilder(); }
        public static class ResponseBuilder {
            private Long id, petId, shelterId; private String adopterName, adopterEmail, adopterPhone, notes;
            private AdoptionRequest.AdoptionStatus status; private LocalDateTime requestDate, approvedDate;
            public ResponseBuilder id(Long id) { this.id = id; return this; }
            public ResponseBuilder petId(Long petId) { this.petId = petId; return this; }
            public ResponseBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
            public ResponseBuilder adopterName(String adopterName) { this.adopterName = adopterName; return this; }
            public ResponseBuilder adopterEmail(String adopterEmail) { this.adopterEmail = adopterEmail; return this; }
            public ResponseBuilder adopterPhone(String adopterPhone) { this.adopterPhone = adopterPhone; return this; }
            public ResponseBuilder notes(String notes) { this.notes = notes; return this; }
            public ResponseBuilder status(AdoptionRequest.AdoptionStatus status) { this.status = status; return this; }
            public ResponseBuilder requestDate(LocalDateTime requestDate) { this.requestDate = requestDate; return this; }
            public ResponseBuilder approvedDate(LocalDateTime approvedDate) { this.approvedDate = approvedDate; return this; }
            public Response build() { return new Response(id, petId, shelterId, adopterName, adopterEmail, adopterPhone, notes, status, requestDate, approvedDate); }
        }
    }
}
