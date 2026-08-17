package com.petadoption.shelter.model;

import jakarta.persistence.*;

@Entity
@Table(name = "shelters")
public class Shelter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false, unique = true)
    private String email;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShelterStatus status;
    
    public Shelter() {}
    
    public Shelter(Long id, String name, String address, String city, String phone, String email, String description, ShelterStatus status) {
        this.id = id; this.name = name; this.address = address; this.city = city;
        this.phone = phone; this.email = email; this.description = description; this.status = status;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ShelterStatus getStatus() { return status; }
    public void setStatus(ShelterStatus status) { this.status = status; }
    
    // Builder
    public static ShelterBuilder builder() { return new ShelterBuilder(); }
    
    public static class ShelterBuilder {
        private Long id; private String name, address, city, phone, email, description; private ShelterStatus status;
        
        public ShelterBuilder id(Long id) { this.id = id; return this; }
        public ShelterBuilder name(String name) { this.name = name; return this; }
        public ShelterBuilder address(String address) { this.address = address; return this; }
        public ShelterBuilder city(String city) { this.city = city; return this; }
        public ShelterBuilder phone(String phone) { this.phone = phone; return this; }
        public ShelterBuilder email(String email) { this.email = email; return this; }
        public ShelterBuilder description(String description) { this.description = description; return this; }
        public ShelterBuilder status(ShelterStatus status) { this.status = status; return this; }
        public Shelter build() { return new Shelter(id, name, address, city, phone, email, description, status); }
    }

    public enum ShelterStatus {
        ACTIVE, INACTIVE
    }
}
