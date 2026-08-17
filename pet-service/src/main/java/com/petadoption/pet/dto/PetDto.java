package com.petadoption.pet.dto;

import com.petadoption.pet.model.Pet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class PetDto {

    public static class Request {
        @NotBlank private String name;
        @NotBlank private String species;
        private String breed;
        private Integer age;
        private String description;
        private String imageUrl;
        @NotNull private Long shelterId;

        public Request() {}
        
        public Request(String name, String species, String breed, Integer age, String description, Long shelterId) {
            this.name = name;
            this.species = species;
            this.breed = breed;
            this.age = age;
            this.description = description;
            this.shelterId = shelterId;
        }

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
        public Long getShelterId() { return shelterId; }
        public void setShelterId(Long shelterId) { this.shelterId = shelterId; }
        
        public static RequestBuilder builder() { return new RequestBuilder(); }
        
        public static class RequestBuilder {
            private String name, species, breed, description, imageUrl;
            private Integer age;
            private Long shelterId;
            
            public RequestBuilder name(String name) { this.name = name; return this; }
            public RequestBuilder species(String species) { this.species = species; return this; }
            public RequestBuilder breed(String breed) { this.breed = breed; return this; }
            public RequestBuilder age(Integer age) { this.age = age; return this; }
            public RequestBuilder description(String description) { this.description = description; return this; }
            public RequestBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
            public RequestBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
            public Request build() { return new Request(name, species, breed, age, description, shelterId); }
        }
    }

    public static class Response {
        private Long id;
        private String name;
        private String species;
        private String breed;
        private Integer age;
        private String description;
        private String imageUrl;
        private Pet.PetStatus status;
        private Long shelterId;
        private List<HealthRecordDto> healthRecords;
        private List<VaccinationDto> vaccinations;

        public Response() {}
        
        public Response(Long id, String name, String species, String breed, Integer age, String description, 
                       Pet.PetStatus status, Long shelterId, List<HealthRecordDto> healthRecords, List<VaccinationDto> vaccinations) {
            this.id = id; this.name = name; this.species = species; this.breed = breed;
            this.age = age; this.description = description; this.status = status; this.shelterId = shelterId;
            this.healthRecords = healthRecords; this.vaccinations = vaccinations;
        }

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
        public Pet.PetStatus getStatus() { return status; }
        public void setStatus(Pet.PetStatus status) { this.status = status; }
        public Long getShelterId() { return shelterId; }
        public void setShelterId(Long shelterId) { this.shelterId = shelterId; }
        public List<HealthRecordDto> getHealthRecords() { return healthRecords; }
        public void setHealthRecords(List<HealthRecordDto> healthRecords) { this.healthRecords = healthRecords; }
        public List<VaccinationDto> getVaccinations() { return vaccinations; }
        public void setVaccinations(List<VaccinationDto> vaccinations) { this.vaccinations = vaccinations; }
        
        public static ResponseBuilder builder() { return new ResponseBuilder(); }
        
        public static class ResponseBuilder {
            private Long id; private String name, species, breed, description, imageUrl; private Integer age;
            private Pet.PetStatus status; private Long shelterId;
            private List<HealthRecordDto> healthRecords; private List<VaccinationDto> vaccinations;
            
            public ResponseBuilder id(Long id) { this.id = id; return this; }
            public ResponseBuilder name(String name) { this.name = name; return this; }
            public ResponseBuilder species(String species) { this.species = species; return this; }
            public ResponseBuilder breed(String breed) { this.breed = breed; return this; }
            public ResponseBuilder age(Integer age) { this.age = age; return this; }
            public ResponseBuilder description(String description) { this.description = description; return this; }
            public ResponseBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
            public ResponseBuilder status(Pet.PetStatus status) { this.status = status; return this; }
            public ResponseBuilder shelterId(Long shelterId) { this.shelterId = shelterId; return this; }
            public ResponseBuilder healthRecords(List<HealthRecordDto> healthRecords) { this.healthRecords = healthRecords; return this; }
            public ResponseBuilder vaccinations(List<VaccinationDto> vaccinations) { this.vaccinations = vaccinations; return this; }
            public Response build() { 
                Response r = new Response(id, name, species, breed, age, description, status, shelterId, healthRecords, vaccinations);
                r.setImageUrl(imageUrl);
                return r;
            }
        }
    }

    public static class HealthRecordDto {
        private Long id;
        @NotBlank private String diagnosis;
        private String treatment;
        private String veterinarian;
        private LocalDate recordDate;
        private String notes;

        public HealthRecordDto() {}
        
        public HealthRecordDto(Long id, String diagnosis, String treatment, String veterinarian, LocalDate recordDate, String notes) {
            this.id = id; this.diagnosis = diagnosis; this.treatment = treatment;
            this.veterinarian = veterinarian; this.recordDate = recordDate; this.notes = notes;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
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
        
        public static HealthRecordDtoBuilder builder() { return new HealthRecordDtoBuilder(); }
        
        public static class HealthRecordDtoBuilder {
            private Long id; private String diagnosis, treatment, veterinarian, notes; private LocalDate recordDate;
            
            public HealthRecordDtoBuilder id(Long id) { this.id = id; return this; }
            public HealthRecordDtoBuilder diagnosis(String diagnosis) { this.diagnosis = diagnosis; return this; }
            public HealthRecordDtoBuilder treatment(String treatment) { this.treatment = treatment; return this; }
            public HealthRecordDtoBuilder veterinarian(String veterinarian) { this.veterinarian = veterinarian; return this; }
            public HealthRecordDtoBuilder recordDate(LocalDate recordDate) { this.recordDate = recordDate; return this; }
            public HealthRecordDtoBuilder notes(String notes) { this.notes = notes; return this; }
            public HealthRecordDto build() { return new HealthRecordDto(id, diagnosis, treatment, veterinarian, recordDate, notes); }
        }
    }

    public static class VaccinationDto {
        private Long id;
        @NotBlank private String vaccineName;
        private LocalDate vaccinationDate;
        private LocalDate nextDueDate;
        private String administeredBy;

        public VaccinationDto() {}
        
        public VaccinationDto(Long id, String vaccineName, LocalDate vaccinationDate, LocalDate nextDueDate, String administeredBy) {
            this.id = id; this.vaccineName = vaccineName; this.vaccinationDate = vaccinationDate;
            this.nextDueDate = nextDueDate; this.administeredBy = administeredBy;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getVaccineName() { return vaccineName; }
        public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }
        public LocalDate getVaccinationDate() { return vaccinationDate; }
        public void setVaccinationDate(LocalDate vaccinationDate) { this.vaccinationDate = vaccinationDate; }
        public LocalDate getNextDueDate() { return nextDueDate; }
        public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
        public String getAdministeredBy() { return administeredBy; }
        public void setAdministeredBy(String administeredBy) { this.administeredBy = administeredBy; }
        
        public static VaccinationDtoBuilder builder() { return new VaccinationDtoBuilder(); }
        
        public static class VaccinationDtoBuilder {
            private Long id; private String vaccineName, administeredBy; private LocalDate vaccinationDate, nextDueDate;
            
            public VaccinationDtoBuilder id(Long id) { this.id = id; return this; }
            public VaccinationDtoBuilder vaccineName(String vaccineName) { this.vaccineName = vaccineName; return this; }
            public VaccinationDtoBuilder vaccinationDate(LocalDate vaccinationDate) { this.vaccinationDate = vaccinationDate; return this; }
            public VaccinationDtoBuilder nextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; return this; }
            public VaccinationDtoBuilder administeredBy(String administeredBy) { this.administeredBy = administeredBy; return this; }
            public VaccinationDto build() { return new VaccinationDto(id, vaccineName, vaccinationDate, nextDueDate, administeredBy); }
        }
    }
}
